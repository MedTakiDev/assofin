package com.association.assofin.shared.security.refresh;

import java.time.Duration;

/**
 * A refresh token ready for its cookie (AUTH-02).
 *
 * @param token  the compact signed JWT
 * @param maxAge the time left in the session, in whole seconds: the cookie's {@code Max-Age}. It
 *               shrinks at each rotation and is never a new full lifetime
 */
public record IssuedRefreshToken(String token, Duration maxAge) {

    /** Never print the token: this record can end up in a log or a debugger view. */
    @Override
    public String toString() {
        return "IssuedRefreshToken[token=***, maxAge=" + maxAge + "]";
    }
}
