import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError, timeout, TimeoutError } from 'rxjs';
import { APP_CONFIG, isApiRequest } from '@core/config/app.config';
import { ApiProblem } from '@core/models/api-problem';

export const REQUEST_TIMEOUT = 'REQUEST_TIMEOUT';

/**
 * Abandons an API call after the configured time (NG_APP_API_TIMEOUT), FE-06. The caller then gets
 * the same shape as any API error: an HttpErrorResponse with status 408 and an ApiProblem body whose
 * code is REQUEST_TIMEOUT. That code is produced here, by the front end; the API never sends it.
 *
 * Registered after errorInterceptor (API_INTERCEPTORS): responses travel back through the interceptors
 * in reverse order, so errorInterceptor sees the timeout and shows its message.
 */
export const timeoutInterceptor: HttpInterceptorFn = (req, next) => {
  const config = inject(APP_CONFIG);
  if (!isApiRequest(req.url, config)) {
    return next(req);
  }
  return next(req).pipe(
    timeout(config.timeout),
    catchError((error: unknown) => {
      if (!(error instanceof TimeoutError)) {
        return throwError(() => error);
      }
      const problem: ApiProblem = {
        type: 'about:blank',
        title: 'Request Timeout',
        status: 408,
        detail: 'The server took too long to answer. Please try again.',
        instance: req.url,
        code: REQUEST_TIMEOUT,
        timestamp: new Date().toISOString(),
      };
      return throwError(
        () =>
          new HttpErrorResponse({
            error: problem,
            status: 408,
            statusText: 'Request Timeout',
            url: req.urlWithParams,
          }),
      );
    }),
  );
};
