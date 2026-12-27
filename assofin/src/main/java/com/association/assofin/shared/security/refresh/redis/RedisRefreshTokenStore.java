package com.association.assofin.shared.security.refresh.redis;

import com.association.assofin.shared.error.SessionStoreUnavailableException;
import com.association.assofin.shared.security.refresh.RefreshTokenStore;
import com.association.assofin.shared.security.refresh.RotationResult;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

/**
 * Redis adapter of {@link RefreshTokenStore} (AUTH-02). Boot's auto-configured
 * {@link StringRedisTemplate}, no custom configuration (ARC-03).
 *
 * <p>Keys, all under {@value #PREFIX} (a new namespace: AUTH-01's keys, of other types, can't collide):
 * <ul>
 *   <li>{@code session:<sid>}: hash {@code userId, version, currentHash, previousHash, rotatedAt,
 *       absoluteExpiresAt}. One per session, however many rotations. TTL = the idle limit, capped by the
 *       absolute end. {@code absoluteExpiresAt} is in epoch seconds (as the JWT's {@code exp}),
 *       {@code rotatedAt} in epoch milliseconds.
 *   <li>{@code user:<id>}: sorted set of the user's session ids, scored by their absolute end (epoch
 *       seconds). Ended entries are dropped at each login; an idle-expired one may stay until then, at
 *       most until its own absolute end. It only serves "revoke all sessions" and never grants anything.
 * </ul>
 *
 * <p>Every change is a Lua script (src/main/resources/redis): Redis runs a script without interleaving
 * any other command, which makes each decision atomic (the lesson of BUG-07). Revoking one session
 * builds the index key from the stored owner, which works on one Redis server but not on Redis Cluster.
 *
 * <p>Atomic is not durable: with {@code appendonly yes}, a crash can lose about the last second of
 * writes, and restoring a backup brings back the sessions it contains.
 */
@Component
class RedisRefreshTokenStore implements RefreshTokenStore {

    static final String PREFIX = "assofin:refresh:v2:";

    private static final RedisScript<Long> CREATE = script("refresh-create.lua", Long.class);

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static final RedisScript<List<Object>> ROTATE = (RedisScript) script("refresh-rotate.lua", List.class);

    private static final RedisScript<Long> REVOKE_SESSION = script("refresh-revoke-session.lua", Long.class);
    private static final RedisScript<Long> REVOKE_USER = script("refresh-revoke-user.lua", Long.class);

    private final StringRedisTemplate redis;

    RedisRefreshTokenStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void create(NewSession session, Instant now, Duration idleTtl) {
        long created = call(() -> redis.execute(
                CREATE,
                List.of(sessionKey(session.sessionId()), userKey(session.userId())),
                Long.toString(session.userId()),
                session.tokenHash(),
                Long.toString(session.absoluteExpiry().getEpochSecond()),
                Long.toString(now.toEpochMilli()),
                Long.toString(idleTtl.toMillis()),
                session.sessionId()));
        if (created != 1) {
            // A random 122-bit id already taken, or an end in the past: a bug, never overwrite.
            throw new IllegalStateException("Refresh session not created (script returned " + created + ")");
        }
    }

    @Override
    public RotationResult rotate(RotationRequest request, Instant now, Duration idleTtl, Duration reuseGrace) {
        List<Object> reply = call(() -> redis.execute(
                ROTATE,
                List.of(sessionKey(request.sessionId()), userKey(request.userId())),
                Long.toString(request.userId()),
                Long.toString(request.presentedVersion()),
                request.presentedHash(),
                Long.toString(request.absoluteExpiry().getEpochSecond()),
                request.successorHash(),
                Long.toString(now.toEpochMilli()),
                Long.toString(idleTtl.toMillis()),
                Long.toString(reuseGrace.toMillis()),
                request.sessionId()));
        String outcome = String.valueOf(reply.getFirst());
        if ("ROTATED".equals(outcome)) {
            long newVersion = Long.parseLong(String.valueOf(reply.get(1)));
            if (newVersion != request.presentedVersion() + 1) {
                throw new IllegalStateException(
                        "Rotation returned version " + newVersion + " after " + request.presentedVersion());
            }
            return new RotationResult.Rotated(newVersion);
        }
        return new RotationResult.Rejected(RotationResult.Reason.valueOf(outcome));
    }

    @Override
    public void revokeSession(String sessionId, Instant absoluteExpiry) {
        call(() -> redis.execute(
                REVOKE_SESSION,
                List.of(sessionKey(sessionId)),
                Long.toString(absoluteExpiry.getEpochSecond()),
                sessionId,
                PREFIX));
    }

    @Override
    public void revokeAllForUser(long userId) {
        call(() -> redis.execute(REVOKE_USER, List.of(userKey(userId)), PREFIX));
    }

    static String sessionKey(String sessionId) {
        return PREFIX + "session:" + sessionId;
    }

    static String userKey(long userId) {
        return PREFIX + "user:" + userId;
    }

    /**
     * Only "Redis can't be reached or didn't answer in time" becomes a 503: connection failures and
     * timeouts. After a timeout the outcome is unknown, so nothing is retried. Any other failure, such as
     * a script error or a WRONGTYPE reply, is a bug: it propagates and becomes a 500, instead of hiding
     * behind the access-only login fallback.
     */
    private static <T> T call(Supplier<@Nullable T> command) {
        T result;
        try {
            result = command.get();
        } catch (DataAccessResourceFailureException | TransientDataAccessException e) {
            throw new SessionStoreUnavailableException(e);
        }
        if (result == null) {
            // Only happens inside a pipeline or transaction, which this class never opens.
            throw new IllegalStateException("Redis returned no reply");
        }
        return result;
    }

    private static <T> RedisScript<T> script(String file, Class<T> resultType) {
        return RedisScript.of(new ClassPathResource("redis/" + file), resultType);
    }
}
