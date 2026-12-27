package com.association.assofin.shared.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Set;

/** The endpoints anyone may call, shared by SecurityConfig and the JWT filter (which skips them). */
public final class PublicEndpoints {

    /**
     * {@code /auth/refresh} is public because it is called exactly when the access token has expired:
     * the refresh cookie is its credential (AUTH-01).
     */
    public static final String LOGIN = "/auth/login";

    public static final String[] PATHS = {LOGIN, "/auth/refresh", "/auth/logout"};

    private static final Set<String> PATH_SET = Set.of(PATHS);

    private PublicEndpoints() {}

    /** True for a request to one of {@link #PATHS}, relative to the context path ({@code /api/v1}). */
    public static boolean matches(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return PATH_SET.contains(path);
    }
}
