package com.association.assofin.shared.logging.audit;

/** What the audit trail records (LOG-01). Names are stable: dashboards and alerts filter on them. */
public enum AuditEvent {
    LOGIN_SUCCESS,
    LOGIN_FAILURE,
    /** A login or refresh refused by the brute-force limits (SEC-06). */
    AUTH_THROTTLED,
    LOGOUT,
    ACCESS_DENIED,
    /** An old refresh token came back: probably a stolen copy; the session was ended (AUTH-02). */
    REFRESH_TOKEN_REUSE_DETECTED,
    BOOTSTRAP_ADMIN_CREATED,
    USER_CREATED,
    ROLE_CREATED,
    ROLE_UPDATED,
    ROLE_DELETED
}
