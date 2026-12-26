import { Injectable, inject } from '@angular/core';
import {
  HttpClient,
  HttpContext,
  HttpErrorResponse,
  HttpHeaders,
  HttpParams,
} from '@angular/common/http';
import { Observable, catchError, throwError } from 'rxjs';

import { APP_CONFIG } from '@core/config/app.config';

/** Cookies are added by credentialsInterceptor, the timeout by timeoutInterceptor (FE-06). */
export interface ApiOptions {
  params?: HttpParams;
  headers?: HttpHeaders;
  context?: HttpContext;
}

/** `base` + `/` + `path`, whatever slashes either side has: 'roles', '/roles' and 'roles/' alike. */
export function joinApiUrl(base: string, path: string): string {
  const cleanPath = path.replace(/^\/+/, '').replace(/\/+$/, '');
  const cleanBase = base.replace(/\/+$/, '');
  return cleanPath === '' ? cleanBase : `${cleanBase}/${cleanPath}`;
}

@Injectable({
  providedIn: 'root',
})
export class ApiService {
  private readonly config = inject(APP_CONFIG);
  private readonly http = inject(HttpClient);

  /** `path` is relative to the API, e.g. 'users/me': the base and API_PATH come from APP_CONFIG. */
  private url(path: string): string {
    return joinApiUrl(this.config.apiUrl, path);
  }

  get<T>(path: string, options: ApiOptions = {}): Observable<T> {
    return this.http.get<T>(this.url(path), options).pipe(catchError(this.formatErrors));
  }

  post<T>(path: string, body: unknown = {}, options: ApiOptions = {}): Observable<T> {
    return this.http.post<T>(this.url(path), body, options).pipe(catchError(this.formatErrors));
  }

  put<T>(path: string, body: unknown = {}, options: ApiOptions = {}): Observable<T> {
    return this.http.put<T>(this.url(path), body, options).pipe(catchError(this.formatErrors));
  }

  /** Partial update: only the fields sent change (e.g. PATCH /roles/{id}). */
  patch<T>(path: string, body: unknown = {}, options: ApiOptions = {}): Observable<T> {
    return this.http.patch<T>(this.url(path), body, options).pipe(catchError(this.formatErrors));
  }

  delete<T>(path: string, options: ApiOptions = {}): Observable<T> {
    return this.http.delete<T>(this.url(path), options).pipe(catchError(this.formatErrors));
  }

  /**
   * Rethrows the response body (an ApiProblem for API errors, see toApiProblem), or a generic
   * message when there is none: a network failure, or an error that isn't an HTTP response.
   */
  private formatErrors(error: unknown): Observable<never> {
    // eslint-disable-next-line no-console -- LOG-01 front end (stage B6) replaces this with the app's logger.
    console.error('API Error Occurred:', error);
    const body: unknown = error instanceof HttpErrorResponse ? error.error : undefined;
    return throwError(() => body ?? { message: 'A network error occurred.' });
  }
}
