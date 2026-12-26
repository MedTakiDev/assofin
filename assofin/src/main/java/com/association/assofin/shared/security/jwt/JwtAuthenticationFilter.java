package com.association.assofin.shared.security.jwt;

import com.association.assofin.shared.logging.RequestCorrelationFilter;
import com.association.assofin.shared.security.AuthenticatedUser;
import com.association.assofin.shared.security.PublicEndpoints;
import com.association.assofin.shared.security.cookie.AuthCookieService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Authenticates a request from the JWT in the HttpOnly cookie.
 *
 * <p>The user is loaded on every request (one query, PER-03), so a user who is disabled, locked or
 * deleted loses access at the next request even with a token that hasn't expired.
 *
 * <p>Only a <b>bad token</b> or an <b>unknown user</b> leaves the request anonymous (then 401 from
 * RestAuthenticationEntryPoint if the endpoint needs a login). Anything else, a database outage for
 * instance, is not caught: it must surface as a 5xx and be logged, not look like "please log in
 * again" (BUG-04).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final AuthCookieService authCookieService;

    /** Login and logout never need the caller's identity. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return PublicEndpoints.matches(request);
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String jwt = authCookieService.extractAccessToken(request);
        if (jwt != null && !jwt.isBlank() && SecurityContextHolder.getContext().getAuthentication() == null) {
            authenticate(jwt, request);
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(String jwt, HttpServletRequest request) {
        try {
            String email = jwtService.extractUsername(jwt); // verifies the signature and the expiry
            if (email == null) {
                return;
            }
            UserDetails user = userDetailsService.loadUserByUsername(email);
            if (!user.isEnabled() || !user.isAccountNonLocked()) {
                log.debug("JWT refused: account disabled or locked");
                return;
            }
            if (!jwtService.isTokenValid(jwt, user)) {
                return;
            }
            var authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            if (user instanceof AuthenticatedUser principal) {
                // LOG-01: the rest of the request's log lines carry the id (never the email). Removed by
                // RequestCorrelationFilter when the request ends.
                MDC.put(RequestCorrelationFilter.USER_ID, Long.toString(principal.id()));
            }
        } catch (JwtException | IllegalArgumentException ex) {
            // Expired, tampered with, malformed, or signed with another key: an ordinary anonymous request.
            log.debug("JWT refused: {}", ex.getClass().getSimpleName());
            SecurityContextHolder.clearContext();
        } catch (UsernameNotFoundException ex) {
            // A valid token for a user who no longer exists.
            log.debug("JWT refused: user no longer exists");
            SecurityContextHolder.clearContext();
        }
    }
}
