package com.association.assofin.auth.service;

import com.association.assofin.auth.dto.request.AuthenticationRequestDTO;
import com.association.assofin.shared.error.SessionRevocationUnavailableException;
import com.association.assofin.shared.error.SessionStoreUnavailableException;
import com.association.assofin.shared.logging.audit.AuditEvent;
import com.association.assofin.shared.logging.audit.AuditLogger;
import com.association.assofin.shared.security.AuthenticatedUser;
import com.association.assofin.shared.security.jwt.JwtService;
import com.association.assofin.shared.security.jwt.RefreshTokenClaims;
import com.association.assofin.shared.security.refresh.IssuedRefreshToken;
import com.association.assofin.shared.security.refresh.RefreshTokenService;
import com.association.assofin.shared.security.refresh.RefreshTokenService.Rotation;
import com.association.assofin.shared.security.throttle.AuthThrottle;
import com.association.assofin.shared.security.throttle.AuthThrottle.LoginAttempt;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Login, session renewal and logout. The access token is a short JWT checked by the filter without
 * Redis (the user is read from PostgreSQL on each request). The refresh token is a JWT of its own kind,
 * rotated on every use, whose session lives in Redis (AUTH-01, AUTH-02). Login and refresh attempts
 * are limited by {@link AuthThrottle} (SEC-06).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserDetailsService userDetailsService;
    private final AuthThrottle authThrottle;
    private final AuditLogger audit;

    /** What {@link #refresh} gives back. */
    public sealed interface RefreshResult {

        record Renewed(IssuedTokens tokens) implements RefreshResult {}

        /** See {@link Rotation.Refused#concurrent()}. */
        record Refused(boolean concurrent) implements RefreshResult {}
    }

    /**
     * Checks the limits first (429 before any password check), then the credentials. A wrong password,
     * an unknown email and a locked or disabled account all count as one failure, so the limits reveal
     * nothing about accounts. A failure of the server itself (the user couldn't be loaded) doesn't count.
     *
     * @param clientAddress the address the server sees, used for the per-address limits
     */
    public IssuedTokens authenticate(AuthenticationRequestDTO authenticationRequest, String clientAddress) {
        LoginAttempt attempt = authThrottle.beginLogin(authenticationRequest.email(), clientAddress);
        Authentication auth;
        try {
            auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    authenticationRequest.email(), authenticationRequest.password()));
        } catch (RuntimeException e) {
            // DaoAuthenticationProvider wraps a failure to load the user (database down) in
            // InternalAuthenticationServiceException, itself an AuthenticationException: not a guess.
            if (!(e instanceof AuthenticationException) || e instanceof InternalAuthenticationServiceException) {
                authThrottle.loginCancelled(attempt);
            }
            throw e;
        }
        authThrottle.loginSucceeded(attempt);
        // Explicit check instead of `assert`, which the JVM skips unless started with -ea.
        if (!(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new IllegalStateException("Authentication returned an unexpected principal type");
        }
        // No claims beyond the identity: a JWT is readable by whoever holds it (SEC-09).
        String accessToken = jwtService.generateToken(user);
        return new IssuedTokens(accessToken, issueRefreshToken(user));
    }

    /**
     * A Redis outage must not lock everyone out: the login then succeeds with an access token only,
     * and the session ends when that token expires. Only an outage does this: any other failure (a bug,
     * a bad configuration) fails the login.
     */
    private @Nullable IssuedRefreshToken issueRefreshToken(AuthenticatedUser user) {
        try {
            return refreshTokenService.issue(user.id(), user.email());
        } catch (SessionStoreUnavailableException e) {
            log.error("Login without a refresh token: the session store is unavailable", e.getCause());
            return null;
        }
    }

    /**
     * Renews the session (AUTH-02), in this order:
     * <ol>
     *   <li>verify the refresh token (signature, kind, claims); an invalid one is refused without
     *       reading Redis, so it can't affect any session;
     *   <li>reload the user by the verified email, <b>before</b> rotating: a database failure here
     *       propagates and leaves the token usable. A user disabled, locked or deleted has the session
     *       ended. An email that now belongs to another id gets a mismatch from Redis (the session's
     *       owner is stored as an id): refused, and the session can't move to that account;
     *   <li>prepare the new access token, then rotate in one atomic Redis step. Only a successor Redis
     *       confirmed is returned.
     * </ol>
     * The database check and the Redis step are not one transaction: a user disabled between the two
     * still gets one renewal, and is refused at the next request (the filter reloads the user).
     *
     * @param clientAddress counted against the per-address request limit first (SEC-06)
     */
    public RefreshResult refresh(@Nullable String refreshToken, String clientAddress) {
        authThrottle.checkRequest(clientAddress);
        Optional<RefreshTokenClaims> verified = refreshTokenService.verify(refreshToken);
        if (verified.isEmpty()) {
            return new RefreshResult.Refused(false);
        }
        RefreshTokenClaims claims = verified.get();
        Optional<AuthenticatedUser> user = activeUser(claims);
        if (user.isEmpty()) {
            refreshTokenService.revoke(claims);
            return new RefreshResult.Refused(false);
        }
        String accessToken = jwtService.generateToken(user.get());
        return switch (refreshTokenService.rotate(
                claims, refreshToken, user.get().id())) {
            case Rotation.Renewed renewed ->
                new RefreshResult.Renewed(new IssuedTokens(accessToken, renewed.refreshToken()));
            case Rotation.Refused refused -> new RefreshResult.Refused(refused.concurrent());
        };
    }

    /**
     * Logout: ends the session of a genuine refresh token (any version of it). Clearing the cookies is
     * the controller's part, done before this call. Without a genuine token (none, forged, or expired,
     * which means the session is over anyway) there is nothing to revoke, and nothing from the token is
     * trusted. When the store can't confirm the revocation, this throws: logout must not report success
     * while a copied refresh token could still renew the session.
     *
     * @throws SessionRevocationUnavailableException when the session store can't be reached
     */
    public void logout(@Nullable String refreshToken) {
        Optional<RefreshTokenClaims> verified = refreshTokenService.verify(refreshToken);
        if (verified.isEmpty()) {
            return;
        }
        RefreshTokenClaims claims = verified.get();
        try {
            refreshTokenService.revoke(claims);
        } catch (SessionStoreUnavailableException e) {
            audit.failure(AuditEvent.LOGOUT)
                    .email(claims.email())
                    .target(claims.sessionId())
                    .reason("SESSION_STORE_UNAVAILABLE")
                    .warn();
            throw new SessionRevocationUnavailableException(e.getCause());
        }
        audit.success(AuditEvent.LOGOUT)
                .email(claims.email())
                .target(claims.sessionId())
                .info();
    }

    /**
     * The session's user, reloaded from the database, if it still exists and may still sign in. The id
     * is compared with the session's owner by the rotation script.
     */
    private Optional<AuthenticatedUser> activeUser(RefreshTokenClaims claims) {
        UserDetails user;
        try {
            user = userDetailsService.loadUserByUsername(claims.email());
        } catch (UsernameNotFoundException e) {
            log.debug("Refresh refused: the session's user no longer exists [session={}]", claims.sessionId());
            return Optional.empty();
        }
        if (!(user instanceof AuthenticatedUser principal) || !user.isEnabled() || !user.isAccountNonLocked()) {
            log.debug("Refresh refused: the user is disabled or locked [session={}]", claims.sessionId());
            return Optional.empty();
        }
        return Optional.of(principal);
    }
}
