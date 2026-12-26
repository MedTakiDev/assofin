import { HttpInterceptorFn } from '@angular/common/http';
import { credentialsInterceptor } from './credentials-interceptor';
import { errorInterceptor } from './error-interceptor';
import { timeoutInterceptor } from './timeout-interceptor';

/**
 * The app's HTTP interceptors, in order (FE-06). Requests pass through them in this order,
 * responses and errors in the reverse one:
 * 1. credentials: session cookies on API requests only;
 * 2. error: one message per failed request. It must come before timeout to see its 408;
 * 3. timeout: abandons a slow API call as a 408 REQUEST_TIMEOUT.
 */
export const API_INTERCEPTORS: HttpInterceptorFn[] = [
  credentialsInterceptor,
  errorInterceptor,
  timeoutInterceptor,
];
