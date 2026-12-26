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
}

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
