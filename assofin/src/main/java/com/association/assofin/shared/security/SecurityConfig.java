package com.association.assofin.shared.security;

import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

import com.association.assofin.shared.security.cookie.AuthCookieProperties;
import com.association.assofin.shared.security.csrf.CsrfCookieRepositoryFactory;
import com.association.assofin.shared.security.handlers.RestAccessDeniedHandler;
import com.association.assofin.shared.security.handlers.RestAuthenticationEntryPoint;
import com.association.assofin.shared.security.jwt.JwtAuthenticationFilter;
import com.association.assofin.shared.security.permission.RequiresPermission;
import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.annotation.AnnotationTemplateExpressionDefaults;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfig {

    /** Exact paths, never wildcards, so a future endpoint cannot become public by accident. */
    private static final String[] PUBLIC_ENDPOINTS = PublicEndpoints.PATHS;

    /** Public only when {@link ApiDocsProperties#exposeApiDocs()} is true. */
    private static final String[] API_DOCS_ENDPOINTS = {
        "/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**"
    };

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationManager authenticationManager;

    private final CorsProperties corsProperties;
    private final ApiDocsProperties apiDocsProperties;
    private final AuthCookieProperties authCookieProperties;

    private final RestAuthenticationEntryPoint authenticationEntryPoint;

    private final RestAccessDeniedHandler accessDeniedHandler;

    /**
     * Lets meta-annotations fill in {@code {value}} placeholders of their {@code @PreAuthorize},
     * which is what makes {@link RequiresPermission} work. Static, as Spring Security asks, so it
     * exists before the method-security infrastructure is built.
     */
    @Bean
    static AnnotationTemplateExpressionDefaults annotationTemplateExpressionDefaults() {
        return new AnnotationTemplateExpressionDefaults();
    }

    /**
     * Actuator (OPS-01), which runs only on the management port (application.yml). Checked first, and
     * only for Actuator requests; everything else goes to {@link #securityFilterChain}. The endpoints
     * Prometheus and the orchestrator need are open, because the port belongs to the internal
     * network; any other endpoint is refused even if someone exposes more of them later.
     */
    @Bean
    @Order(1)
    public SecurityFilterChain managementSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher(EndpointRequest.toAnyEndpoint())
                .authorizeHttpRequests(
                        req -> req.requestMatchers(EndpointRequest.to("health", "info", "metrics", "prometheus"))
                                .permitAll()
                                .anyRequest()
                                .denyAll())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(STATELESS));
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // ---------------------------------------------------------
                // CSRF (SEC-07): double-submit cookie for the single-page app. Every POST, PUT,
                // PATCH and DELETE needs an X-XSRF-TOKEN header equal to the XSRF-TOKEN cookie,
                // which another site can make the browser send but can't read. spa() also writes the
                // cookie on every response (Spring Security 7.1), so the app has a token before its
                // first POST; CsrfProtectionTest checks it. Only login is exempt: there is no session
                // yet. Refresh and logout need the token like any other call.
                // See docs/adr/0001-csrf-with-cookie-jwt.md.
                // ---------------------------------------------------------
                .csrf(csrf -> csrf.spa()
                        .csrfTokenRepository(CsrfCookieRepositoryFactory.create(authCookieProperties))
                        .ignoringRequestMatchers(PublicEndpoints.LOGIN))
                .authorizeHttpRequests(req -> {
                    // Servlet error dispatch: without this, an error raised outside MVC (e.g. in a
                    // filter) is re-authorized and hidden behind a 401. This permits only the
                    // container's internal forward: a direct request to /error stays authenticated.
                    req.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
                    req.requestMatchers(PUBLIC_ENDPOINTS).permitAll();
                    if (apiDocsProperties.exposeApiDocs()) {
                        req.requestMatchers(API_DOCS_ENDPOINTS).permitAll();
                    }
                    // Deny by default: a new endpoint is protected until it is listed above.
                    req.anyRequest().authenticated();
                })
                // ---------------------------------------------------------
                // EXCEPTION HANDLING
                // ---------------------------------------------------------
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))

                // ---------------------------------------------------------
                // SESSION
                // ---------------------------------------------------------
                .sessionManagement((session) -> session.sessionCreationPolicy(STATELESS))
                // ---------------------------------------------------------
                // AUTHENTICATION MANAGER (built in SecurityBeansConfig)
                // ---------------------------------------------------------
                .authenticationManager(authenticationManager)
                // ---------------------------------------------------------
                // APPEND JWT FILTER
                // ---------------------------------------------------------
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Allow Angular origin
        configuration.setAllowedOrigins(corsProperties.allowedOrigins());
        // Allow HTTP Methods
        configuration.setAllowedMethods(corsProperties.allowedMethods());

        // Allowed request headers. No Authorization: the JWT travels only in the HttpOnly cookie
        configuration.setAllowedHeaders(corsProperties.allowedHeaders());

        // Response headers the front end may read: X-Request-Id (LOG-01)
        configuration.setExposedHeaders(corsProperties.exposedHeaders());

        // How long the browser may cache a preflight response (was configured but never applied)
        configuration.setMaxAge(corsProperties.maxAge());

        // Allow credentials (cookies / auth headers)
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
