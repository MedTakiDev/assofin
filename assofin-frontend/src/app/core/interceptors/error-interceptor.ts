import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { messageSeverity, NotificationService } from '@core/services/notification.service';
import { toApiProblem } from '@core/models/api-problem';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const notificationService = inject(NotificationService);

  return next(req).pipe(
    catchError((error: unknown) => {
      if (!(error instanceof HttpErrorResponse)) {
        return throwError(() => error);
      }
      // Every API error body is an ApiProblem (RFC 9457); null for network errors.
      const problem = toApiProblem(error);
      switch (error.status) {
        // ======================================================
        // 400 Bad Request
        // ======================================================
        case 400:
          notificationService.show({
            severity: messageSeverity.error,
            summary: 'Invalid request.',
            // e.g. "The request contains invalid values. See errors."; forms read problem.errors themselves.
            detail: problem?.detail,
          });
          break;

        // ======================================================
        // 401 Unauthorized
        // ======================================================

        case 401:
          /*
           * IMPORTANT:
           *
           * Do NOT:
           *
           * - navigate
           * - call /auth/logout
           * - reload the application
           *
           * The interceptor only synchronizes the global
           * authentication state.
           *
           * The AuthGuard is responsible for navigation.
           */
          authService.clearSession();
          break;
        // ======================================================
        // 403 Forbidden
        // ======================================================
        case 403:
          notificationService.show({
            severity: messageSeverity.error,
            summary: 'Access Denied: Insufficient authorization permissions.',
          });
          break;

        // ======================================================
        // 408 Request Timeout (made by timeoutInterceptor)
        // ======================================================
        case 408:
          notificationService.show({
            severity: messageSeverity.warning,
            summary: 'The server took too long to answer.',
            detail: 'Please try again.',
          });
          break;

        // ======================================================
        // 500 / 503
        // ======================================================
        case 500:
        case 503:
          notificationService.show({
            severity: messageSeverity.error,
            summary: 'Internal service failure. Our engineers are investigating.',
            // The same id is in the server log: users can quote it to support.
            detail: problem?.errorId ? `Reference: ${problem.errorId}` : undefined,
          });
          break;

        // ======================================================
        // Network error
        // ======================================================
        case 0:
          notificationService.show({
            severity: messageSeverity.warning,
            summary: 'Network error detected. Check your internet connection.',
          });
          break;

        // ======================================================
        // Other errors
        // ======================================================
        default:
          break;
      }

      /*
       * NEVER swallow the error.
       *
       * The component/service/repository that initiated
       * the request should still be able to handle it.
       */
      return throwError(() => error);
    }),
  );
};
