import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { APP_CONFIG, isApiRequest } from '@core/config/app.config';
import { supportReference, userMessage } from '@core/errors/error-messages';
import { injectTranslate, Translate } from '@core/i18n/translate';
import { SKIP_GLOBAL_ERROR } from '@core/errors/skip-global-error';
import { ApiProblem, problemFrom } from '@core/models/api-problem';
import { messageSeverity, NotificationService } from '@core/services/notification.service';

/**
 * The one place where a failed API call is handled (FE-03):
 *
 * 1. It becomes an ApiProblem (problemFrom), rethrown to the caller, whatever went wrong: callers
 *    never see an HttpErrorResponse, and always have `status` and `code`.
 * 2. The errors no screen can handle get one global toast:
 *    0 network, 401 session expired, 403, 408 timeout, 429 throttled and 5xx.
 * 3. A request with SKIP_GLOBAL_ERROR gets neither: its caller handles everything.
 * 4. 400, 404, 409 and 422 are left to the caller: a form shows them next to its fields
 *    (fieldErrors), a page next to what failed. A toast as well would announce them twice.
 *
 * Requests that are not for the API (images, translations) pass through untouched.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const config = inject(APP_CONFIG);
  if (!isApiRequest(req.url, config)) {
    return next(req);
  }
  // Only API calls need these: other requests (images, translation files) pass straight through.
  const authService = inject(AuthService);
  const notificationService = inject(NotificationService);
  const t = injectTranslate();

  return next(req).pipe(
    catchError((error: unknown) => {
      if (!(error instanceof HttpErrorResponse)) {
        return throwError(() => error);
      }
      const problem = problemFrom(error);
      if (!req.context.get(SKIP_GLOBAL_ERROR)) {
        reportGlobally(problem, authService, notificationService, t);
      }
      // Never swallowed: the caller still decides what its screen shows.
      return throwError(() => problem);
    }),
  );
};

function reportGlobally(
  problem: ApiProblem,
  authService: AuthService,
  notificationService: NotificationService,
  t: Translate,
): void {
  const { status } = problem;

  if (status === 401) {
    /*
     * Only the Angular state is cleared: no navigation, no /auth/logout, no reload. The guards
     * navigate. A toast only if someone was signed in: then the session really expired. The first
     * anonymous visit also gets a 401 (checkSession), and that's not news to anyone.
     */
    const wasSignedIn = authService.isAuthenticated();
    authService.clearSession();
    if (wasSignedIn) {
      notificationService.show({
        severity: messageSeverity.warning,
        summary: userMessage(problem, t),
      });
    }
    return;
  }

  const global =
    status === 0 || status === 403 || status === 408 || status === 429 || status >= 500;
  if (!global) {
    return;
  }
  notificationService.show({
    severity: status === 0 || status === 408 ? messageSeverity.warning : messageSeverity.error,
    summary: userMessage(problem, t),
    detail: supportReference(problem, t),
  });
}
