package com.association.assofin.shared.security.throttle;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Limits on login and session renewal (SEC-06). Each limit is a counter in a fixed window that starts
 * with its first hit, so a burst at the end of one window and the start of the next can reach twice the
 * limit: enough to stop guessing, without a sliding log per client.
 *
 * <p>The defaults stay within OWASP ASVS (at most 100 failed attempts per account and hour) and leave
 * room for an association whose members share one office address.
 *
 * @param maxFailuresPerEmail   failed logins for one email, from any address, before it is refused
 * @param maxFailuresPerAddress failed logins from one client address, for any email
 * @param failureWindow         how long a failure counts
 * @param maxRequestsPerAddress login and refresh requests from one address, failed or not
 * @param requestWindow         the window of that request count
 */
@ConfigurationProperties(prefix = "application.security.auth-throttle")
public record AuthThrottleProperties(
        @DefaultValue("10") int maxFailuresPerEmail,
        @DefaultValue("50") int maxFailuresPerAddress,
        @DefaultValue("15m") Duration failureWindow,
        @DefaultValue("60") int maxRequestsPerAddress,
        @DefaultValue("1m") Duration requestWindow) {

    public AuthThrottleProperties {
        String prefix = "application.security.auth-throttle.";
        requirePositive(prefix + "max-failures-per-email", maxFailuresPerEmail);
        requirePositive(prefix + "max-failures-per-address", maxFailuresPerAddress);
        requirePositive(prefix + "max-requests-per-address", maxRequestsPerAddress);
        requireAtLeastOneSecond(prefix + "failure-window", failureWindow);
        requireAtLeastOneSecond(prefix + "request-window", requestWindow);
    }

    private static void requirePositive(String name, int value) {
        if (value < 1) {
            throw new IllegalArgumentException(name + " must be at least 1, was " + value);
        }
    }

    private static void requireAtLeastOneSecond(String name, Duration value) {
        if (value.compareTo(Duration.ofSeconds(1)) < 0) {
            throw new IllegalArgumentException(name + " must be at least 1s, was " + value);
        }
    }
}
