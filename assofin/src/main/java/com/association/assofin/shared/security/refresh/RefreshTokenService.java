package com.association.assofin.shared.security.refresh;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * Issues, rotates and revokes refresh tokens (AUTH-01).
 *
 * <p>A refresh token is 256 random bits, Base64URL-encoded: opaque, not a JWT, so it means nothing
 * outside this server. The store only receives its SHA-256 hash, so someone who reads Redis can't use
 * what they find. No salt is needed: the token itself has full entropy, unlike a password.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenStore store;
    private final RefreshTokenProperties properties;
    private final Clock clock;
    private final ApplicationEventPublisher events;

    /** What {@link #rotate} gives back. */
    public sealed interface Rotation {

        /** The successor token, and who the session belongs to. */
        record Renewed(String refreshToken, long userId, String email) implements Rotation {}

        /**
         * The token can't be used. {@code concurrent} means another request rotated it a moment ago:
         * that request has set the new cookies, so this response must not clear them.
         */
        record Refused(boolean concurrent) implements Rotation {}
    }

    /** Starts a session (a new family) for a user who just logged in, and returns its first token. */
    public String issue(long userId, String email) {
        String token = newToken();
        Duration session = properties.absoluteTtl();
        store.create(
                hash(token),
                UUID.randomUUID().toString(),
                userId,
                email,
                clock.instant().plus(session),
                properties.idleTtl(),
                session);
        return token;
    }

    /**
     * Spends {@code token} and returns its successor. A reuse after the grace window has already
     * revoked the whole session in the store; here it is logged and published as an audit event.
     */
    public Rotation rotate(@Nullable String token) {
        if (token == null || token.isBlank()) {
            return new Rotation.Refused(false);
        }
        String next = newToken();
        RotationResult result =
                store.rotate(hash(token), hash(next), clock.instant(), properties.idleTtl(), properties.reuseGrace());
        return switch (result) {
            case RotationResult.Rotated rotated -> new Rotation.Renewed(next, rotated.userId(), rotated.email());
            case RotationResult.Rejected rejected -> refuse(rejected);
        };
    }

    /** Logout: ends the session of this token, wherever the token is in its rotation. */
    public void revoke(@Nullable String token) {
        if (token != null && !token.isBlank()) {
            store.revokeFamilyOf(hash(token));
        }
    }

    /** Ends every session of a user, on every device: call it when a password changes or a user is disabled. */
    public void revokeAllForUser(long userId) {
        store.revokeAllForUser(userId);
    }

    private Rotation refuse(RotationResult.Rejected rejected) {
        switch (rejected.reason()) {
            case REUSE -> {
                log.warn(
                        "Refresh token reuse detected, session revoked [userId={}, family={}]",
                        rejected.userId(),
                        rejected.familyId());
                if (rejected.userId() != null && rejected.familyId() != null) {
                    events.publishEvent(new RefreshTokenReuseDetectedEvent(
                            rejected.userId(), rejected.familyId(), clock.instant()));
                }
            }
            case RACE -> log.debug("Refresh lost a race with a concurrent refresh [family={}]", rejected.familyId());
            default -> log.debug("Refresh refused: {}", rejected.reason());
        }
        return new Rotation.Refused(rejected.reason() == RotationResult.Reason.RACE);
    }

    private static String newToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** SHA-256 in hex: the only form of a token the store ever sees. */
    public static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required on every Java platform", e);
        }
    }
}
