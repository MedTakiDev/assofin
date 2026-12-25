package com.association.assofin.shared.security.refresh.redis;

import com.association.assofin.shared.error.SessionStoreUnavailableException;
import com.association.assofin.shared.security.refresh.RefreshTokenStore;
import com.association.assofin.shared.security.refresh.RotationResult;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

/**
 * Redis adapter of {@link RefreshTokenStore} (AUTH-01). Uses Boot's auto-configured
 * {@link StringRedisTemplate}, no custom configuration (ARC-03).
 *
 * <p>Keys, all under {@value #PREFIX}:
 * <ul>
 *   <li>{@code token:<sha256>}: hash {@code family, user, email, abs, state[, rotated]}. An active
 *       token expires after the idle lifetime; a rotated one is kept until the session's absolute end,
 *       so that sending it again is recognized as a reuse.
 *   <li>{@code family:<id>}: hash {@code user, email, abs}; expires at the absolute end. Deleting it
 *       revokes every token of the session at once, without having to find them.
 *   <li>{@code user:<id>}: set of the user's family ids, for "revoke all sessions".
 * </ul>
 *
 * <p>Every change that touches more than one key is a Lua script (src/main/resources/redis): Redis
 * runs a script without interleaving any other command, which makes rotation atomic (the lesson of
 * BUG-07). The scripts build the family and user keys from stored fields, which is fine on a single
 * Redis server but not on Redis Cluster.
 */
@Slf4j
@Component
class RedisRefreshTokenStore implements RefreshTokenStore {

    static final String PREFIX = "assofin:refresh:";

    private static final RedisScript<Long> CREATE = script("refresh-create.lua", Long.class);

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static final RedisScript<List<Object>> ROTATE = (RedisScript) script("refresh-rotate.lua", List.class);

    private static final RedisScript<Long> REVOKE_FAMILY = script("refresh-revoke-family.lua", Long.class);
    private static final RedisScript<Long> REVOKE_USER = script("refresh-revoke-user.lua", Long.class);

    private final StringRedisTemplate redis;

    RedisRefreshTokenStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public void create(
            String tokenHash,
            String familyId,
            long userId,
            String email,
            Instant absoluteExpiry,
            Duration tokenTtl,
            Duration sessionTtl) {
        call(() -> redis.execute(
                CREATE,
                List.of(tokenKey(tokenHash), PREFIX + "family:" + familyId, userKey(userId)),
                familyId,
                Long.toString(userId),
                email,
                Long.toString(absoluteExpiry.toEpochMilli()),
                Long.toString(tokenTtl.toMillis()),
                Long.toString(sessionTtl.toMillis())));
    }

    @Override
    public RotationResult rotate(String oldHash, String newHash, Instant now, Duration idleTtl, Duration reuseGrace) {
        List<Object> reply = call(() -> redis.execute(
                ROTATE,
                List.of(tokenKey(oldHash), tokenKey(newHash)),
                Long.toString(now.toEpochMilli()),
                Long.toString(idleTtl.toMillis()),
                Long.toString(reuseGrace.toMillis()),
                PREFIX));
        String outcome = String.valueOf(reply.getFirst());
        if ("ROTATED".equals(outcome)) {
            return new RotationResult.Rotated(
                    String.valueOf(reply.get(1)),
                    Long.parseLong(String.valueOf(reply.get(2))),
                    String.valueOf(reply.get(3)));
        }
        return new RotationResult.Rejected(
                RotationResult.Reason.valueOf(outcome),
                reply.size() > 1 ? String.valueOf(reply.get(1)) : null,
                reply.size() > 2 ? Long.valueOf(String.valueOf(reply.get(2))) : null);
    }

    @Override
    public void revokeFamilyOf(String tokenHash) {
        call(() -> redis.execute(REVOKE_FAMILY, List.of(tokenKey(tokenHash)), PREFIX));
    }

    @Override
    public void revokeAllForUser(long userId) {
        call(() -> redis.execute(REVOKE_USER, List.of(userKey(userId)), PREFIX));
    }

    private static String tokenKey(String hash) {
        return PREFIX + "token:" + hash;
    }

    private static String userKey(long userId) {
        return PREFIX + "user:" + userId;
    }

    /**
     * Connection refused, timeout, script error: every Redis failure is a {@link DataAccessException}.
     * It becomes a 503; the cause (which can name the host) is logged by the exception handler only.
     */
    private static <T> T call(Supplier<@Nullable T> command) {
        T result;
        try {
            result = command.get();
        } catch (DataAccessException e) {
            throw new SessionStoreUnavailableException(e);
        }
        if (result == null) {
            // Only happens inside a pipeline or transaction, which this class never opens.
            throw new SessionStoreUnavailableException(new IllegalStateException("Redis returned no reply"));
        }
        return result;
    }

    private static <T> RedisScript<T> script(String file, Class<T> resultType) {
        return RedisScript.of(new ClassPathResource("redis/" + file), resultType);
    }
}
