package com.association.assofin.shared.error;

import java.time.Duration;
import java.util.Objects;

/**
 * 429: too many login or refresh attempts (SEC-06). The same message whatever limit was reached, and
 * whether or not the email exists. {@link GlobalExceptionHandler} adds a {@code Retry-After} header.
 */
public class TooManyAttemptsException extends BusinessException {

    private final Duration retryAfter;

    public TooManyAttemptsException(Duration retryAfter) {
        super(BusinessErrorCodes.TOO_MANY_ATTEMPTS, "Too many attempts. Please wait before trying again.");
        this.retryAfter = Objects.requireNonNull(retryAfter, "retryAfter");
    }

    /** Whole seconds, rounded up and at least 1: {@code Retry-After} has no fractions. */
    public long retryAfterSeconds() {
        long seconds = retryAfter.toSeconds() + (retryAfter.toNanosPart() > 0 ? 1 : 0);
        return Math.max(1, seconds);
    }
}
