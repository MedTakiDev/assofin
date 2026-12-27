import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { APP_CONFIG, isApiRequest } from '@core/config/app.config';

/**
 * Sends the session cookies with API requests, and only with them (FE-06). Needed when the API is
 * on another origin (NG_APP_API_BASE_URL set); on the same origin the browser sends them anyway.
 * A request to any other site never gets them.
 */
export const credentialsInterceptor: HttpInterceptorFn = (req, next) => {
  const config = inject(APP_CONFIG);
  if (!isApiRequest(req.url, config) || req.withCredentials) {
    return next(req);
  }
  return next(req.clone({ withCredentials: true }));
};
