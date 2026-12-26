package com.association.assofin.shared.security.throttle;

import com.association.assofin.shared.error.TooManyAttemptsException;
import com.association.assofin.shared.logging.audit.AuditEvent;
import com.association.assofin.shared.logging.audit.AuditLogger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

/**
 * Brute-force protection for login and session renewal (SEC-06).
 *
 * <ul>
 *   <li><b>Failed logins</b> are counted per email (any address) and per client address (any email).
 *       At the limit, the next login is refused with 429 <b>before</b> the password is checked, so a
 *       blocked guesser can't learn that a password is right. Unknown and existing emails are counted
 *       alike: the 429 reveals nothing about accounts.
 *   <li><b>Requests</b> to login and refresh are counted per address, failed or not.
 * </ul>
 *
 * <p>The client address is the one the server sees ({@code getRemoteAddr()}); no header is read here.
 * Behind a reverse proxy, set {@code server.forward-headers-strategy} so that Spring takes it from the
 * proxy's header, which it trusts only from internal addresses. Otherwise every client shares the
 * proxy's address and its limits.
 *
 * <p>When the store is down, requests are let through (and an error is logged): like the access-only
 * login of AUTH-01, a Redis outage must not lock everyone out. BCrypt still slows each guess.
 *
 * <p>Known limit: anyone can block an email for one window by failing on purpose (the victim gets 429
 * too). That is the price of a per-account limit; the window is short and the event visible in the logs.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthThrottle {

    private final AuthThrottleStore store;
    private final AuthThrottleProperties limits;
    private final AuditLogger audit;

    /** A login attempt counted in advance by {@link #beginLogin}; {@code counted} is false during an outage. */
    public record LoginAttempt(String emailId, String addressId, boolean counted) {}

    /**
     * Counts a login or refresh request from this address.
     *
     * @throws TooManyAttemptsException over the request limit
     */
    public void checkRequest(String clientAddress) {
        String addressId = fingerprint(Objects.requireNonNull(clientAddress, "clientAddress"));
        Optional<Duration> wait =
                guarded(() -> store.countRequest(addressId, limits.maxRequestsPerAddress(), limits.requestWindow()));
        if (wait != null && wait.isPresent()) {
            audit.failure(AuditEvent.AUTH_THROTTLED).reason("TOO_MANY_REQUESTS").warn();
            throw new TooManyAttemptsException(wait.get());
        }
    }

    /**
     * Counts the request, then starts a login attempt for this email, counted as a failure until
     * {@link #loginSucceeded} or {@link #loginCancelled} says otherwise.
     *
     * @throws TooManyAttemptsException over a limit; nothing else is checked then
     */
    public LoginAttempt beginLogin(String email, String clientAddress) {
        checkRequest(clientAddress);
        String emailId = fingerprint(normalize(email));
        String addressId = fingerprint(clientAddress);
        Optional<Duration> wait = guarded(() -> store.beginLogin(
                emailId,
                addressId,
                limits.maxFailuresPerEmail(),
                limits.maxFailuresPerAddress(),
                limits.failureWindow()));
        if (wait == null) {
            return new LoginAttempt(emailId, addressId, false);
        }
        if (wait.isPresent()) {
            audit.failure(AuditEvent.AUTH_THROTTLED)
                    .email(email)
                    .reason("TOO_MANY_FAILURES")
                    .warn();
            throw new TooManyAttemptsException(wait.get());
        }
        return new LoginAttempt(emailId, addressId, true);
    }

    /** The password was right: the email's failures are cleared. */
    public void loginSucceeded(LoginAttempt attempt) {
        end(attempt, true);
    }

    /** The attempt failed for a reason other than the credentials (e.g. the database): it doesn't count. */
    public void loginCancelled(LoginAttempt attempt) {
        end(attempt, false);
    }

    private void end(LoginAttempt attempt, boolean succeeded) {
        if (attempt.counted()) {
            guarded(() -> {
                store.endLogin(attempt.emailId(), attempt.addressId(), succeeded);
                return Boolean.TRUE;
            });
        }
    }

    /** The store's answer, or {@code null} when it can't be reached (the request is then let through). */
    private <T> @Nullable T guarded(Supplier<T> call) {
        try {
            return call.get();
        } catch (ThrottleStoreUnavailableException e) {
            log.error("Login limits not applied: the throttle store is unavailable", e.getCause());
            return null;
        }
    }

    /** Lookups ignore case and surrounding spaces, so must the count: {@code A@x.org} is {@code a@x.org}. */
    private static String normalize(String email) {
        return Objects.requireNonNull(email, "email").strip().toLowerCase(Locale.ROOT);
    }

    private static String fingerprint(String value) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha256.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by every Java platform", e);
        }
    }
}
