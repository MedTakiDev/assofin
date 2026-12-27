import {
  HttpErrorResponse,
  HttpHeaders,
  HttpInterceptorFn,
  HttpRequest,
} from '@angular/common/http';
import { inject, InjectionToken } from '@angular/core';
import { catchError, switchMap, throwError, timer } from 'rxjs';
import { NO_REFRESH_ON_401 } from '@auth/auth-endpoints';
import { AuthService } from '@auth/services/auth.service';
import { APP_CONFIG, AppConfig, isApiRequest } from '@core/config/app.config';
import { isApiProblem } from '@core/models/api-problem';
import { joinApiUrl } from '@core/services/api.service';

/**
 * Milliseconds to wait after a refresh before retrying (AUTH-01). When two tabs refresh at once,
 * the back end renews the session for one; the other gets the same 204 without cookies, and must
 * retry only once the first tab's new cookie is in the browser (refresh token explained.md, 13).
 * JavaScript can't tell the two 204s apart, so every retry waits this long: once per access token
 * lifetime, not per request. Tests set 0.
 */
export const SESSION_REFRESH_SETTLE_MS = new InjectionToken<number>('SESSION_REFRESH_SETTLE_MS', {
  providedIn: 'root',
  factory: () => 150,
});

/**
 * Silent refresh (AUTH-01). When an API call answers 401 because the access cookie expired, it
 * renews the session with the refresh cookie and retries the call once. The user never notices.
 *
 * - One refresh for all the calls that fail together (AuthService.refreshSession).
 * - The retry is safe for every method: a 401 means the security filter refused the request before
 *   any code ran. Nothing else is retried (a timeout or a 5xx may have done something).
 * - Never a loop: login, refresh and logout are left alone, and a retried call that gets 401 again
 *   is not refreshed again.
 *
 * What the refresh's failure means for the call that triggered it:
 * - 401: the session is over. The call's own 401 goes on; errorInterceptor clears the session and
 *   says it expired.
 * - 503, 429, network: "try later", not a sign-out. The call fails with that error instead, so
 *   errorInterceptor shows it and keeps the session.
 *
 * Registered after errorInterceptor (API_INTERCEPTORS): responses come back in reverse order, so
 * this one sees the 401 first and errorInterceptor sees only the final outcome.
 */
export const sessionRefreshInterceptor: HttpInterceptorFn = (req, next) => {
  const config = inject(APP_CONFIG);
  if (!isApiRequest(req.url, config) || isExcluded(req, config)) {
    return next(req);
  }
  const authService = inject(AuthService);
  const settleMs = inject(SESSION_REFRESH_SETTLE_MS);

  return next(req).pipe(
    catchError((error: unknown) => {
      if (!(error instanceof HttpErrorResponse) || error.status !== 401) {
        return throwError(() => error);
      }
      return authService.refreshSession().pipe(
        catchError((refreshError: unknown) =>
          throwError(() => refreshFailure(error, refreshError)),
        ),
        switchMap(() => timer(settleMs)),
        // The one retry. Its own errors, a second 401 included, go on as they are.
        switchMap(() => next(req)),
      );
    }),
  );
};

function isExcluded(req: HttpRequest<unknown>, config: AppConfig): boolean {
  return NO_REFRESH_ON_401.some((path) => req.url === joinApiUrl(config.apiUrl, path));
}

/** What the call that triggered the refresh fails with when the refresh fails. */
function refreshFailure(original: HttpErrorResponse, refreshError: unknown): unknown {
  if (!isApiProblem(refreshError)) {
    return refreshError;
  }
  if (refreshError.status === 401) {
    return original;
  }
  // Rebuilt as an HTTP error, so errorInterceptor shows it like any other (with Retry-After).
  return new HttpErrorResponse({
    status: refreshError.status,
    statusText: refreshError.title,
    error: refreshError,
    url: original.url ?? undefined,
    headers:
      refreshError.retryAfterSeconds === undefined
        ? undefined
        : new HttpHeaders({ 'Retry-After': String(refreshError.retryAfterSeconds) }),
  });
}
