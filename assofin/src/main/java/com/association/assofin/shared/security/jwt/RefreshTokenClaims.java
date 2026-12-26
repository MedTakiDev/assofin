package com.association.assofin.shared.security.jwt;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * What a refresh token says once its signature and profile are verified (AUTH-02). Only
 * {@link JwtService#validateRefreshToken} creates one from a token, so holding an instance means the
 * values are genuine. {@link JwtService#generateRefreshToken} signs one.
 *
 * @param email     {@code sub}: who the session belongs to; users are loaded by email
 * @param sessionId {@code sid}: the session (one login), stable across rotations
 * @param version   {@code version}: 1 at login, +1 at each accepted rotation
 * @param tokenId   {@code jti}: unique per token
 * @param expiresAt {@code exp}: the session's fixed absolute end, in whole seconds
 */
public record RefreshTokenClaims(String email, String sessionId, long version, String tokenId, Instant expiresAt) {

    /**
     * The highest version a token may carry. Lua numbers (doubles) are exact up to 2^53, and the
     * successor of this version must still be exact.
     */
    public static final long MAX_VERSION = (1L << 53) - 2;

    public RefreshTokenClaims {
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(sessionId, "sessionId");
        Objects.requireNonNull(tokenId, "tokenId");
        Objects.requireNonNull(expiresAt, "expiresAt");
        if (version < 1 || version > MAX_VERSION) {
            throw new IllegalArgumentException("version must be between 1 and " + MAX_VERSION + ", was " + version);
        }
        if (!expiresAt.equals(expiresAt.truncatedTo(ChronoUnit.SECONDS))) {
            throw new IllegalArgumentException("expiresAt must be whole seconds (JWT NumericDate), was " + expiresAt);
        }
    }

    /** The next token of the same session: same email, session and end; new version and id. */
    public RefreshTokenClaims successor(String newTokenId) {
        return new RefreshTokenClaims(email, sessionId, version + 1, newTokenId, expiresAt);
    }
}
