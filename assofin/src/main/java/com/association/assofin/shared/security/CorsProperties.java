package com.association.assofin.shared.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * CORS settings. The origins have no default: every environment must name the front end it trusts
 * (env {@code CORS_ALLOWED_ORIGINS}, comma-separated).
 *
 * <p>Least privilege: only the headers the API really uses. The JWT travels in an HttpOnly cookie,
 * so no {@code Authorization} header is allowed or exposed. {@code X-Request-Id} (LOG-01) goes both
 * ways: the front end sends one with every call, and reads it back to quote it.
 */
@Validated
@ConfigurationProperties(prefix = "application.cors")
public record CorsProperties(
        @NotEmpty(message = "is required (env CORS_ALLOWED_ORIGINS)")
        List<@NotBlank String> allowedOrigins,

        @DefaultValue({"GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"})
        List<String> allowedMethods,

        // X-XSRF-TOKEN: the CSRF header (SEC-07), sent with every state-changing request.
        // X-Request-Id: the front end's correlation id, on every call (LOG-01).
        @DefaultValue({"Content-Type", "Accept", "X-Requested-With", "X-XSRF-TOKEN", "X-Request-Id"})
        List<String> allowedHeaders,

        @DefaultValue("X-Request-Id") List<String> exposedHeaders,
        @DefaultValue("3600") long maxAge) {

    public CorsProperties {
        // Cookies are sent cross-origin (allowCredentials), so a wildcard would trust every website.
        if (allowedOrigins != null && allowedOrigins.stream().anyMatch(origin -> origin.contains("*"))) {
            throw new IllegalArgumentException(
                    "application.cors.allowed-origins must list exact origins, not wildcards");
        }
    }
}
