package com.association.assofin.auth.controller;

import com.association.assofin.auth.dto.request.AuthenticationRequestDTO;
import com.association.assofin.auth.dto.response.AuthenticationResponseDTO;
import com.association.assofin.auth.service.AuthenticationService;
import com.association.assofin.auth.service.AuthenticationService.RefreshResult;
import com.association.assofin.auth.service.IssuedTokens;
import com.association.assofin.shared.error.BusinessErrorCodes;
import com.association.assofin.shared.error.ProblemDetails;
import com.association.assofin.shared.security.cookie.AuthCookieService;
import io.swagger.v3.oas.annotations.Operation;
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
     * body, so scripts in the page can't read them.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponseDTO> authenticate(
            @RequestBody @Valid AuthenticationRequestDTO authenticationRequest,
            HttpServletResponse httpServletResponse) {
        setSessionCookies(httpServletResponse, authService.authenticate(authenticationRequest));

        AuthenticationResponseDTO safeResponse =
                AuthenticationResponseDTO.builder().message("Login successful").build();
        return ResponseEntity.ok(safeResponse);
    }

    /**
     * Renews the session: the refresh cookie is rotated and a new access token issued (AUTH-01). The
     * client calls it once when a request answers 401, then retries that request.
     */
    @Operation(summary = "Renew the session with the refresh cookie")
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
        RefreshResult result = authService.refresh(authCookieService.extractRefreshToken(request));
        if (result instanceof RefreshResult.Renewed renewed) {
            setSessionCookies(response, renewed.tokens());
            return ResponseEntity.noContent().build();
        }
        // A concurrent refresh (another tab) won a moment ago and is setting the new cookies: clearing
        // them here could delete the winner's. In every other case the session is over.
        if (!((RefreshResult.Refused) result).concurrent()) {
            clearSessionCookies(response);
        }
        ProblemDetail problem = problemDetails.create(
                BusinessErrorCodes.SESSION_EXPIRED,
                "Your session has ended. Please sign in again.",
                request.getRequestURI());
        return ResponseEntity.status(problem.getStatus()).body(problem);
    }

    /** Ends the session on the server (the refresh token's whole family) and clears both cookies. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        clearSessionCookies(response);
        authService.logout(authCookieService.extractRefreshToken(request));
        return ResponseEntity.ok().build();
    }

    /** Access cookie first: tests and clients reading a single Set-Cookie header get the JWT one. */
    private void setSessionCookies(HttpServletResponse response, IssuedTokens tokens) {
        addCookie(response, authCookieService.createAccessTokenCookie(tokens.accessToken()));
        String refreshToken = tokens.refreshToken();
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
