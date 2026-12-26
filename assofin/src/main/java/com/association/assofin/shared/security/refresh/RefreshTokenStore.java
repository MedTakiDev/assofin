package com.association.assofin.shared.security.refresh;

import java.time.Duration;
import java.time.Instant;

/**
 * Where refresh sessions live (port; the adapter is {@code redis.RedisRefreshTokenStore}). AUTH-02:
 * <b>one record per session</b>, whatever the number of rotations, plus each user's list of sessions.
 * The store only ever sees SHA-256 <b>hashes</b> of tokens, never a token, and no email.
 *
 * <p>Every method throws {@link com.association.assofin.shared.error.SessionStoreUnavailableException}
 * when the store can't be reached or doesn't answer in time. Any other failure (a script or type
 * error) is a bug and propagates as it is.
 */
public interface RefreshTokenStore {

    /** A session to start at login, with its first token's hash. */
    record NewSession(String sessionId, long userId, String tokenHash, Instant absoluteExpiry) {}

    /**
     * A rotation attempt. Every value comes from a verified token, the verified user, or the prepared
     * successor.
     */
    record RotationRequest(
            String sessionId,
            long userId,
            long presentedVersion,
            String presentedHash,
            Instant absoluteExpiry,
            String successorHash) {}

    /**
     * Starts a session at version 1 and adds it to the user's list. Never overwrites an existing
     * session.
     */
    void create(NewSession session, Instant now, Duration idleTtl);

    /**
     * Applies the answer table atomically: of two concurrent calls with the same current token, exactly
     * one gets {@link RotationResult.Rotated}.
     */
    RotationResult rotate(RotationRequest request, Instant now, Duration idleTtl, Duration reuseGrace);

    /** Ends a session (logout, user disabled), if it exists and has this absolute end. */
    void revokeSession(String sessionId, Instant absoluteExpiry);

    /** Ends every session of a user (every device). Sessions already gone are ignored. */
    void revokeAllForUser(long userId);
}
