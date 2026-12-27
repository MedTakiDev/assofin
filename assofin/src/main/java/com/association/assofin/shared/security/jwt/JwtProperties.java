package com.association.assofin.shared.security.jwt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * JWT settings. Validated at startup, so a missing secret stops the application immediately
 * instead of failing at the first login. The key's length is checked by {@link JwtService}.
 *
 * @param secretKey  Base64 HMAC key of at least 256 bits (env {@code JWT_SECRET_KEY})
 * @param expiration token lifetime, e.g. {@code 24h} or {@code 15m} (env {@code JWT_EXPIRATION});
 *                   a plain number is read as milliseconds
 * @param issuer     {@code iss} written and required: who made the token (env {@code JWT_ISSUER})
 * @param audience   {@code aud} written and required: who may accept it (env {@code JWT_AUDIENCE})
 * @param clockSkew  tolerance for clocks that differ slightly between servers; default 30s. Access
 *                   tokens only: a refresh token's {@code exp} is the session's hard end (AUTH-02)
 * @param refreshSecretKey Base64 HMAC key of the refresh token, at least 256 bits and different from
 *                   {@code secretKey} (env {@code JWT_REFRESH_SECRET}, AUTH-02)
 * @param refreshAudience  {@code aud} of the refresh token, default {@code assofin-refresh}; must
 *                   differ from {@code audience}, so neither token is ever accepted as the other
 */
@Validated
@ConfigurationProperties(prefix = "application.security.jwt")
public record JwtProperties(
        @NotBlank(message = "is required (env JWT_SECRET_KEY)")
        String secretKey,

        @NotNull(message = "is required (env JWT_EXPIRATION)")
        Duration expiration,

        @NotBlank(message = "is required (env JWT_ISSUER)") String issuer,

        @NotBlank(message = "is required (env JWT_AUDIENCE)")
        String audience,

        @Nullable Duration clockSkew,

        @NotBlank(message = "is required (env JWT_REFRESH_SECRET)")
        String refreshSecretKey,

        @Nullable String refreshAudience) {

    public static final Duration DEFAULT_CLOCK_SKEW = Duration.ofSeconds(30);
    public static final String DEFAULT_REFRESH_AUDIENCE = "assofin-refresh";

    public JwtProperties {
        if (expiration != null && (expiration.isZero() || expiration.isNegative())) {
            throw new IllegalArgumentException(
                    "application.security.jwt.expiration must be positive, was " + expiration);
        }
        if (clockSkew == null) {
            clockSkew = DEFAULT_CLOCK_SKEW;
        } else if (clockSkew.isNegative()) {
            throw new IllegalArgumentException(
                    "application.security.jwt.clock-skew must not be negative, was " + clockSkew);
        }
        if (refreshAudience == null || refreshAudience.isBlank()) {
            refreshAudience = DEFAULT_REFRESH_AUDIENCE;
        }
        if (refreshAudience.equals(audience)) {
            throw new IllegalArgumentException(
                    "application.security.jwt.refresh-audience must differ from audience, both are: " + audience);
        }
    }

    /** Never print the key, e.g. in a startup log or an error report. */
    @Override
    public String toString() {
        return "JwtProperties[secretKey=***, expiration=" + expiration + ", issuer=" + issuer + ", audience=" + audience
                + ", clockSkew=" + clockSkew + ", refreshSecretKey=***, refreshAudience=" + refreshAudience + "]";
    }
}
