package com.association.assofin.shared.security;

import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

import com.association.assofin.shared.security.handlers.RestAccessDeniedHandler;
import com.association.assofin.shared.security.handlers.RestAuthenticationEntryPoint;
import com.association.assofin.shared.security.jwt.JwtAuthenticationFilter;
import com.association.assofin.shared.security.permission.RequiresPermission;
import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
    private static final String[] PUBLIC_ENDPOINTS = {"/auth/login", "/auth/logout"};

    /** Public only when {@link ApiDocsProperties#exposeApiDocs()} is true. */
    private static final String[] API_DOCS_ENDPOINTS = {
        "/v3/api-docs", "/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**"
    };

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationManager authenticationManager;

    private final CorsProperties corsProperties;
    private final ApiDocsProperties apiDocsProperties;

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

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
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

        // Response headers the front end may read (empty until LOG-01 adds X-Request-Id)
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
