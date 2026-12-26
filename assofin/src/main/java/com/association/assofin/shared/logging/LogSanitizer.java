package com.association.assofin.shared.logging;

import org.jspecify.annotations.Nullable;

/**
 * Makes values safe to log (LOG-01). Logs are kept for months and read by many people, so they get
 * no full email address, and no value that can forge a log line.
 */
public final class LogSanitizer {

    private static final int MAX_LENGTH = 200;
    private static final String HIDDEN = "***";

    private LogSanitizer() {}

    /**
     * {@code john.doe@domain.com} becomes {@code j***@domain.com}: enough to tell accounts apart in an
     * investigation, not enough to collect addresses. Anything that isn't an email gives {@code ***}.
     */
    public static String maskEmail(@Nullable String email) {
        if (email == null) {
            return HIDDEN;
        }
        String trimmed = email.strip();
        int at = trimmed.indexOf('@');
        if (at < 1 || at != trimmed.lastIndexOf('@') || at == trimmed.length() - 1) {
            return HIDDEN;
        }
        return sanitize(trimmed.charAt(0) + HIDDEN + trimmed.substring(at));
    }

    /**
     * Removes line breaks, which would let a value start a fake log line (CWE-117), and cuts the value
     * to {@value #MAX_LENGTH} characters.
     */
    public static @Nullable String sanitize(@Nullable String value) {
        if (value == null) {
            return null;
        }
        String oneLine = value.replace("\r", "").replace("\n", "");
        return oneLine.length() > MAX_LENGTH ? oneLine.substring(0, MAX_LENGTH) : oneLine;
    }
}
