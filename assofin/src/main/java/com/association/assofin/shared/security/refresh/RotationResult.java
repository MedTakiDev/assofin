package com.association.assofin.shared.security.refresh;

import org.jspecify.annotations.Nullable;

/** What {@link RefreshTokenStore#rotate} did. */
public sealed interface RotationResult {

    /** The old token is now spent; the new one is active in the same family. */
    record Rotated(String familyId, long userId, String email) implements RotationResult {}

    /** Nothing changed (except for {@link Reason#REUSE}, which ended the family). */
    record Rejected(
            Reason reason,
            @Nullable String familyId,
            @Nullable Long userId) implements RotationResult {}

    enum Reason {
        /** Unknown token, or unused for longer than the idle lifetime. */
        UNKNOWN,
        /** The family was ended: logout, reuse, or every session of the user revoked. */
        REVOKED,
        /** The family reached its absolute lifetime. */
        EXPIRED,
        /** Already rotated a moment ago: a concurrent refresh (two tabs) won. The family stays alive. */
        RACE,
        /** Already rotated, and sent again after the grace window: likely a stolen token. Family ended. */
        REUSE
    }
}
