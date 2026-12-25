package com.association.assofin.auth.service;

import org.jspecify.annotations.Nullable;

/**
 * The two tokens of a signed-in session (AUTH-01). Internal only: the controller puts each one in its
 * HttpOnly cookie, and neither ever appears in a response body.
 *
 * @param refreshToken {@code null} when the login happened while the session store was down: the
 *                     session then ends with the access token
 */
public record IssuedTokens(String accessToken, @Nullable String refreshToken) {

    /** Never print the tokens: this record can end up in a log or a debugger view. */
    @Override
    public String toString() {
        return "IssuedTokens[accessToken=***, refreshToken=***]";
    }
}
