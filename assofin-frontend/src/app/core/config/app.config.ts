import { InjectionToken, isDevMode } from '@angular/core';
import { isLogThreshold, LOG_THRESHOLDS, LogThreshold } from '@core/logging/log-level';

export interface AppConfig {
  /** Where every API call goes: the origin (or nothing, for the same origin) plus API_PATH. */
  apiUrl: string;
  /** Milliseconds before an API call is abandoned (timeoutInterceptor). */
  timeout: number;
  /** PrimeNG licence key. Public: it is in the JavaScript sent to the browser. */
  primeNgKey: string;
  /** The least severe level logged, or 'off' (LOG-01). */
  logLevel: LogThreshold;
}

/**
 * The API's path, the back end's context path (`server.servlet.context-path`). The only place the
 * front end spells it.
 */
export const API_PATH = '/api/v1';

const DEFAULT_TIMEOUT_MS = 30_000;

/** The raw NG_APP_* values, as `@ngx-env/builder` provides them (undefined when not set). */
export interface AppEnvironment {
  apiBaseUrl?: string;
  apiTimeout?: string;
  primeNgKey?: string;
  logLevel?: string;
}

/**
 * Builds and checks the configuration. A wrong value stops the start with a message naming the
 * variable, instead of failing later on the first request.
 *
 * - `NG_APP_API_BASE_URL` empty: the API is on the same origin as the app (the dev-server proxy,
 *   or the reverse proxy in production). Otherwise an origin such as `https://api.example.org`,
 *   without a path: the app adds API_PATH.
 * - `NG_APP_API_TIMEOUT` empty: 30 seconds. Otherwise a whole number of milliseconds.
 * - `NG_APP_LOG_LEVEL` empty: `debug` in development, `warn` in a production build. Otherwise
 *   `debug`, `info`, `warn`, `error` or `off`.
 */
export function buildAppConfig(env: AppEnvironment, devMode: boolean = isDevMode()): AppConfig {
  return {
    apiUrl: apiOrigin(env.apiBaseUrl?.trim() ?? '') + API_PATH,
    timeout: timeoutMs(env.apiTimeout?.trim() ?? ''),
    primeNgKey: env.primeNgKey?.trim() ?? '',
    logLevel: logThreshold(env.logLevel?.trim().toLowerCase() ?? '', devMode),
  };
}

function logThreshold(value: string, devMode: boolean): LogThreshold {
  if (value === '') {
    return devMode ? 'debug' : 'warn';
  }
  if (!isLogThreshold(value)) {
    throw new Error(
      `NG_APP_LOG_LEVEL must be one of ${LOG_THRESHOLDS.join(', ')}. Got "${value}".`,
    );
  }
  return value;
}

function apiOrigin(value: string): string {
  if (value === '') {
    return '';
  }
  const invalid = new Error(
    `NG_APP_API_BASE_URL must be empty (the API on the same origin) or an origin such as ` +
      `https://api.example.org, without a path (the app adds ${API_PATH}). Got "${value}".`,
  );
  let url: URL;
  try {
    url = new URL(value);
  } catch {
    throw invalid;
  }
  const onlyAnOrigin = url.pathname.replace(/\/+$/, '') === '' && !url.search && !url.hash;
  if (!['http:', 'https:'].includes(url.protocol) || !onlyAnOrigin) {
    throw invalid;
  }
  return url.origin;
}

function timeoutMs(value: string): number {
  if (value === '') {
    return DEFAULT_TIMEOUT_MS;
  }
  const ms = Number(value);
  if (!Number.isInteger(ms) || ms <= 0) {
    throw new Error(
      `NG_APP_API_TIMEOUT must be a whole number of milliseconds, e.g. 30000. Got "${value}".`,
    );
  }
  return ms;
}

/**
 * The configuration, provided in app.config.ts (the only place that reads the environment, so tests
 * that import this file don't depend on a developer's .env).
 */
export const APP_CONFIG = new InjectionToken<AppConfig>('app.config');

/** Whether a request goes to the API (and not, say, to a static asset or another site). */
export function isApiRequest(url: string, config: AppConfig): boolean {
  return url === config.apiUrl || url.startsWith(config.apiUrl + '/');
}
