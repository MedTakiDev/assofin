import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { APP_CONFIG, isApiRequest } from '@core/config/app.config';
import { newRequestId, REQUEST_ID_HEADER } from '@core/logging/request-id';

/**
 * Gives every API call an X-Request-Id (LOG-01). The back end keeps it, puts it on its log lines
 * and in every error body, so a support ticket quoting it leads to the server's lines. A retry
 * after a session refresh keeps the same id: it is the same call. Other requests get nothing.
 */
export const correlationInterceptor: HttpInterceptorFn = (req, next) => {
  if (!isApiRequest(req.url, inject(APP_CONFIG)) || req.headers.has(REQUEST_ID_HEADER)) {
    return next(req);
  }
  return next(req.clone({ setHeaders: { [REQUEST_ID_HEADER]: newRequestId() } }));
};
