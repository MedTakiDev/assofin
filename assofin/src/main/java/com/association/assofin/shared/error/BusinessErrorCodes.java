package com.association.assofin.shared.error;

import static org.springframework.http.HttpStatus.*;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * The error catalog. Each constant's <b>name</b> is the stable {@code code} sent to clients in every
 * error response (e.g. {@code "ENTITY_NOT_FOUND"}): clients branch and translate on it, never on the
 * text. Each entry also carries the HTTP status it produces and a short English title.
 *
 * <p>To add an error: add a constant here and throw a {@link BusinessException} subclass that uses it
 * (or map a framework exception to it in {@link GlobalExceptionHandler}). Never rename or reuse a
 * constant: the name is part of the API.
 *
 * <p>Naming: don't give a constant the same name as an {@link HttpStatus} constant (e.g.
 * METHOD_NOT_ALLOWED): because of the static import it would refer to itself and fail to compile.
 */
@Getter
public enum BusinessErrorCodes {

    // Authentication and authorization
    /** Wrong email or password. Also used for locked or disabled accounts, so login never reveals them. */
    BAD_CREDENTIALS(UNAUTHORIZED, "Login and / or password is incorrect"),
    AUTHENTICATION_REQUIRED(UNAUTHORIZED, "Authentication required"),
    /** The refresh token is missing, expired, revoked or reused: sign in again (AUTH-01). */
    SESSION_EXPIRED(UNAUTHORIZED, "Session expired"),
    ACCESS_DENIED(FORBIDDEN, "Access denied"),
    /**
     * A state-changing request without a valid X-XSRF-TOKEN header (SEC-07). The front end sends
     * it automatically; reloading the page gets a fresh token.
     */
    CSRF_TOKEN_INVALID(FORBIDDEN, "Missing or invalid CSRF token"),
    /** Too many login or refresh attempts; the response has a Retry-After header (SEC-06). */
    TOO_MANY_ATTEMPTS(TOO_MANY_REQUESTS, "Too many attempts"),

    // Request errors detected by Spring MVC or Bean Validation
    VALIDATION_FAILED(BAD_REQUEST, "Validation failed"),
    MALFORMED_REQUEST(BAD_REQUEST, "Malformed or unreadable request"),
    ENDPOINT_NOT_FOUND(NOT_FOUND, "Endpoint not found"),
    HTTP_METHOD_NOT_ALLOWED(METHOD_NOT_ALLOWED, "HTTP method not allowed"),
    MEDIA_TYPE_NOT_SUPPORTED(UNSUPPORTED_MEDIA_TYPE, "Media type not supported"),
    MEDIA_TYPE_NOT_ACCEPTABLE(NOT_ACCEPTABLE, "Requested media type not acceptable"),

    // Data
    ENTITY_ALREADY_EXISTS(CONFLICT, "Entity already exists"),
    ENTITY_NOT_FOUND(NOT_FOUND, "Entity does not exist"),
    DATA_CONFLICT(CONFLICT, "The request conflicts with existing data"),
    CONCURRENT_MODIFICATION(CONFLICT, "The resource was changed by another request"),
    /** e.g. renaming or deleting a system role (BUG-10). */
    PROTECTED_RESOURCE(CONFLICT, "The resource is protected"),
    /** e.g. deleting a role still assigned to users (BUG-10). */
    RESOURCE_IN_USE(CONFLICT, "The resource is still in use"),

    // Server and infrastructure
    SERVER_ERROR(INTERNAL_SERVER_ERROR, "Internal server error"),
    MAIL_SERVICE_UNAVAILABLE(SERVICE_UNAVAILABLE, "Email service unavailable"),
    /** The refresh-token store (Redis) can't be reached, so sessions can't be renewed (AUTH-01). */
    SESSION_STORE_UNAVAILABLE(SERVICE_UNAVAILABLE, "Session store unavailable"),
    /** Logout cleared the cookies, but Redis couldn't confirm the session ended (AUTH-01). */
    SESSION_REVOCATION_UNAVAILABLE(SERVICE_UNAVAILABLE, "Session revocation unavailable"),
    ;

    private final HttpStatus httpStatus;

    /** Short, fixed English title; becomes the problem's {@code title}. */
    private final String description;

    BusinessErrorCodes(HttpStatus httpStatus, String description) {
        this.httpStatus = httpStatus;
        this.description = description;
    }
}
