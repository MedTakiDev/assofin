package com.association.assofin.shared.security.refresh;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.StringUtils;

/**
 * Refresh-token settings (AUTH-01). The access token's lifetime stays in {@code JwtProperties}. The
 * cookie's {@code Secure}, {@code SameSite} and {@code Domain} come from {@code AuthCookieProperties},
 * so both cookies always agree; only its name and path are set here.
 *
 * @param cookieName  {@code __Secure-refresh_token} in production, {@code refresh_token} on local HTTP
 * @param cookiePath  {@code /api/v1/auth}: sent to refresh and logout only, never to other endpoints
 * @param idleTtl     a session unused for this long ends
 * @param absoluteTtl a session ends this long after the login, however active it is
 * @param reuseGrace  a rotated token sent again within this window is refused without revoking the
 *                    session (two tabs refreshing at once); after it, the reuse means theft
 */
@ConfigurationProperties(prefix = "application.security.refresh-token")
public record RefreshTokenProperties(
        @DefaultValue("__Secure-refresh_token") String cookieName,
        @DefaultValue("/api/v1/auth") String cookiePath,
        @DefaultValue("8h") Duration idleTtl,
        @DefaultValue("7d") Duration absoluteTtl,
        @DefaultValue("10s") Duration reuseGrace) {

    public RefreshTokenProperties {
        String prefix = "application.security.refresh-token.";
        if (!StringUtils.hasText(cookieName)) {
            throw new IllegalArgumentException(prefix + "cookie-name must not be blank");
        }
        if (cookieName.startsWith("__Host-")) {
            // __Host- requires Path=/, and this cookie must not be sent to every endpoint.
            throw new IllegalArgumentException(prefix + "cookie-name can't use the __Host- prefix; use __Secure-");
        }
        if (!StringUtils.hasText(cookiePath) || !cookiePath.startsWith("/")) {
            throw new IllegalArgumentException(prefix + "cookie-path must start with /, was: " + cookiePath);
        }
        requirePositive(prefix + "idle-ttl", idleTtl);
        requirePositive(prefix + "absolute-ttl", absoluteTtl);
        if (reuseGrace.isNegative()) {
            throw new IllegalArgumentException(prefix + "reuse-grace must not be negative, was " + reuseGrace);
        }
        if (idleTtl.compareTo(absoluteTtl) > 0) {
            throw new IllegalArgumentException(
                    prefix + "idle-ttl (" + idleTtl + ") must not exceed absolute-ttl (" + absoluteTtl + ")");
        }
    }

    private static void requirePositive(String name, Duration value) {
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive, was " + value);
        }
    }
}
