package com.association.assofin.auth.service;

import com.association.assofin.auth.dto.request.AuthenticationRequestDTO;
import com.association.assofin.auth.dto.response.AuthenticationResponseDTO;
import com.association.assofin.shared.security.AuthenticatedUser;
import com.association.assofin.shared.security.jwt.JwtService;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthenticationResponseDTO authenticate(AuthenticationRequestDTO authenticationRequest) {
        var auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                authenticationRequest.email(), authenticationRequest.password()));
        // Explicit check instead of `assert`, which the JVM skips unless started with -ea.
        if (!(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new IllegalStateException("Authentication returned an unexpected principal type");
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("fullname", user.displayName());
        var jwtToken = jwtService.generateToken(claims, user);
        return AuthenticationResponseDTO.builder().token(jwtToken).build();
    }
}
