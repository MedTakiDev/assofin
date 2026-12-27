package com.association.assofin.shared.security.handlers;

import com.association.assofin.shared.error.BusinessErrorCodes;
import com.association.assofin.shared.error.ProblemDetailWriter;
import com.association.assofin.shared.security.cookie.AuthCookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

/** 401 for a request without a valid session, in the API's Problem Details format. */
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ProblemDetailWriter problemDetailWriter;
    private final AuthCookieService authCookieService;

    @Override
    public void commence(
            HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException {
        // Clear the JWT cookie: it is missing, expired or invalid, so the browser should stop sending it.
        response.addHeader(
                HttpHeaders.SET_COOKIE, authCookieService.createClearingCookie().toString());

        problemDetailWriter.write(
                request,
                response,
                BusinessErrorCodes.AUTHENTICATION_REQUIRED,
                "Authentication is required to access this resource.");
    }
}
