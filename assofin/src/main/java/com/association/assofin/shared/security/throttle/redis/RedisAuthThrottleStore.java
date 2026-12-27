package com.association.assofin.shared.security.throttle.redis;

import com.association.assofin.shared.security.throttle.AuthThrottleStore;
import com.association.assofin.shared.security.throttle.ThrottleStoreUnavailableException;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

/**
 * Redis adapter of {@link AuthThrottleStore} (SEC-06). Keys, all under {@value #PREFIX}, are plain
 * counters that expire with their window:
 * <ul>
 *   <li>{@code requests:addr:<id>}: login and refresh requests from an address;
 *   <li>{@code login-fail:email:<id>} and {@code login-fail:addr:<id>}: failed logins.
 * </ul>
 * Each operation is one Lua script, so checking and counting can't be interleaved with another request.
 * The ids are SHA-256 fingerprints: no email or address is stored in clear.
 */
@Component
class RedisAuthThrottleStore implements AuthThrottleStore {

    static final String PREFIX = "assofin:throttle:v1:";

    private static final RedisScript<Long> HIT = script("throttle-hit.lua");
    private static final RedisScript<Long> LOGIN_BEGIN = script("throttle-login-begin.lua");
    private static final RedisScript<Long> LOGIN_END = script("throttle-login-end.lua");

    private final StringRedisTemplate redis;

    RedisAuthThrottleStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public Optional<Duration> countRequest(String addressId, int limit, Duration window) {
        long waitMillis = call(() -> redis.execute(
                HIT,
                List.of(PREFIX + "requests:addr:" + addressId),
                Integer.toString(limit),
                Long.toString(window.toMillis())));
        return toWait(waitMillis);
    }

    @Override
    public Optional<Duration> beginLogin(
            String emailId, String addressId, int emailLimit, int addressLimit, Duration window) {
        long waitMillis = call(() -> redis.execute(
                LOGIN_BEGIN,
                failureKeys(emailId, addressId),
                Integer.toString(emailLimit),
                Integer.toString(addressLimit),
                Long.toString(window.toMillis())));
        return toWait(waitMillis);
    }

    @Override
    public void endLogin(String emailId, String addressId, boolean succeeded) {
        call(() -> redis.execute(LOGIN_END, failureKeys(emailId, addressId), succeeded ? "success" : "cancel"));
    }

    private static List<String> failureKeys(String emailId, String addressId) {
        return List.of(PREFIX + "login-fail:email:" + emailId, PREFIX + "login-fail:addr:" + addressId);
    }

    private static Optional<Duration> toWait(long waitMillis) {
        return waitMillis > 0 ? Optional.of(Duration.ofMillis(waitMillis)) : Optional.empty();
    }

    /** Same rule as the refresh-token store: only a connection failure or a timeout is an outage. */
    private static <T> T call(Supplier<@Nullable T> command) {
        T result;
        try {
            result = command.get();
        } catch (DataAccessResourceFailureException | TransientDataAccessException e) {
            throw new ThrottleStoreUnavailableException(e);
        }
        if (result == null) {
            throw new IllegalStateException("Redis returned no reply");
        }
        return result;
    }

    private static RedisScript<Long> script(String file) {
        return RedisScript.of(new ClassPathResource("redis/" + file), Long.class);
    }
}
