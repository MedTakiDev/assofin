package com.association.assofin.shared.security.refresh;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.shared.security.refresh.RefreshTokenService.Rotation;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * AUTH-01: rotation, reuse detection and revocation against a real Redis (the Lua scripts run there).
 * The service is built here with a clock the test moves; the store is the application's bean.
 * Every test uses its own random user id, so tests never see each other's sessions.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class RefreshTokenRotationTest {

    private static final Instant T0 = Instant.parse("2026-12-25T10:00:00Z");

    @Autowired
    private RefreshTokenStore store;

    @Autowired
    private RefreshTokenProperties properties;

    @Autowired
    private StringRedisTemplate redis;

    private final MutableClock clock = new MutableClock(T0);
    private final List<Object> events = new CopyOnWriteArrayList<>();
    private RefreshTokenService service;
    private long userId;

    @BeforeEach
    void setUp() {
        service = new RefreshTokenService(store, properties, clock, events::add);
        userId = ThreadLocalRandom.current().nextLong(1_000_000, Long.MAX_VALUE);
    }

    @Test
    void rotationIssuesANewTokenForTheSameUser() {
        String first = service.issue(userId, "jane@example.org");

        Rotation.Renewed renewed = renew(first);

        assertThat(renewed.refreshToken()).isNotEqualTo(first);
        assertThat(renewed.userId()).isEqualTo(userId);
        assertThat(renewed.email()).isEqualTo("jane@example.org");
        assertThat(renew(renewed.refreshToken()).refreshToken()).isNotEqualTo(renewed.refreshToken());
    }

    @Test
    void theOldTokenSentAgainWithinTheGraceWindowIsRefusedButTheSessionLives() {
        String first = service.issue(userId, "jane@example.org");
        String second = renew(first).refreshToken();

        clock.advance(properties.reuseGrace().minusSeconds(1));

        assertThat(service.rotate(first)).isEqualTo(new Rotation.Refused(true));
        assertThat(service.rotate(second)).isInstanceOf(Rotation.Renewed.class);
        assertThat(events).isEmpty();
    }

    @Test
    void reuseAfterTheGraceWindowRevokesTheWholeSessionAndRaisesAnEvent() {
        String first = service.issue(userId, "jane@example.org");
        String second = renew(first).refreshToken();

        clock.advance(properties.reuseGrace().plusSeconds(1));

        assertThat(service.rotate(first)).isEqualTo(new Rotation.Refused(false));
        // The legitimate successor dies with the family: whoever holds it must sign in again.
        assertThat(service.rotate(second)).isEqualTo(new Rotation.Refused(false));
        assertThat(events).singleElement().isInstanceOfSatisfying(RefreshTokenReuseDetectedEvent.class, event -> {
            assertThat(event.userId()).isEqualTo(userId);
            assertThat(event.detectedAt()).isEqualTo(clock.instant());
        });
    }

    @Test
    void logoutRevokesTheSessionWhicheverTokenOfItIsSent() {
        String first = service.issue(userId, "jane@example.org");
        String second = renew(first).refreshToken();

        service.revoke(first); // an old token of the family is enough

        assertThat(service.rotate(second)).isEqualTo(new Rotation.Refused(false));
    }

    @Test
    void revokeAllForUserEndsEverySessionOfThatUserOnly() {
        String laptop = service.issue(userId, "jane@example.org");
        String phone = service.issue(userId, "jane@example.org");
        String someoneElse = service.issue(userId + 1, "john@example.org");

        service.revokeAllForUser(userId);

        assertThat(service.rotate(laptop)).isEqualTo(new Rotation.Refused(false));
        assertThat(service.rotate(phone)).isEqualTo(new Rotation.Refused(false));
        assertThat(service.rotate(someoneElse)).isInstanceOf(Rotation.Renewed.class);
    }

    @Test
    void aSessionEndsAtItsAbsoluteLifetimeHoweverActive() {
        String token = service.issue(userId, "jane@example.org");
        for (int i = 0; i < 3; i++) {
            clock.advance(Duration.ofHours(1));
            token = renew(token).refreshToken();
        }

        clock.set(T0.plus(properties.absoluteTtl()));

        assertThat(service.rotate(token)).isEqualTo(new Rotation.Refused(false));
    }

    @Test
    void unknownBlankOrMissingTokensAreRefused() {
        assertThat(service.rotate("not-a-token-we-issued")).isEqualTo(new Rotation.Refused(false));
        assertThat(service.rotate("")).isEqualTo(new Rotation.Refused(false));
        assertThat(service.rotate(null)).isEqualTo(new Rotation.Refused(false));
    }

    @Test
    void redisNeverHoldsARawToken() {
        String first = service.issue(userId, "jane@example.org");
        String second = renew(first).refreshToken();

        List<String> everything = new ArrayList<>();
        for (String key : redis.keys("assofin:refresh:*")) {
            everything.add(key);
            switch (redis.type(key).code()) {
                case "hash" -> {
                    Map<Object, Object> fields = redis.opsForHash().entries(key);
                    fields.forEach((field, value) -> everything.add(field + "=" + value));
                }
                case "set" -> everything.addAll(redis.opsForSet().members(key));
                default -> everything.add(redis.opsForValue().get(key));
            }
        }

        assertThat(everything).isNotEmpty().noneMatch(s -> s.contains(first) || s.contains(second));
        assertThat(redis.hasKey("assofin:refresh:token:" + RefreshTokenService.hash(first)))
                .isTrue();
    }

    @Test
    void concurrentRefreshesWithTheSameTokenHaveExactlyOneWinner() throws Exception {
        String token = service.issue(userId, "jane@example.org");
        int threads = 16;
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Rotation>> results = new ArrayList<>();

        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            for (int i = 0; i < threads; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    return service.rotate(token);
                }));
            }
            start.countDown();

            List<Rotation> outcomes = new ArrayList<>();
            for (Future<Rotation> result : results) {
                outcomes.add(result.get());
            }
            assertThat(outcomes).filteredOn(Rotation.Renewed.class::isInstance).hasSize(1);
            // The losers are told they lost a race, so their responses don't clear the winner's cookies.
            assertThat(outcomes)
                    .filteredOn(Rotation.Refused.class::isInstance)
                    .hasSize(threads - 1)
                    .allMatch(outcome -> ((Rotation.Refused) outcome).concurrent());
        }
        assertThat(events).isEmpty();
    }

    private Rotation.Renewed renew(String token) {
        Rotation rotation = service.rotate(token);
        assertThat(rotation).isInstanceOf(Rotation.Renewed.class);
        return (Rotation.Renewed) rotation;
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
