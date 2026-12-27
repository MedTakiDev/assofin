package com.association.assofin.shared.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Gives every request an id (LOG-01), before anything else runs (Spring Security included):
 * <ul>
 *   <li>a valid incoming {@value #HEADER} is kept, so the front end or a proxy can follow its own id
 *       through the logs; anything else (missing, too long, unusual characters) is replaced by a UUID;
 *   <li>the id goes into the logging context as {@value #REQUEST_ID}, so every log line of the request
 *       carries it, into the {@value #HEADER} response header, and into every error body;
 *   <li>the JWT filter adds {@value #USER_ID} once the caller is known: the id, never the email.
 * </ul>
 * Both entries are removed when the request ends: threads are reused, and a stale id would end up in
 * another request's lines. An error dispatch (Spring Boot's {@code /error}) keeps the request's id.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestCorrelationFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Request-Id";
    public static final String REQUEST_ID = "requestId";
    public static final String USER_ID = "userId";

    /** Letters, digits and dashes only: the value is copied into logs and headers (no injection). */
    private static final Pattern VALID_ID = Pattern.compile("[A-Za-z0-9-]{8,64}");

    private static final String ATTRIBUTE = RequestCorrelationFilter.class.getName() + ".id";

    @Override
    protected boolean shouldNotFilterErrorDispatch() {
        return false;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain chain)
            throws ServletException, IOException {
        String requestId = requestId(request);
        request.setAttribute(ATTRIBUTE, requestId);
        response.setHeader(HEADER, requestId);
        MDC.put(REQUEST_ID, requestId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(REQUEST_ID);
            MDC.remove(USER_ID);
        }
    }

    /** The current request's id, or a new one outside a request (a startup task, for instance). */
    public static String currentRequestId() {
        String requestId = MDC.get(REQUEST_ID);
        return requestId != null ? requestId : UUID.randomUUID().toString();
    }

    private static String requestId(HttpServletRequest request) {
        if (request.getAttribute(ATTRIBUTE) instanceof String existing) {
            return existing; // the error dispatch of a request that already has one
        }
        @Nullable String incoming = request.getHeader(HEADER);
        return incoming != null && VALID_ID.matcher(incoming).matches()
                ? incoming
                : UUID.randomUUID().toString();
    }
}
