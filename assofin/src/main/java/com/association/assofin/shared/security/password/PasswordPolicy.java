package com.association.assofin.shared.security.password;

import java.nio.charset.StandardCharsets;

/** The limits behind {@link ValidPassword}. */
public final class PasswordPolicy {

    /** Minimum length in characters (Unicode code points), as recommended by OWASP for passwords alone. */
    public static final int MIN_LENGTH = 12;

    /** BCrypt only uses the first 72 bytes of a password; Spring Security rejects longer ones. */
    public static final int MAX_BYTES = 72;

    private PasswordPolicy() {}

    public static boolean isSatisfiedBy(String password) {
        return password.codePointCount(0, password.length()) >= MIN_LENGTH
                && password.getBytes(StandardCharsets.UTF_8).length <= MAX_BYTES;
    }
}
