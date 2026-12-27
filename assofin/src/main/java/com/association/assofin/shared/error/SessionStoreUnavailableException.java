package com.association.assofin.shared.error;

/**
 * 503: the refresh-token store (Redis) can't be reached (AUTH-01). Requests with a valid access token
 * are not affected; only renewing a session is. {@link GlobalExceptionHandler} logs the cause with an
 * error id and sends the client a generic message only.
 */
public class SessionStoreUnavailableException extends BusinessException {

    public SessionStoreUnavailableException(Throwable cause) {
        super(
                BusinessErrorCodes.SESSION_STORE_UNAVAILABLE,
                "Sessions can't be renewed right now. Please try again shortly.");
        initCause(cause);
    }
}
