package com.association.assofin.shared.error;

import static com.association.assofin.shared.error.BusinessErrorCodes.*;

import com.association.assofin.shared.logging.RequestCorrelationFilter;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * The central exception handler for every controller. Every response it produces is an RFC 9457
 * Problem Details body built by {@link ProblemDetails} (see there for the format).
 *
 * <p>How a handler is chosen: Spring picks the {@code @ExceptionHandler} whose declared type is the
 * <b>closest</b> to the thrown exception (subclass before superclass). The order of the methods in
 * this file does not matter.
 *
 * <p>The class has four kinds of handlers:
 * <ol>
 *   <li><b>Application exceptions</b>: {@link BusinessException} (one handler for every subclass),
 *       login, data conflicts, mail, bean validation. For a new business failure, add a
 *       {@link BusinessException} subclass with a code from {@link BusinessErrorCodes}: nothing to add
 *       here.</li>
 *   <li><b>Spring MVC framework exceptions</b> (unknown URL, wrong HTTP method, malformed JSON,
 *       request validation, ...): inherited from {@link ResponseEntityExceptionHandler}, which already
 *       builds a ProblemDetail with the right status. {@link #handleExceptionInternal} only adds our
 *       {@code code} and {@code timestamp} and hides 5xx details. Never add an {@code @ExceptionHandler}
 *       for a type the parent already handles: startup fails with "Ambiguous @ExceptionHandler
 *       method". Override the parent's {@code handleXxx} instead.</li>
 *   <li><b>Spring Security exceptions</b>: rethrown so they reach ExceptionTranslationFilter, where
 *       RestAccessDeniedHandler (403) and RestAuthenticationEntryPoint (401) write the same format
 *       through {@link ProblemDetailWriter}.</li>
 *   <li><b>Catch-all</b> {@link #handleUnexpected}: 500, logged once with an errorId.</li>
 * </ol>
 *
 * <p>Rule for every handler: never return {@code exception.getMessage()} of a framework or library
 * exception to the client. It can contain SQL, class names or parser internals.
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String DEFAULT_FIELD_MESSAGE = "invalid value";

    private final ProblemDetails problemDetails;

    private ResponseEntity<ProblemDetail> respond(BusinessErrorCodes code, HttpServletRequest request) {
        return respond(code, null, request);
    }

    private ResponseEntity<ProblemDetail> respond(
            BusinessErrorCodes code, @Nullable String detail, HttpServletRequest request) {
        return ResponseEntity.status(code.getHttpStatus())
                .body(problemDetails.create(code, detail, request.getRequestURI()));
    }

    // =====================================================================================
    // 1. Application exceptions
    // =====================================================================================

    /**
     * Every expected business failure (BUG-11). Status and code come from the exception's catalog
     * entry, and the message was written for the client by our own code.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handleBusiness(BusinessException exp, HttpServletRequest request) {
        return respond(exp.getCode(), exp.getMessage(), request);
    }

    /**
     * Redis down during a refresh or a logout (AUTH-01). Like a mail failure: an infrastructure error,
     * logged with an id the client can quote, and nothing about the cause in the body. Each exception
     * has its own code and message, so a failed logout never reads like a failed renewal.
     */
    @ExceptionHandler({SessionStoreUnavailableException.class, SessionRevocationUnavailableException.class})
    public ResponseEntity<ProblemDetail> handleSessionStoreUnavailable(
            BusinessException exp, HttpServletRequest request) {
        String errorId = RequestCorrelationFilter.currentRequestId();
        log.error("{} [errorId={}]", exp.getCode().getDescription(), errorId, exp.getCause());
        return ResponseEntity.status(exp.getCode().getHttpStatus())
                .body(problemDetails.serverError(exp.getCode(), errorId, exp.getMessage(), request.getRequestURI()));
    }

    /**
     * Login or refresh limits reached (SEC-06). {@code Retry-After} tells the client when to try again;
     * the body is the same whichever limit was reached.
     */
    @ExceptionHandler(TooManyAttemptsException.class)
    public ResponseEntity<ProblemDetail> handleTooManyAttempts(
            TooManyAttemptsException exp, HttpServletRequest request) {
        return ResponseEntity.status(exp.getCode().getHttpStatus())
                .header(HttpHeaders.RETRY_AFTER, Long.toString(exp.retryAfterSeconds()))
                .body(problemDetails.create(exp.getCode(), exp.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleBadCredentials(BadCredentialsException exp, HttpServletRequest request) {
        return respond(BAD_CREDENTIALS, request);
    }

    /**
     * Locked, disabled, expired account or expired credentials (all AccountStatusException).
     * Spring checks the account state BEFORE the password, so a specific response would tell anyone
     * who tries an email, with any password, that the account exists and is locked/disabled
     * (account enumeration, OWASP ASVS V2). The client gets the same body as a wrong password; the
     * real reason is only logged (and becomes an audit event with LOG-01).
     */
    @ExceptionHandler(AccountStatusException.class)
    public ResponseEntity<ProblemDetail> handleAccountStatus(AccountStatusException exp, HttpServletRequest request) {
        log.debug("Login refused: account status {}", exp.getClass().getSimpleName());
        return respond(BAD_CREDENTIALS, request);
    }

    /**
     * Thrown by JPA/Hibernate itself (our services throw {@link ResourceNotFoundException}). Its
     * message names entity classes and ids, so it is logged and never returned.
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleEntityNotFound(EntityNotFoundException exp, HttpServletRequest request) {
        log.debug("JPA entity not found ({})", exp.getClass().getSimpleName());
        return respond(ENTITY_NOT_FOUND, request);
    }

    /** Thrown by JPA itself (our services throw {@link ResourceAlreadyExistsException}). Same rule. */
    @ExceptionHandler(EntityExistsException.class)
    public ResponseEntity<ProblemDetail> handleEntityExists(EntityExistsException exp, HttpServletRequest request) {
        log.debug("JPA entity already exists ({})", exp.getClass().getSimpleName());
        return respond(ENTITY_ALREADY_EXISTS, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrityViolation(
            DataIntegrityViolationException exp, HttpServletRequest request) {
        // The DB message names tables and constraints: never return it.
        log.debug(
                "Data integrity violation ({})",
                exp.getMostSpecificCause().getClass().getSimpleName());
        return respond(DATA_CONFLICT, "The resource already exists or violates a constraint", request);
    }

    /** A save based on a stale copy (@Version): the client should reload the resource and retry. */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handleOptimisticLocking(
            OptimisticLockingFailureException exp, HttpServletRequest request) {
        // The message names the entity class and id: never return it.
        log.debug("Optimistic locking failure ({})", exp.getClass().getSimpleName());
        return respond(
                CONCURRENT_MODIFICATION, "The resource was changed by another request. Reload it and retry", request);
    }

    /**
     * Mail failures: Jakarta Mail's checked MessagingException, or Spring's MailException (what
     * JavaMailSender and MailService throw).
     */
    @ExceptionHandler({MessagingException.class, MailException.class})
    public ResponseEntity<ProblemDetail> handleMessaging(Exception exp, HttpServletRequest request) {
        // The SMTP message can contain the host, the account and the server reply: log it, never return it.
        String errorId = RequestCorrelationFilter.currentRequestId();
        log.error("Mail delivery failed [errorId={}]", errorId, exp);
        return ResponseEntity.status(MAIL_SERVICE_UNAVAILABLE.getHttpStatus())
                .body(problemDetails.serverError(
                        MAIL_SERVICE_UNAVAILABLE,
                        errorId,
                        "The email could not be sent. Please try again later.",
                        request.getRequestURI()));
    }

    /**
     * Bean Validation on a {@code @Validated} class or service (AOP method validation).
     * ResponseEntityExceptionHandler does not cover it, so it needs its own handler.
     * This is jakarta.validation.ConstraintViolationException, NOT the Hibernate one:
     * database constraints arrive as DataIntegrityViolationException (handled above).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolation(
            ConstraintViolationException exp, HttpServletRequest request) {
        List<FieldViolation> errors = new ArrayList<>();
        exp.getConstraintViolations().forEach(violation -> {
            // property path "createUser.request.email" -> field "email"
            String field = null;
            for (Path.Node node : violation.getPropertyPath()) {
                field = node.getName();
            }
            errors.add(violation(Objects.requireNonNullElse(field, "value"), violation.getMessage()));
        });
        return ResponseEntity.status(VALIDATION_FAILED.getHttpStatus())
                .body(problemDetails.validation(errors, request.getRequestURI()));
    }

    // =====================================================================================
    // 2. Spring MVC framework exceptions (inherited from ResponseEntityExceptionHandler)
    // =====================================================================================

    /** {@code @Valid @RequestBody} failures. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        List<FieldViolation> errors = new ArrayList<>();
        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.add(violation(
                        error.getField(),
                        // A conversion failure (page=abc) has Spring's message, which names Java types.
                        error.isBindingFailure() ? "invalid value" : error.getDefaultMessage())));
        // Class-level constraints (e.g. "passwords must match") have no field.
        ex.getBindingResult()
                .getGlobalErrors()
                .forEach(error -> errors.add(violation(null, error.getDefaultMessage())));

        // The rejected value is deliberately never included: for a password field it IS the password.
        return handleExceptionInternal(ex, problemDetails.validation(errors, path(request)), headers, status, request);
    }

    /** Constraint failures on {@code @RequestParam} / {@code @PathVariable} (built-in method validation). */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        List<FieldViolation> errors = new ArrayList<>();
        ex.getParameterValidationResults().forEach(result -> {
            String name = Objects.requireNonNullElse(result.getMethodParameter().getParameterName(), "parameter");
            result.getResolvableErrors().forEach(error -> errors.add(violation(name, error.getDefaultMessage())));
        });

        // `status` is 400 for invalid parameters and 500 for an invalid return value: don't hard-code it.
        return handleExceptionInternal(ex, problemDetails.validation(errors, path(request)), headers, status, request);
    }

    /**
     * Single funnel for every framework exception handled by ResponseEntityExceptionHandler. The
     * parent already builds a ProblemDetail; this adds {@code code}, {@code timestamp} and {@code
     * instance} through {@link ProblemDetails}, and replaces any 5xx detail with a generic one.
     */
    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
            Exception ex, @Nullable Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {

        // Same guard as the parent: once the response is committed nothing more can be written.
        if (request instanceof ServletWebRequest servletRequest
                && servletRequest.getResponse() != null
                && servletRequest.getResponse().isCommitted()) {
            return null;
        }

        ProblemDetail problem;
        if (statusCode.is5xxServerError()) {
            // e.g. HttpMessageNotWritableException, MissingPathVariableException: our bug, not the client's.
            String errorId = RequestCorrelationFilter.currentRequestId();
            log.error("Framework error [errorId={}]", errorId, ex);
            problem = problemDetails.serverError(SERVER_ERROR, errorId, "An unexpected error occurred", path(request));
            problem.setStatus(statusCode.value());
        } else if (body instanceof ProblemDetail built
                && built.getProperties() != null
                && built.getProperties().containsKey(ProblemDetails.CODE)) {
            // Built by the validation overrides above.
            problem = built;
        } else {
            // Client mistake: no stack trace, and never ex.getMessage() (it can contain parser internals).
            log.debug("Client error {} ({})", statusCode.value(), ex.getClass().getSimpleName());
            BusinessErrorCodes code = switch (statusCode.value()) {
                case 404 -> ENDPOINT_NOT_FOUND;
                case 405 -> HTTP_METHOD_NOT_ALLOWED;
                case 406 -> MEDIA_TYPE_NOT_ACCEPTABLE;
                case 415 -> MEDIA_TYPE_NOT_SUPPORTED;
                default -> MALFORMED_REQUEST;
            };
            // The parent's detail is Spring's client-safe text, e.g. "Method 'PUT' is not supported."
            String detail = (body instanceof ProblemDetail parent) ? parent.getDetail() : null;
            problem = problemDetails.create(statusCode.value(), code, detail, path(request));
        }
        // Keep `headers`: they carry e.g. the Allow header of a 405.
        return new ResponseEntity<>(problem, headers, statusCode);
    }

    // =====================================================================================
    // 3. Spring Security exceptions: rethrow so the security handlers own 401 / 403
    // =====================================================================================

    /** Missing permission (e.g. @PreAuthorize). Rethrow the SAME instance; a new one makes Spring log a WARN. */
    @ExceptionHandler(AccessDeniedException.class)
    public void handleAccessDenied(AccessDeniedException exp) {
        throw exp;
    }

    /** Authentication failures other than the login ones handled above (more specific types win). */
    @ExceptionHandler(AuthenticationException.class)
    public void handleAuthentication(AuthenticationException exp) {
        throw exp;
    }

    // =====================================================================================
    // 4. Catch-all: anything not handled above
    // =====================================================================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception exp, HttpServletRequest request) {
        String errorId = RequestCorrelationFilter.currentRequestId();
        log.error("Unhandled exception [errorId={}]", errorId, exp);
        return ResponseEntity.status(SERVER_ERROR.getHttpStatus())
                .body(problemDetails.serverError(
                        SERVER_ERROR, errorId, "An unexpected error occurred", request.getRequestURI()));
    }

    // =====================================================================================
    // Helpers
    // =====================================================================================

    private static FieldViolation violation(@Nullable String field, @Nullable String message) {
        return new FieldViolation(field, Objects.requireNonNullElse(message, DEFAULT_FIELD_MESSAGE));
    }

    private static @Nullable String path(WebRequest request) {
        return request instanceof ServletWebRequest servletRequest
                ? servletRequest.getRequest().getRequestURI()
                : null;
    }
}
