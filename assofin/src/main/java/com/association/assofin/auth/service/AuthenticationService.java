package com.association.assofin.auth.service;

import com.association.assofin.auth.dto.request.AuthenticationRequestDTO;
import com.association.assofin.shared.error.SessionStoreUnavailableException;
import com.association.assofin.shared.security.AuthenticatedUser;
import com.association.assofin.shared.security.jwt.JwtService;
import com.association.assofin.shared.security.refresh.RefreshTokenService;
import com.association.assofin.shared.security.refresh.RefreshTokenService.Rotation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Login, session renewal and logout (AUTH-01). The access token is a short JWT checked without any
 * store; the refresh token is opaque, rotated on every use and kept (hashed) in Redis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserDetailsService userDetailsService;

    public IssuedTokens authenticate(AuthenticationRequestDTO authenticationRequest) {
        var auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                authenticationRequest.email(), authenticationRequest.password()));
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
     * and the session ends when that token expires. Logged as an error, because it is one.
     */
    private @Nullable String issueRefreshToken(AuthenticatedUser user) {
        try {
            return refreshTokenService.issue(user.id(), user.email());
        } catch (SessionStoreUnavailableException e) {
            log.error("Login without a refresh token: the session store is unavailable", e.getCause());
            return null;
        }
    }

    /**
     * Rotates the refresh token and issues a fresh access token. The user is reloaded first, so a user
     * disabled, locked or deleted since the login can't renew a session: that session is revoked.
     */
    public RefreshResult refresh(@Nullable String refreshToken) {
        return switch (refreshTokenService.rotate(refreshToken)) {
            case Rotation.Refused refused -> new RefreshResult.Refused(refused.concurrent());
            case Rotation.Renewed renewed -> {
                Optional<UserDetails> user = activeUser(renewed);
                if (user.isEmpty()) {
                    refreshTokenService.revoke(renewed.refreshToken());
                    yield new RefreshResult.Refused(false);
                }
                yield new RefreshResult.Renewed(
                        new IssuedTokens(jwtService.generateToken(user.get()), renewed.refreshToken()));
            }
        };
    }

    /**
     * Logout: ends the session in the store. Clearing the cookies is the controller's part. When the
     * store is down, logout still succeeds for the user (the browser forgets both cookies); the session
     * then ends by itself after the idle lifetime, and the failure is logged as an error.
     */
    public void logout(@Nullable String refreshToken) {
        try {
            refreshTokenService.revoke(refreshToken);
        } catch (SessionStoreUnavailableException e) {
            log.error("Logout could not revoke the session: the session store is unavailable", e.getCause());
        }
    }

    /**
     * The session's user, reloaded from the database, if it still exists and may still sign in.
     */
    private Optional<UserDetails> activeUser(Rotation.Renewed renewed) {
        UserDetails user;
        try {
            user = userDetailsService.loadUserByUsername(renewed.email());
        } catch (UsernameNotFoundException e) {
            log.debug("Refresh refused: the session's user no longer exists [userId={}]", renewed.userId());
            return Optional.empty();
        }
        boolean sameUser = user instanceof AuthenticatedUser principal && principal.id() == renewed.userId();
        if (!sameUser || !user.isEnabled() || !user.isAccountNonLocked()) {
            log.debug("Refresh refused: the user is disabled, locked or changed [userId={}]", renewed.userId());
            return Optional.empty();
        }
        return Optional.of(user);
    }

    /**
     * What {@link #refresh} gives back.
     */
    public sealed interface RefreshResult {

        record Renewed(IssuedTokens tokens) implements RefreshResult {
        }

        /**
         * See {@link Rotation.Refused#concurrent()}.
         */
        record Refused(boolean concurrent) implements RefreshResult {
        }
    }
}
