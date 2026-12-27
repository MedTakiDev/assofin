package com.association.assofin.shared.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Writes a problem straight to the servlet response. For the security handlers (401, 403), which run
 * in the filter chain before Spring MVC, so their body matches {@link GlobalExceptionHandler}'s.
 */
@Component
@RequiredArgsConstructor
public class ProblemDetailWriter {

    private final ProblemDetails problemDetails;
    private final ObjectMapper objectMapper;

    public void write(HttpServletRequest request, HttpServletResponse response, BusinessErrorCodes code, String detail)
            throws IOException {
        ProblemDetail problem = problemDetails.create(code, detail, request.getRequestURI());
        response.setStatus(problem.getStatus());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ProblemDetails.toMap(problem)));
    }
}
