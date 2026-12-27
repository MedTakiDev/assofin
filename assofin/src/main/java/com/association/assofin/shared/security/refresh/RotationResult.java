package com.association.assofin.shared.security.refresh;

/** What {@link RefreshTokenStore#rotate} did (AUTH-02). One reason per row of the answer table. */
public sealed interface RotationResult {

    /** The presented token was the current one; the successor is now current, at {@code newVersion}. */
    record Rotated(long newVersion) implements RotationResult {}

    /** Nothing was issued. Only {@link Reason#REUSE} changed anything: it ended the session. */
    record Rejected(Reason reason) implements RotationResult {}

    enum Reason {
        /** No session: never existed, logged out, revoked, or unused past the idle limit. Never recreated. */
        UNKNOWN,
        /** The session reached its absolute end. */
        EXPIRED,
        /**
         * The exact previous token, within the grace window after its rotation: a concurrent refresh
         * (two tabs) won. Nothing changes, not even the TTL.
         */
        RACE,
        /**
         * A genuine older token came back: the previous one after the grace window, or any older
         * version. Someone kept a copy, so the session was ended.
         */
        REUSE,
        /**
         * Doesn't match the session: another owner or end, a future version, or the right version
         * with another hash. Refused without ending the session, which a valid token still controls.
         */
        MISMATCH
    }
}
