import { ApiProblem, NETWORK_ERROR } from '@core/models/api-problem';

/**
 * Every error text the user can see, in one place, keyed by the problem's `code` (FE-03). Never
 * show the API's `title`: it is for developers. FE-07 (i18n) turns these values into translation
 * keys; nothing else in the app has to change.
 */
export const ERROR_MESSAGES: Readonly<Record<string, string>> = {
  BAD_CREDENTIALS: 'Invalid email or password. Please try again.',
  AUTHENTICATION_REQUIRED: 'Your session has expired. Please sign in again.',
  SESSION_EXPIRED: 'Your session has expired. Please sign in again.',
  ACCESS_DENIED: 'You do not have permission to do this.',
  CSRF_TOKEN_INVALID: 'This page is out of date. Reload it and try again.',
  TOO_MANY_ATTEMPTS: 'Too many attempts. Please wait a few minutes and try again.',
  REQUEST_TIMEOUT: 'The server took too long to answer. Please try again.',
  [NETWORK_ERROR]: 'Cannot reach the server. Check your internet connection.',
};

export const GENERIC_ERROR = 'Something went wrong. Please try again.';
export const SERVER_ERROR = 'Something went wrong on our side. Please try again later.';

/** The sentence to show the user for a problem. */
export function userMessage(problem: ApiProblem): string {
  if (problem.code === 'TOO_MANY_ATTEMPTS' && problem.retryAfterSeconds !== undefined) {
    const minutes = Math.ceil(problem.retryAfterSeconds / 60);
    return minutes <= 1
      ? 'Too many attempts. Please wait a minute and try again.'
      : `Too many attempts. Please wait ${minutes} minutes and try again.`;
  }
  const known = ERROR_MESSAGES[problem.code];
  if (known !== undefined) {
    return known;
  }
  if (problem.status >= 500) {
    return SERVER_ERROR;
  }
  // 400, 404, 409...: the API's detail is written for the user (client-safe, ERR-01).
  return problem.detail || GENERIC_ERROR;
}

/** The reference to quote to support for a server error: the request id, also in the server log. */
export function supportReference(problem: ApiProblem): string | undefined {
  const id = problem.requestId ?? problem.errorId;
  return problem.status >= 500 && id ? `Reference: ${id}` : undefined;
}
