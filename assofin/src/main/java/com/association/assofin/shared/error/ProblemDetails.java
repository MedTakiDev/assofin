package com.association.assofin.shared.error;

import com.association.assofin.shared.logging.RequestCorrelationFilter;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.slf4j.MDC;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

/**
 * Builds the API's single error format: an RFC 9457 Problem Details object ({@code
 * application/problem+json}). Used by {@link GlobalExceptionHandler} and by the security handlers,
 * so every error looks the same:
 *
 * <pre>
 * {
 *   "type": "about:blank",
 *   "title": "Entity does not exist",           // the catalog title, fixed per code
 *   "status": 404,
 *   "detail": "Role with id 5 not found",       // client-safe explanation of this occurrence
 *   "instance": "/api/v1/roles/5",              // the request path
 *   "code": "ENTITY_NOT_FOUND",                 // stable: clients branch and translate on it
 *   "timestamp": "2026-12-23T21:00:00.123456Z",
 *   "requestId": "...",                         // LOG-01: the X-Request-Id of this request, in every error
 *   "errorId": "...",                           // 5xx only, the same value as requestId (kept for clients)
 *   "errors": [{"field": "email", "message": "must be a well-formed email address"}]  // validation only
 * }
 * </pre>
 */
@Component
@RequiredArgsConstructor
public class ProblemDetails {

    public static final String CODE = "code";
    public static final String TIMESTAMP = "timestamp";
    public static final String ERROR_ID = "errorId";
    public static final String REQUEST_ID = "requestId";
    public static final String ERRORS = "errors";

    /** RFC 9457's default: the problem has no extra semantics beyond its status (we use {@code code}). */
    private static final URI ABOUT_BLANK = URI.create("about:blank");

    private final Clock clock;

    /** A problem for a catalog entry. {@code detail} defaults to the title. */
    public ProblemDetail create(BusinessErrorCodes code, @Nullable String detail, @Nullable String path) {
        return create(code.getHttpStatus().value(), code, detail, path);
    }

    /** Same, with an explicit status: a framework 4xx keeps its own status (e.g. 413). */
    public ProblemDetail create(int status, BusinessErrorCodes code, @Nullable String detail, @Nullable String path) {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setType(ABOUT_BLANK);
        problem.setTitle(code.getDescription());
        problem.setDetail(Objects.requireNonNullElse(detail, code.getDescription()));
        if (path != null) {
            problem.setInstance(URI.create(path));
        }
        problem.setProperty(CODE, code.name());
        problem.setProperty(TIMESTAMP, Instant.now(clock).toString());
        String requestId = MDC.get(RequestCorrelationFilter.REQUEST_ID);
        if (requestId != null) {
            problem.setProperty(REQUEST_ID, requestId);
        }
        return problem;
    }

    /** A 5xx: a generic detail and the errorId that is also written to the log. */
    public ProblemDetail serverError(BusinessErrorCodes code, String errorId, String detail, @Nullable String path) {
        ProblemDetail problem = create(code, detail, path);
        problem.setProperty(ERROR_ID, errorId);
        return problem;
    }

    public ProblemDetail validation(List<FieldViolation> errors, @Nullable String path) {
        ProblemDetail problem =
                create(BusinessErrorCodes.VALIDATION_FAILED, "The request contains invalid values. See errors.", path);
        problem.setProperty(ERRORS, errors);
        return problem;
    }

    /**
     * The problem as a flat map, for code that writes JSON itself (the security handlers run before
     * Spring MVC, so its ProblemDetail converter isn't involved).
     */
    public static Map<String, Object> toMap(ProblemDetail problem) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put(
                "type",
                Objects.requireNonNullElse(problem.getType(), ABOUT_BLANK).toString());
        map.put("title", problem.getTitle());
        map.put("status", problem.getStatus());
        map.put("detail", problem.getDetail());
        if (problem.getInstance() != null) {
            map.put("instance", problem.getInstance().toString());
        }
        if (problem.getProperties() != null) {
            map.putAll(problem.getProperties());
        }
        return map;
    }
}
