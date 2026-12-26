package com.association.assofin.shared.error;

/**
 * 503 on logout (AUTH-01): the browser's cookies were cleared, but the session store couldn't confirm
 * that the session ended on the server. Until it does, or the session expires, a copied refresh token
 * could still renew it, so logout must not claim success. {@link GlobalExceptionHandler} logs the
 * cause with an error id; the client only gets the message below.
 */
public class SessionRevocationUnavailableException extends BusinessException {

    public SessionRevocationUnavailableException(Throwable cause) {
        super(
                BusinessErrorCodes.SESSION_REVOCATION_UNAVAILABLE,
                "You are signed out on this device, but the server could not confirm that your session"
                        + " has ended. Please sign out again shortly.");
        initCause(cause);
    }
}
