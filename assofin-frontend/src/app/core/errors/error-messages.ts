import { ApiProblem, NETWORK_ERROR } from '@core/models/api-problem';
import { Translate } from '@core/i18n/translate';

/**
 * The problem codes with their own text, under `errors.<code>` in public/i18n (FE-03, FE-07).
 * Never show the API's `title`: it is for developers. i18n-files.spec.ts checks each has a key.
 */
export const CODES_WITH_TEXT = [
  'BAD_CREDENTIALS',
  'AUTHENTICATION_REQUIRED',
  'SESSION_EXPIRED',
  'ACCESS_DENIED',
  'CSRF_TOKEN_INVALID',
  'TOO_MANY_ATTEMPTS',
  'REQUEST_TIMEOUT',
  NETWORK_ERROR,
] as const;

export const GENERIC_ERROR_KEY = 'errors.generic';
export const SERVER_ERROR_KEY = 'errors.server';

const CODES: ReadonlySet<string> = new Set(CODES_WITH_TEXT);

/** The sentence to show the user for a problem, in the current language. */
export function userMessage(problem: ApiProblem, t: Translate): string {
  if (problem.code === 'TOO_MANY_ATTEMPTS' && problem.retryAfterSeconds !== undefined) {
    const minutes = Math.ceil(problem.retryAfterSeconds / 60);
    return minutes <= 1
      ? t('errors.tooManyAttemptsOneMinute')
      : t('errors.tooManyAttemptsMinutes', { minutes });
  }
  if (CODES.has(problem.code)) {
    return t(`errors.${problem.code}`);
  }
  if (problem.status >= 500) {
    return t(SERVER_ERROR_KEY);
  }
  // 400, 404, 409...: the API's detail is written for the user (client-safe, ERR-01). It comes in
  // the API's language (English) until the API translates it.
  return problem.detail || t(GENERIC_ERROR_KEY);
}

/** The reference to quote to support for a server error: the request id, also in the server log. */
export function supportReference(problem: ApiProblem, t: Translate): string | undefined {
  const id = problem.requestId ?? problem.errorId;
  return problem.status >= 500 && id ? t('errors.reference', { id }) : undefined;
}
