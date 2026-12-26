package com.association.assofin.shared.security;

import com.association.assofin.shared.security.cookie.AuthCookieProperties;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The OpenAPI document's description and security (OPS-01). Only served where the API docs are on
 * ({@link ApiDocsProperties}, the dev profile).
 *
 * <ul>
 *   <li>Title, and the version from the build ({@code build-info}), so the document says which
 *       build it describes.
 *   <li>One security scheme, the access-token cookie, under the name the running profile uses
 *       ({@code access_token} locally, {@code __Host-access_token} in production). It applies to every
 *       operation except {@link PublicEndpoints}, which are marked as needing nothing.
 * </ul>
 * In Swagger UI the cookie comes from logging in through {@code POST /auth/login}: the browser stores
 * it and sends it with the next requests. The scheme only documents it; nobody pastes a token.
 */
@Configuration
class OpenApiDocumentation {

    static final String COOKIE_SCHEME = "accessTokenCookie";

    @Bean
    OpenApiCustomizer apiInfoAndSecurityCustomizer(AuthCookieProperties cookie, ObjectProvider<BuildProperties> build) {
        BuildProperties buildProperties = build.getIfAvailable();
        String version = buildProperties != null ? buildProperties.getVersion() : "unknown";
        return openApi -> {
            openApi.info(new Info()
                    .title("Assofin API")
                    .version(version)
                    .description("Association management API. Errors use RFC 9457 Problem Details; "
                            + "every response carries an X-Request-Id to quote to support."));
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            openApi.getComponents()
                    .addSecuritySchemes(
                            COOKIE_SCHEME,
                            new SecurityScheme()
                                    .type(SecurityScheme.Type.APIKEY)
                                    .in(SecurityScheme.In.COOKIE)
                                    .name(cookie.name())
                                    .description("HttpOnly cookie set by POST /auth/login"));
            openApi.setSecurity(List.of(new SecurityRequirement().addList(COOKIE_SCHEME)));
            if (openApi.getPaths() == null) {
                return;
            }
            for (String publicPath : PublicEndpoints.PATHS) {
                PathItem item = openApi.getPaths().get(publicPath);
                if (item != null) {
                    // An empty list overrides the document-wide requirement: no credential needed.
                    item.readOperations().forEach(operation -> operation.setSecurity(List.of()));
                }
            }
        };
    }
}
