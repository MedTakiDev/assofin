package com.association.assofin.shared.security.handlers;

import com.association.assofin.shared.error.BusinessErrorCodes;
import com.association.assofin.shared.error.ProblemDetailWriter;
import com.association.assofin.shared.logging.audit.AuditEvent;
import com.association.assofin.shared.logging.audit.AuditLogger;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

/** 403 for an authenticated user without the required permission, in the API's Problem Details format. */
@Component
@RequiredArgsConstructor
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ProblemDetailWriter problemDetailWriter;
    private final AuditLogger audit;

    @Override
    public void handle(
            HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException)
            throws IOException {
        audit.failure(AuditEvent.ACCESS_DENIED)
                .with("method", request.getMethod())
                .with("path", request.getRequestURI())
                .warn();
        problemDetailWriter.write(
                request,
                response,
                BusinessErrorCodes.ACCESS_DENIED,
                "You do not have permission to access this resource.");
    }
}
