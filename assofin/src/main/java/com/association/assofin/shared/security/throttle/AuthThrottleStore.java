package com.association.assofin.shared.security.throttle;

import java.time.Duration;
import java.util.Optional;

/**
 * Where the counters of {@link AuthThrottle} live. Ids are fingerprints computed by the caller, never
 * an email or an address in clear. Each method is atomic. A wait, when present, is how long until the
 * counter that refused expires.
 *
 * @throws ThrottleStoreUnavailableException from every method, when the store can't be reached
 */
public interface AuthThrottleStore {

    /** Counts one request from this address; a wait when the count is now over {@code limit}. */
    Optional<Duration> countRequest(String addressId, int limit, Duration window);

    /**
     * Refuses when the email or the address already has {@code limit} failures. Otherwise counts this
     * attempt as a failure <b>in advance</b> for both, so parallel attempts can never exceed a limit;
     * {@link #endLogin} takes it back when the attempt didn't fail.
     */
    Optional<Duration> beginLogin(String emailId, String addressId, int emailLimit, int addressLimit, Duration window);

    /**
     * Ends an attempt counted by {@link #beginLogin} that wasn't a failure. A success also clears the
     * email's failures; a cancelled attempt (the server, not the password, failed) only takes back its own.
     */
    void endLogin(String emailId, String addressId, boolean succeeded);
}
