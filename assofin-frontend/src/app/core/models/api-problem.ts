import { HttpErrorResponse } from '@angular/common/http';

/**
 * The body of every error response from the API: RFC 9457 Problem Details (application/problem+json).
 * Branch (and later translate) on `code`, never on `title` or `detail`.
 * The list of codes is in the back end's BusinessErrorCodes and in the OpenAPI spec.
 */
export interface ApiProblem {
  type: string;
  title: string;
  status: number;
  /** Client-safe explanation of this occurrence. */
  detail: string;
  /** Request path. */
  instance?: string;
  /**
   * Stable code, e.g. 'BAD_CREDENTIALS', 'ENTITY_NOT_FOUND', 'VALIDATION_FAILED'. One code comes from
   * the front end itself: 'REQUEST_TIMEOUT' (timeoutInterceptor).
   */
  code: string;
  timestamp: string;
  /**
   * The request's id, on every error the API returns (also in the X-Request-Id header). Quote it
   * to support: the server's log lines for this request carry it.
   */
  requestId?: string;
  /** 5xx only: the same value as requestId, kept for clients that read this name. */
  errorId?: string;
  /** VALIDATION_FAILED only. `field` is absent for a rule on the whole object. */
  errors?: { field?: string; message: string }[];
  /** TOO_MANY_ATTEMPTS only: seconds to wait, from the Retry-After header (SEC-06). Front end only. */
  retryAfterSeconds?: number;
}

/** Codes the front end makes itself, for failures without a Problem Details body (FE-03). */
export const NETWORK_ERROR = 'NETWORK_ERROR';
export const UNKNOWN_ERROR = 'UNKNOWN_ERROR';

export function isApiProblem(value: unknown): value is ApiProblem {
  return (
    typeof value === 'object' &&
    value !== null &&
    typeof (value as ApiProblem).code === 'string' &&
    typeof (value as ApiProblem).status === 'number'
  );
}

/** The problem in an HttpErrorResponse, or in an already unwrapped body; null if there is none. */
export function toApiProblem(error: unknown): ApiProblem | null {
  const body = error instanceof HttpErrorResponse ? error.error : error;
  return isApiProblem(body) ? body : null;
}

/**
 * Every failed HTTP call as an ApiProblem, the only error shape callers ever see (FE-03): the API's
 * body when it is one, otherwise a problem made here, status kept. Status 0 (no answer at all)
 * becomes NETWORK_ERROR; any other body (a proxy's HTML page, say) UNKNOWN_ERROR.
 */
export function problemFrom(error: HttpErrorResponse): ApiProblem {
  const problem: ApiProblem = toApiProblem(error) ?? {
    type: 'about:blank',
    title: error.status === 0 ? 'Network error' : error.statusText || 'Error',
    status: error.status,
    detail: '',
    instance: error.url ?? undefined,
    code: error.status === 0 ? NETWORK_ERROR : UNKNOWN_ERROR,
    timestamp: new Date().toISOString(),
  };
  const retryAfter = Number(error.headers?.get('Retry-After'));
  return Number.isInteger(retryAfter) && retryAfter > 0
    ? { ...problem, retryAfterSeconds: retryAfter }
    : problem;
}

/**
 * A VALIDATION_FAILED problem split for a form: `fields` maps each field name to its first message
 * (for the control's error), `other` holds the rules on the whole object (for the form's message).
 */
export function fieldErrors(problem: ApiProblem): {
  fields: Record<string, string>;
  other: string[];
} {
  const fields: Record<string, string> = {};
  const other: string[] = [];
  for (const { field, message } of problem.errors ?? []) {
    if (field === undefined || field === '') {
      other.push(message);
    } else {
      fields[field] ??= message;
    }
  }
  return { fields, other };
}
