package com.association.assofin.shared.logging.audit;

import com.association.assofin.shared.security.AuthenticatedUser;
import com.association.assofin.shared.security.refresh.RefreshTokenReuseDetectedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

/**
 * Audits logins from Spring Security's own events (LOG-01), so no controller or service has to
 * remember to. They fire because {@code SecurityBeansConfig} gives the {@code ProviderManager} an
 * event publisher; a hand-built one has none. Only the login uses that manager: the JWT filter
 * authenticates each request without it, so these are logins, never ordinary requests.
 *
 * <p>The failure reason is a category for investigators. The HTTP answer stays the same for all of
 * them (BAD_CREDENTIALS), so this distinction never reaches the client.
 */
@Component
@RequiredArgsConstructor
class AuthenticationAuditListener {

    private final AuditLogger audit;

    @EventListener
    void onSuccess(AuthenticationSuccessEvent event) {
        if (event.getAuthentication().getPrincipal() instanceof AuthenticatedUser user) {
            audit.success(AuditEvent.LOGIN_SUCCESS)
                    .actor(user.id())
                    .email(user.email())
                    .info();
        }
    }

    @EventListener
    void onFailure(AbstractAuthenticationFailureEvent event) {
        audit.failure(AuditEvent.LOGIN_FAILURE)
                .email(event.getAuthentication().getName())
                .reason(reason(event.getException()))
                .warn();
    }

    @EventListener
    void onRefreshTokenReuse(RefreshTokenReuseDetectedEvent event) {
        audit.failure(AuditEvent.REFRESH_TOKEN_REUSE_DETECTED)
                .actor(event.userId())
                .target(event.sessionId())
                .reason("SESSION_ENDED")
                .warn();
    }

    /** An unknown email is a BadCredentialsException too ({@code hideUserNotFoundExceptions}). */
    private static String reason(AuthenticationException exception) {
        return switch (exception) {
            case BadCredentialsException ignored -> "BAD_CREDENTIALS";
            case LockedException ignored -> "LOCKED";
            case DisabledException ignored -> "DISABLED";
            case AccountExpiredException ignored -> "ACCOUNT_EXPIRED";
            case CredentialsExpiredException ignored -> "CREDENTIALS_EXPIRED";
            // The server failed (e.g. the database), not the user.
            case InternalAuthenticationServiceException ignored -> "SERVICE_ERROR";
            case AuthenticationServiceException ignored -> "SERVICE_ERROR";
            default -> "OTHER";
        };
    }
}
