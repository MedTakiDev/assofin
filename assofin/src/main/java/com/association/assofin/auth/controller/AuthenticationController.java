package com.association.assofin.auth.controller;

import com.association.assofin.auth.dto.request.AuthenticationRequestDTO;
import com.association.assofin.auth.dto.response.AuthenticationResponseDTO;
import com.association.assofin.auth.service.AuthenticationService;
import com.association.assofin.auth.service.AuthenticationService.RefreshResult;
import com.association.assofin.auth.service.IssuedTokens;
import com.association.assofin.shared.error.BusinessErrorCodes;
import com.association.assofin.shared.error.ProblemDetails;
import com.association.assofin.shared.security.cookie.AuthCookieService;
import com.association.assofin.shared.security.refresh.IssuedRefreshToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("auth")
@RequiredArgsConstructor
@Tag(name = "authentication")
public class AuthenticationController {

    private final AuthenticationService authService;
    private final AuthCookieService authCookieService;
    private final ProblemDetails problemDetails;

    /**
     * Authenticates with email and password. Both tokens go only into HttpOnly cookies, never into the
     * body, so scripts in the page can't read them. 429 with {@code Retry-After} when too many attempts
     * failed for the email or from the address (SEC-06), before the password is checked.
     */
    @PostMapping("/login")
    public AuthenticationResponseDTO authenticate(
            @RequestBody @Valid AuthenticationRequestDTO authenticationRequest,
            HttpServletRequest httpServletRequest,
            HttpServletResponse httpServletResponse) {
        setSessionCookies(
                httpServletResponse,
                authService.authenticate(authenticationRequest, httpServletRequest.getRemoteAddr()));

        return AuthenticationResponseDTO.builder().message("Login successful").build();
    }

    /**
     * Renews the session: the refresh cookie is rotated and a new access token issued (AUTH-01). The
     * client calls it once when a request answers 401, then retries that request.
     *
     * <p>204 with two new cookies, or 204 <b>without</b> cookies when another request (a second tab)
     * rotated the same token a moment ago: that request is setting the new cookies, so this one must
     * neither replace nor clear them, and the client simply retries. 401 when the session is over. 429
     * with {@code Retry-After} when the address sent too many requests (SEC-06); the cookies are kept.
     */
    @Operation(summary = "Renew the session with the refresh cookie")
    // Built by hand below (204, or a 401 problem), so springdoc can't see it: documented here.
    @ApiResponse(
            responseCode = "204",
            description = "Session renewed, or renewed by a concurrent request",
            content = @Content)
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
        RefreshResult result =
                authService.refresh(authCookieService.extractRefreshToken(request), request.getRemoteAddr());
        if (result instanceof RefreshResult.Renewed renewed) {
            setSessionCookies(response, renewed.tokens());
            return ResponseEntity.noContent().build();
        }
        if (((RefreshResult.Refused) result).concurrent()) {
            // Lost a race with a concurrent refresh: the session is fine, the winner sets the cookies.
            return ResponseEntity.noContent().build();
        }
        clearSessionCookies(response);
        ProblemDetail problem = problemDetails.create(
                BusinessErrorCodes.SESSION_EXPIRED,
                "Your session has ended. Please sign in again.",
                request.getRequestURI());
        return ResponseEntity.status(problem.getStatus()).body(problem);
    }

    /**
     * Ends the session of the refresh token on the server (any version of it) and clears both cookies. The
     * cookies are cleared first, so they go even when the server can't confirm the revocation (503
     * {@code SESSION_REVOCATION_UNAVAILABLE}: the error response keeps the headers already set).
     */
    @PostMapping("/logout")
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        clearSessionCookies(response);
        authService.logout(authCookieService.extractRefreshToken(request));
    }

    /** Access cookie first: tests and clients reading a single Set-Cookie header get the JWT one. */
    private void setSessionCookies(HttpServletResponse response, IssuedTokens tokens) {
        addCookie(response, authCookieService.createAccessTokenCookie(tokens.accessToken()));
        IssuedRefreshToken refreshToken = tokens.refreshToken();
        addCookie(
                response,
                refreshToken != null
                        ? authCookieService.createRefreshTokenCookie(refreshToken)
                        // Login during a Redis outage: drop any refresh cookie of an earlier session.
                        : authCookieService.createClearingRefreshCookie());
    }

    private void clearSessionCookies(HttpServletResponse response) {
        addCookie(response, authCookieService.createClearingCookie());
        addCookie(response, authCookieService.createClearingRefreshCookie());
    }

    private static void addCookie(HttpServletResponse response, ResponseCookie cookie) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
