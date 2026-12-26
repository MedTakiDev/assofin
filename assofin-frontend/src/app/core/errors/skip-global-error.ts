import { HttpContextToken } from '@angular/common/http';

/**
 * Set on a request whose caller handles every error itself: errorInterceptor shows no toast and,
 * on 401, doesn't clear the session (FE-03). Login uses it, because there a 401 means a wrong
 * password, not an expired session.
 *
 *   this.api.post('auth/login', body, { context: new HttpContext().set(SKIP_GLOBAL_ERROR, true) })
 *
 * In its own file so that services can use it without importing the interceptor.
 */
export const SKIP_GLOBAL_ERROR = new HttpContextToken<boolean>(() => false);
