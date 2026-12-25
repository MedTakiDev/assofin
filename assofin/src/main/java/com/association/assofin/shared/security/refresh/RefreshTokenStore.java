package com.association.assofin.shared.security.refresh;

import java.time.Duration;
import java.time.Instant;

/**
 * Where refresh-token sessions live (port; the adapter is {@code redis.RedisRefreshTokenStore}). It
 * only ever sees the SHA-256 <b>hash</b> of a token, never the token itself.
 *
 * <p>A <b>family</b> is one login: every token obtained by rotating it belongs to the same family, and
 * revoking the family ends the session on every token at once.
 *
 * <p>Every method throws {@link com.association.assofin.shared.error.SessionStoreUnavailableException}
 * when the store can't be reached.
 */
public interface RefreshTokenStore {

    /**
     * Starts a family with its first token.
     *
     * @param tokenTtl   how long the first token lives unused (the idle lifetime)
     * @param sessionTtl how long the family lives at most (until {@code absoluteExpiry})
     */
    void create(
            String tokenHash,
            String familyId,
            long userId,
            String email,
            Instant absoluteExpiry,
            Duration tokenTtl,
            Duration sessionTtl);

    /**
     * Atomically replaces {@code oldHash} by {@code newHash} in the same family: of two concurrent calls
     * with the same old token, exactly one gets {@link RotationResult.Rotated}.
     */
    RotationResult rotate(String oldHash, String newHash, Instant now, Duration idleTtl, Duration reuseGrace);

    /** Ends the family of this token, if it exists. */
    void revokeFamilyOf(String tokenHash);

    /** Ends every family of this user (every device). */
    void revokeAllForUser(long userId);
}
