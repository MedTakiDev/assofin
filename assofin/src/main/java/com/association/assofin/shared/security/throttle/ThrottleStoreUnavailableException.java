package com.association.assofin.shared.security.throttle;

/** The throttle's store can't be reached (connection failure or timeout). {@link AuthThrottle} lets the request through. */
public class ThrottleStoreUnavailableException extends RuntimeException {

    public ThrottleStoreUnavailableException(Throwable cause) {
        super("Throttle store unavailable", cause);
    }
}
