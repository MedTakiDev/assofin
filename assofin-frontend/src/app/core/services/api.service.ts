import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpContext, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { APP_CONFIG } from '@core/config/app.config';

/**
 * Cookies are added by credentialsInterceptor, the timeout by timeoutInterceptor (FE-06). Errors
 * reach the caller as an ApiProblem, made by errorInterceptor (FE-03); `context` can carry
 * SKIP_GLOBAL_ERROR.
 */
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
    return this.http.get<T>(this.url(path), options);
  }

  post<T>(path: string, body: unknown = {}, options: ApiOptions = {}): Observable<T> {
    return this.http.post<T>(this.url(path), body, options);
  }

  put<T>(path: string, body: unknown = {}, options: ApiOptions = {}): Observable<T> {
    return this.http.put<T>(this.url(path), body, options);
  }

  /** Partial update: only the fields sent change (e.g. PATCH /roles/{id}). */
  patch<T>(path: string, body: unknown = {}, options: ApiOptions = {}): Observable<T> {
    return this.http.patch<T>(this.url(path), body, options);
  }

  delete<T>(path: string, options: ApiOptions = {}): Observable<T> {
    return this.http.delete<T>(this.url(path), options);
  }
}
