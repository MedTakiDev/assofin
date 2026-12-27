/**
 * The session endpoints, relative to the API (ApiService adds the base and /api/v1). One place, so
 * AuthRepository calls them and sessionRefreshInterceptor recognizes them from the same strings.
 */
export const AUTH_ENDPOINTS = {
  login: 'auth/login',
  refresh: 'auth/refresh',
  logout: 'auth/logout',
  /** The signed-in user's profile: who the session belongs to. */
  session: 'users/me',
} as const;

/**
 * The calls a 401 must not trigger a refresh for (AUTH-01): on login a 401 is a wrong password, on
 * refresh the session is over, on logout it is ending anyway.
 */
export const NO_REFRESH_ON_401 = [
  AUTH_ENDPOINTS.login,
  AUTH_ENDPOINTS.refresh,
  AUTH_ENDPOINTS.logout,
] as const;
