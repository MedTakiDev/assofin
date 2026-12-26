package com.association.assofin.shared.security.refresh;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.auth.service.AuthenticationService;
import com.association.assofin.auth.service.AuthenticationService.RefreshResult;
import com.association.assofin.shared.error.SessionStoreUnavailableException;
import com.association.assofin.shared.security.AuthenticatedUser;
import com.association.assofin.shared.security.jwt.JwtProperties;
import com.association.assofin.shared.security.jwt.JwtService;
import com.association.assofin.shared.security.jwt.RefreshTokenClaims;
import com.association.assofin.shared.security.refresh.RefreshTokenService.Rotation;
import com.association.assofin.shared.security.throttle.AuthThrottle;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;

/**
 * AUTH-02 against a real Redis (the Lua scripts run there): one record per session, each row of the
 * answer table, concurrency and the storage bound. The services are built here with a clock the test
 * moves; the store is the application's bean. Each test uses its own random user id.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class RefreshTokenRotationTest {

    /** A login at a fraction of a second, so the cut to whole seconds is visible. */
    private static final Instant T0 = Instant.parse("2026-12-25T10:00:00.700Z");

    private static final String PREFIX = "assofin:refresh:v2:";
    private static final String EMAIL = "jane@example.org";

    @Autowired
    private RefreshTokenStore store;

    @Autowired
    private RefreshTokenProperties properties;

    @Autowired
    private JwtProperties jwtProperties;

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private AuthThrottle authThrottle;

    private final MutableClock clock = new MutableClock(T0);
    private final List<Object> events = new CopyOnWriteArrayList<>();
    private JwtService jwtService;
    private RefreshTokenService service;
    private long userId;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(jwtProperties, clock);
        service = new RefreshTokenService(store, properties, jwtService, clock, events::add);
        userId = ThreadLocalRandom.current().nextLong(1_000_000, 1L << 52);
    }

    // ---- Login -----------------------------------------------------------------------------------

    @Test
    void loginStartsOneRecordAtVersion1WithTheEndCutToWholeSeconds() {
        IssuedRefreshToken login = service.issue(userId, EMAIL);
        RefreshTokenClaims claims = claims(login);
        Instant end = T0.plus(properties.absoluteTtl()).truncatedTo(ChronoUnit.SECONDS);

        assertThat(claims.version()).isEqualTo(1);
        assertThat(claims.expiresAt()).isEqualTo(end);
        // 0.7 s were cut, so the cookie gets 7 days minus one second, never more than 7 days.
        assertThat(login.maxAge()).isEqualTo(properties.absoluteTtl().minusSeconds(1));
        assertThat(record(claims))
                .containsEntry("userId", Long.toString(userId))
                .containsEntry("version", "1")
                .containsEntry("currentHash", RefreshTokenService.hash(login.token()))
                .containsEntry("absoluteExpiresAt", Long.toString(end.getEpochSecond()))
                .doesNotContainKey("previousHash");
        assertThat(redis.getExpire(sessionKey(claims)))
                .isBetween(1L, properties.idleTtl().toSeconds());
        assertThat(redis.opsForZSet().score(userKey(), claims.sessionId())).isEqualTo((double) end.getEpochSecond());
    }

    @Test
    void loginDropsEndedSessionsFromTheIndexAndTheIndexOutlivesTheLatestSession() {
        redis.opsForZSet().add(userKey(), "an-ended-session", T0.getEpochSecond() - 10);

        service.issue(userId, EMAIL);

        assertThat(redis.opsForZSet().score(userKey(), "an-ended-session")).isNull();
        assertThat(redis.getExpire(userKey()))
                .isGreaterThan(properties.absoluteTtl().minusMinutes(1).toSeconds());
    }

    @Test
    void anAuth01SetUnderTheOldKeyDoesNotDisturbLogin() {
        String legacy = "assofin:refresh:user:" + userId;
        redis.opsForSet().add(legacy, "old-family");

        IssuedRefreshToken login = service.issue(userId, EMAIL);

        assertThat(rotate(login.token())).isInstanceOf(Rotation.Renewed.class);
        assertThat(redis.opsForSet().members(legacy)).containsExactly("old-family");
        redis.delete(legacy);
    }

    // ---- v = c, current hash: rotated -----------------------------------------------------------

    @Test
    void rotationIssuesTheNextVersionOfTheSameSessionAndTheCookieShrinks() {
        IssuedRefreshToken login = service.issue(userId, EMAIL);
        clock.advance(Duration.ofHours(1));

        IssuedRefreshToken next = renew(login.token());
        RefreshTokenClaims before = claims(login);
        RefreshTokenClaims after = claims(next);

        assertThat(after.version()).isEqualTo(2);
        assertThat(after.sessionId()).isEqualTo(before.sessionId());
        assertThat(after.expiresAt()).isEqualTo(before.expiresAt());
        assertThat(after.tokenId()).isNotEqualTo(before.tokenId());
        assertThat(next.maxAge())
                .isEqualTo(properties.absoluteTtl().minusHours(1).minusSeconds(1));
        assertThat(record(after))
                .containsEntry("version", "2")
                .containsEntry("currentHash", RefreshTokenService.hash(next.token()))
                .containsEntry("previousHash", RefreshTokenService.hash(login.token()))
                .containsEntry("rotatedAt", Long.toString(clock.instant().toEpochMilli()));
    }

    @Test
    void aHundredRotationsLeaveOneRecordAndOneIndexEntry() {
        IssuedRefreshToken token = service.issue(userId, EMAIL);
        String sessionId = claims(token).sessionId();
        for (int i = 0; i < 100; i++) {
            clock.advance(Duration.ofSeconds(30));
            token = renew(token.token());
        }

        long sessionKeys = redis.keys(PREFIX + "session:" + sessionId + "*").size();
        long indexEntries = redis.opsForZSet().zCard(userKey());
        assertThat(sessionKeys).isEqualTo(1);
        assertThat(indexEntries).isEqualTo(1);
        assertThat(record(claims(token))).containsEntry("version", "101").hasSize(6);
        System.out.printf(
                "AUTH-02 after 100 rotations: %d session key, %d index entry, %d hash fields%n",
                sessionKeys, indexEntries, record(claims(token)).size());
    }

    // ---- v = c - 1, previous hash: race or reuse --------------------------------------------------

    @Test
    void thePreviousTokenJustBeforeTheGraceEndIsARaceAndChangesNothing() {
        IssuedRefreshToken login = service.issue(userId, EMAIL);
        IssuedRefreshToken current = renew(login.token());
        Map<Object, Object> before = record(claims(current));
        long ttlBefore = redis.getExpire(sessionKey(claims(current)), TimeUnit.MILLISECONDS);

        clock.advance(properties.reuseGrace().minusMillis(1));

        assertThat(rotate(login.token())).isEqualTo(new Rotation.Refused(true));
        assertThat(record(claims(current))).isEqualTo(before);
        assertThat(redis.getExpire(sessionKey(claims(current)), TimeUnit.MILLISECONDS))
                .isLessThanOrEqualTo(ttlBefore);
        assertThat(rotate(current.token())).isInstanceOf(Rotation.Renewed.class);
        assertThat(events).isEmpty();
    }

    @Test
    void thePreviousTokenAtTheGraceEndIsAReuseAndEndsTheSession() {
        IssuedRefreshToken login = service.issue(userId, EMAIL);
        IssuedRefreshToken current = renew(login.token());

        clock.advance(properties.reuseGrace());

        assertThat(rotate(login.token())).isEqualTo(new Rotation.Refused(false));
        assertThat(redis.hasKey(sessionKey(claims(current)))).isFalse();
        assertThat(rotate(current.token())).isEqualTo(new Rotation.Refused(false));
        assertThat(events).singleElement().isInstanceOfSatisfying(RefreshTokenReuseDetectedEvent.class, event -> {
            assertThat(event.userId()).isEqualTo(userId);
            assertThat(event.sessionId()).isEqualTo(claims(current).sessionId());
        });
    }

    // ---- v < c - 1: reuse, without any history ---------------------------------------------------

    @Test
    void aGenuineVersion2OlderThanTheIdleLimitEndsOnlyItsOwnSession() {
        IssuedRefreshToken laptop = service.issue(userId, EMAIL);
        IssuedRefreshToken phone = service.issue(userId, EMAIL);
        clock.advance(Duration.ofHours(3));
        IssuedRefreshToken v2 = renew(laptop.token());
        IssuedRefreshToken current = v2;
        for (int i = 0; i < 3; i++) { // v3, v4, v5, three hours apart: the session stays active
            clock.advance(Duration.ofHours(3));
            current = renew(current.token());
        }
        assertThat(claims(current).version()).isEqualTo(5);
        assertThat(Duration.between(T0.plus(Duration.ofHours(3)), clock.instant()))
                .isGreaterThan(properties.idleTtl());

        assertThat(rotate(v2.token())).isEqualTo(new Rotation.Refused(false));

        assertThat(redis.hasKey(sessionKey(claims(current)))).isFalse();
        assertThat(rotate(phone.token())).isInstanceOf(Rotation.Renewed.class);
        assertThat(redis.opsForZSet().range(userKey(), 0, -1))
                .containsExactly(claims(phone).sessionId());
        assertThat(events).hasSize(1);
    }

    // ---- Mismatch: refused, the session stays ---------------------------------------------------

    @Test
    void aGenuineTokenThatDoesNotMatchTheSessionIsRefusedAndTheSessionLives() {
        IssuedRefreshToken login = service.issue(userId, EMAIL);
        RefreshTokenClaims c = claims(login);
        // All validly signed: the issuance invariant is broken on purpose to reach each branch.
        String sameVersionOtherToken = jwtService.generateRefreshToken(
                new RefreshTokenClaims(EMAIL, c.sessionId(), 1, "other-id", c.expiresAt()));
        String futureVersion = jwtService.generateRefreshToken(c.successor("future"));
        String otherEnd = jwtService.generateRefreshToken(new RefreshTokenClaims(
                EMAIL, c.sessionId(), 1, c.tokenId(), c.expiresAt().plusSeconds(1)));

        assertThat(rotate(sameVersionOtherToken)).isEqualTo(new Rotation.Refused(false));
        assertThat(rotate(futureVersion)).isEqualTo(new Rotation.Refused(false));
        assertThat(rotate(otherEnd)).isEqualTo(new Rotation.Refused(false));
        assertThat(service.rotate(c, login.token(), userId + 1)).isEqualTo(new Rotation.Refused(false));

        assertThat(record(c)).containsEntry("version", "1");
        assertThat(rotate(login.token())).isInstanceOf(Rotation.Renewed.class);
        assertThat(events).isEmpty();
    }

    // ---- No session, or past its end ------------------------------------------------------------

    @Test
    void aRevokedSessionIsNeverRecreated() {
        IssuedRefreshToken login = service.issue(userId, EMAIL);
        service.revoke(claims(login));

        assertThat(rotate(login.token())).isEqualTo(new Rotation.Refused(false));
        assertThat(redis.hasKey(sessionKey(claims(login)))).isFalse();
        assertThat(redis.hasKey(userKey())).isFalse();
    }

    @Test
    void aSessionEndsAtItsAbsoluteEndHoweverActive() {
        IssuedRefreshToken token = service.issue(userId, EMAIL);
        Instant end = claims(token).expiresAt();
        for (int i = 0; i < 3; i++) {
            clock.advance(Duration.ofHours(6));
            token = renew(token.token());
        }

        clock.set(end); // the JWT is still valid at its exp; Redis is the authority and refuses
        assertThat(rotate(token.token())).isEqualTo(new Rotation.Refused(false));
        clock.set(end.plusSeconds(1)); // now the JWT itself is expired
        assertThat(service.verify(token.token())).isEmpty();
    }

    // ---- Concurrency ----------------------------------------------------------------------------

    @Test
    void concurrentRefreshesWithTheSameTokenHaveExactlyOneWinner() throws Exception {
        IssuedRefreshToken login = service.issue(userId, EMAIL);
        List<Rotation> outcomes = runConcurrently(16, () -> rotate(login.token()));

        assertThat(outcomes).filteredOn(Rotation.Renewed.class::isInstance).hasSize(1);
        assertThat(outcomes)
                .filteredOn(Rotation.Refused.class::isInstance)
                .hasSize(15)
                .allMatch(outcome -> ((Rotation.Refused) outcome).concurrent());
        assertThat(record(claims(login))).containsEntry("version", "2");
        assertThat(events).isEmpty();
    }

    @Test
    void aLogoutDuringARefreshNeverBringsTheSessionBack() throws Exception {
        for (int i = 0; i < 25; i++) {
            IssuedRefreshToken login = service.issue(userId, EMAIL);
            RefreshTokenClaims c = claims(login);

            AtomicInteger turn = new AtomicInteger();
            runConcurrently(2, () -> {
                if (turn.getAndIncrement() == 0) {
                    service.revoke(c);
                } else {
                    rotate(login.token());
                }
                return null;
            });

            assertThat(redis.hasKey(sessionKey(c))).as("iteration %d", i).isFalse();
        }
    }

    // ---- Revocation of every session ------------------------------------------------------------

    @Test
    void revokeAllForUserSkipsSessionsAlreadyGoneAndTouchesNoOtherUser() {
        IssuedRefreshToken laptop = service.issue(userId, EMAIL);
        IssuedRefreshToken phone = service.issue(userId, EMAIL);
        IssuedRefreshToken someoneElse = service.issue(userId + 1, "john@example.org");
        redis.delete(sessionKey(claims(phone))); // as if it had idled out

        service.revokeAllForUser(userId);

        assertThat(redis.hasKey(sessionKey(claims(laptop)))).isFalse();
        assertThat(redis.hasKey(userKey())).isFalse();
        assertThat(rotate(someoneElse.token(), userId + 1)).isInstanceOf(Rotation.Renewed.class);
    }

    // ---- What Redis holds -----------------------------------------------------------------------

    @Test
    void redisHoldsNoTokenNoEmailAndNoDecodedPayload() {
        IssuedRefreshToken login = service.issue(userId, EMAIL);
        IssuedRefreshToken next = renew(login.token());

        List<String> everything = new ArrayList<>();
        for (String key : redis.keys(PREFIX + "*")) {
            everything.add(key);
            switch (redis.type(key).code()) {
                case "hash" -> redis.opsForHash().entries(key).forEach((f, v) -> everything.add(f + "=" + v));
                case "zset" -> everything.addAll(redis.opsForZSet().range(key, 0, -1));
                default -> everything.add(String.valueOf(redis.opsForValue().get(key)));
            }
        }

        assertThat(everything)
                .isNotEmpty()
                .noneMatch(s -> s.contains(login.token()) || s.contains(next.token()))
                .noneMatch(s -> s.contains(EMAIL) || s.contains(claims(next).tokenId()));
    }

    @Test
    void aWrongTypeInRedisIsABugNotAnOutage() {
        IssuedRefreshToken login = service.issue(userId, EMAIL);
        redis.delete(sessionKey(claims(login)));
        redis.opsForValue().set(sessionKey(claims(login)), "not a hash");

        // A 500, not the 503 that would let login silently fall back to access-only sessions.
        assertThatThrownBy(() -> rotate(login.token())).isNotInstanceOf(SessionStoreUnavailableException.class);
        redis.delete(sessionKey(claims(login)));
    }

    // ---- The refresh flow: the user is checked before the rotation -----------------------------

    @Test
    void aDatabaseFailureDuringARefreshLeavesTheTokenUsable() {
        IssuedRefreshToken login = service.issue(userId, EMAIL);
        UserDetailsService databaseDown = email -> {
            throw new DataAccessResourceFailureException("connection refused");
        };

        assertThatThrownBy(() -> flow(databaseDown).refresh(login.token(), "192.0.2.1"))
                .isInstanceOf(DataAccessResourceFailureException.class);

        assertThat(record(claims(login))).containsEntry("version", "1");
        assertThat(flow(email -> user(true)).refresh(login.token(), "192.0.2.1"))
                .isInstanceOf(RefreshResult.Renewed.class);
    }

    @Test
    void aDisabledUserHasTheSessionEndedBeforeAnyRotation() {
        IssuedRefreshToken login = service.issue(userId, EMAIL);

        assertThat(flow(email -> user(false)).refresh(login.token(), "192.0.2.1"))
                .isEqualTo(new RefreshResult.Refused(false));

        assertThat(redis.hasKey(sessionKey(claims(login)))).isFalse();
    }

    // ---- Helpers --------------------------------------------------------------------------------

    private AuthenticationService flow(UserDetailsService users) {
        return new AuthenticationService(null, jwtService, service, users, authThrottle);
    }

    private AuthenticatedUser user(boolean enabled) {
        return new AuthenticatedUser(userId, EMAIL, "Jane", "Doe", "{bcrypt}x", enabled, false, Set.of());
    }

    private RefreshTokenClaims claims(IssuedRefreshToken token) {
        return claims(token.token());
    }

    private RefreshTokenClaims claims(String token) {
        // Read at the session's start: the claims don't depend on the time, only validity does.
        return new JwtService(jwtProperties, Clock.fixed(T0, ZoneOffset.UTC)).validateRefreshToken(token);
    }

    private Rotation rotate(String token) {
        return rotate(token, userId);
    }

    private Rotation rotate(String token, long owner) {
        return service.rotate(service.verify(token).orElseThrow(), token, owner);
    }

    private IssuedRefreshToken renew(String token) {
        Rotation rotation = rotate(token);
        assertThat(rotation).isInstanceOf(Rotation.Renewed.class);
        return ((Rotation.Renewed) rotation).refreshToken();
    }

    private Map<Object, Object> record(RefreshTokenClaims claims) {
        return redis.opsForHash().entries(sessionKey(claims));
    }

    private static String sessionKey(RefreshTokenClaims claims) {
        return PREFIX + "session:" + claims.sessionId();
    }

    private String userKey() {
        return PREFIX + "user:" + userId;
    }

    private static <T> List<T> runConcurrently(int threads, Callable<T> task) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Future<T>> futures = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return task.call();
                }));
            }
            start.countDown();
            List<T> results = new ArrayList<>();
            for (Future<T> future : futures) {
                results.add(future.get());
            }
            return results;
        }
    }

    /** A clock the test moves by hand. */
    private static final class MutableClock extends Clock {

        private volatile Instant now;

        MutableClock(Instant now) {
            this.now = now;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        void set(Instant instant) {
            now = instant;
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
