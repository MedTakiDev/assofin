import {
  HttpInterceptorFn,
  provideHttpClient,
  withInterceptors,
  withXsrfConfiguration,
} from '@angular/common/http';
import { EnvironmentProviders } from '@angular/core';
import { correlationInterceptor } from './correlation-interceptor';
import { credentialsInterceptor } from './credentials-interceptor';
import { errorInterceptor } from './error-interceptor';
import { sessionRefreshInterceptor } from './session-refresh-interceptor';
import { timeoutInterceptor } from './timeout-interceptor';

/**
 * The app's HTTP interceptors, in order (FE-06). Requests pass through them in this order,
 * responses and errors in the reverse one:
 * 1. correlation: an X-Request-Id on API requests (LOG-01). First, so the error interceptor can
 *    log the id it sent, and a retry keeps it;
 * 2. credentials: session cookies on API requests only;
 * 3. error: one message and one log line per failed request. It sees only the final outcome, so
 *    it comes before the two below: after a refresh and its retry, and including timeout's 408;
 * 4. sessionRefresh: on 401, renews the session and retries once (AUTH-01). Before timeout, so
 *    the retry gets its own time limit;
 * 5. timeout: abandons a slow API call as a 408 REQUEST_TIMEOUT.
 */
export const API_INTERCEPTORS: HttpInterceptorFn[] = [
  correlationInterceptor,
  credentialsInterceptor,
  errorInterceptor,
  sessionRefreshInterceptor,
  timeoutInterceptor,
];

/**
 * The CSRF double-submit cookie and header (SEC-07), the names the back end uses
 * (CsrfCookieRepositoryFactory). Angular copies the cookie into the header on every POST, PUT,
 * PATCH and DELETE to a relative or same-origin URL, never to another site. So the API must be on
 * the app's origin (NG_APP_API_BASE_URL empty): see docs/adr/0001-csrf-with-cookie-jwt.md.
 */
export const XSRF_COOKIE = 'XSRF-TOKEN';
export const XSRF_HEADER = 'X-XSRF-TOKEN';

/** HttpClient as the app uses it: the interceptors above and the CSRF header. Tests use it too. */
export function provideApiHttpClient(): EnvironmentProviders {
  return provideHttpClient(
    withInterceptors(API_INTERCEPTORS),
    withXsrfConfiguration({ cookieName: XSRF_COOKIE, headerName: XSRF_HEADER }),
  );
}
