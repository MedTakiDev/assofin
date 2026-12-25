package com.association.assofin.shared.security.refresh;

import java.time.Instant;

/**
 * Audit event (AUTH-01): a refresh token was used again after it had been rotated, so either the user
 * or an attacker holds a stolen copy. The session family has already been revoked when this is
 * published. Listeners (an audit log, an alert) can be added without touching the token code (LOG-01).
 */
public record RefreshTokenReuseDetectedEvent(long userId, String familyId, Instant detectedAt) {}
