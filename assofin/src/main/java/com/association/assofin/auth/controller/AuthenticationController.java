package com.association.assofin.auth.controller;

import com.association.assofin.auth.dto.request.AuthenticationRequestDTO;
import com.association.assofin.auth.dto.response.AuthenticationResponseDTO;
import com.association.assofin.auth.service.AuthenticationService;
import com.association.assofin.shared.security.cookie.AuthCookieService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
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

    /**
     * Authenticates with email and password. The JWT goes only into an HttpOnly cookie, never into
     * the body, so scripts in the page can't read it.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponseDTO> authenticate(
            @RequestBody @Valid AuthenticationRequestDTO authenticationRequest,
            HttpServletResponse httpServletResponse) {
        AuthenticationResponseDTO response = authService.authenticate(authenticationRequest);
        ResponseCookie cookie = authCookieService.createAccessTokenCookie(response.token());
        httpServletResponse.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        AuthenticationResponseDTO safeResponse = AuthenticationResponseDTO.builder()
                .message("Login successful")
                .build();
        return ResponseEntity.ok(safeResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, authCookieService.createClearingCookie().toString());
        return ResponseEntity.ok().build();
    }
}
