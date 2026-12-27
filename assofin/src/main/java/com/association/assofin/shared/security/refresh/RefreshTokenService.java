package com.association.assofin.shared.security.refresh;

import com.association.assofin.shared.security.jwt.JwtService;
import com.association.assofin.shared.security.jwt.RefreshTokenClaims;
import io.jsonwebtoken.JwtException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * Issues, verifies, rotates and revokes refresh tokens (AUTH-02).
 *
 * <p>A refresh token is a JWT signed with its own key ({@link JwtService#generateRefreshToken}). It
 * names its session ({@code sid}) and carries a {@code version}, +1 at each rotation. Redis keeps one
 * record per session: the current version and the hashes of the current and previous tokens. That is
 * enough to recognize a reuse: a validly signed version 2 arriving while the session is at version 5
 * can only be a copy, because the server issued it and has replaced it since. No history is kept.
 *
 * <p>The store only receives SHA-256 hashes of the exact compact tokens.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenStore store;
    private final RefreshTokenProperties properties;
    private final JwtService jwtService;
    private final Clock clock;
    private final ApplicationEventPublisher events;

    /** What {@link #rotate} gives back. */
    public sealed interface Rotation {

        /** The committed successor: the only new token that may reach a client. */
        record Renewed(IssuedRefreshToken refreshToken) implements Rotation {}

        /**
         * Nothing issued. {@code concurrent}: the exact previous token within the grace window, so a
         * concurrent refresh won and is setting the new cookies; this response must not touch them.
         */
        record Refused(boolean concurrent) implements Rotation {}
    }

    /** Starts a session (version 1) for a user who just logged in, and returns its first token. */
    public IssuedRefreshToken issue(long userId, String email) {
        Instant now = clock.instant();
        // JWT dates have no milliseconds: cut once here, so the token and Redis hold the same instant.
        Instant end = now.plus(properties.absoluteTtl()).truncatedTo(ChronoUnit.SECONDS);
        RefreshTokenClaims claims = new RefreshTokenClaims(email, newId(), 1, newId(), end);
        String token = jwtService.generateRefreshToken(claims);
        // Stored before the cookie exists: a failure here leaves no usable token anywhere.
        store.create(
                new RefreshTokenStore.NewSession(claims.sessionId(), userId, hash(token), end),
                now,
                properties.idleTtl());
        return new IssuedRefreshToken(token, timeLeft(end, now));
    }

    /**
     * The claims of a genuine refresh token, or empty: missing, malformed, forged, another key or kind,
     * expired. Redis is not read, so an invalid token can't affect any session.
     */
    public Optional<RefreshTokenClaims> verify(@Nullable String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(jwtService.validateRefreshToken(token));
        } catch (JwtException e) {
            log.debug("Refresh token refused: {}", e.getClass().getSimpleName());
            return Optional.empty();
        }
    }

    /**
     * Rotates a verified token of the verified user {@code userId}. The successor is signed first: if
     * signing fails, nothing was sent to Redis and the presented token is still usable. Only a successor
     * Redis confirmed is returned; a losing candidate is discarded unseen.
     */
    public Rotation rotate(RefreshTokenClaims presented, String presentedToken, long userId) {
        Instant now = clock.instant();
        String successor = jwtService.generateRefreshToken(presented.successor(newId()));
        var request = new RefreshTokenStore.RotationRequest(
                presented.sessionId(),
                userId,
                presented.version(),
                hash(presentedToken),
                presented.expiresAt(),
                hash(successor));
        RotationResult result = store.rotate(request, now, properties.idleTtl(), properties.reuseGrace());
        return switch (result) {
            case RotationResult.Rotated rotated ->
                new Rotation.Renewed(new IssuedRefreshToken(successor, timeLeft(presented.expiresAt(), now)));
            case RotationResult.Rejected rejected -> refuse(rejected.reason(), presented, userId, now);
        };
    }

    /** Ends the session this verified token belongs to (logout, or its user can no longer sign in). */
    public void revoke(RefreshTokenClaims claims) {
        store.revokeSession(claims.sessionId(), claims.expiresAt());
    }

    /** Ends every session of a user, on every device: call it when a password changes or a user is disabled. */
    public void revokeAllForUser(long userId) {
        store.revokeAllForUser(userId);
    }

    private Rotation refuse(RotationResult.Reason reason, RefreshTokenClaims presented, long userId, Instant now) {
        switch (reason) {
            case REUSE -> {
                log.warn(
                        "Refresh token reuse detected, session revoked [userId={}, session={}, version={}]",
                        userId,
                        presented.sessionId(),
                        presented.version());
                events.publishEvent(new RefreshTokenReuseDetectedEvent(userId, presented.sessionId(), now));
            }
            case MISMATCH ->
                // A genuine signature that doesn't match the session's state: not normal, worth a trace.
                log.warn(
                        "Refresh token does not match its session [userId={}, session={}, version={}]",
                        userId,
                        presented.sessionId(),
                        presented.version());
            case RACE -> log.debug("Refresh lost a race with a concurrent refresh [session={}]", presented.sessionId());
            default -> log.debug("Refresh refused: {} [session={}]", reason, presented.sessionId());
        }
        return new Rotation.Refused(reason == RotationResult.Reason.RACE);
    }

    /** Whole seconds left, rounded down: the cookie never outlives the session. */
    private static Duration timeLeft(Instant end, Instant now) {
        return Duration.ofSeconds(Math.max(0, Duration.between(now, end).toSeconds()));
    }

    /** 122 random bits from SecureRandom: unpredictable session and token ids. */
    private static String newId() {
        return UUID.randomUUID().toString();
    }

    /** SHA-256 in hex of the exact compact token: the only form of a token the store ever sees. */
    public static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required on every Java platform", e);
        }
    }
}
