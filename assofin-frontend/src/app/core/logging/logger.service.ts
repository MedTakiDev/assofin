import { inject, Injectable, InjectionToken } from '@angular/core';
import { LogEntry } from './log-entry';
import { LogLevel, LogThreshold, passes } from './log-level';
import { LOG_SINKS } from './log-sink';
import { sanitizeLogData } from './sanitize-log-data';

/** The minimum level, from NG_APP_LOG_LEVEL (provideLogging). Without it: everything. */
export const LOG_THRESHOLD = new InjectionToken<LogThreshold>('LOG_THRESHOLD', {
  providedIn: 'root',
  factory: () => 'debug',
});

export interface LogDetails {
  /** Where it comes from; 'app' if not given. */
  context?: string;
  requestId?: string;
  /** Extra fields. Cleaned before any sink sees them: no password, token, cookie... */
  data?: Record<string, unknown>;
}

/**
 * The app's only way to log (LOG-01): `console.*` is forbidden by ESLint everywhere else.
 * Never log form values, credentials or response bodies; pass the few fields that help.
 *
 * - error: uncaught errors, failed API calls with no answer or a 5xx;
 * - warn: other failed API calls the user may report;
 * - info: expected events worth a line (a session that ended);
 * - debug: development diagnostics. In production, only warn and error by default.
 */
@Injectable({ providedIn: 'root' })
export class LoggerService {
  private readonly threshold = inject(LOG_THRESHOLD);
  private readonly sinks = inject(LOG_SINKS, { optional: true }) ?? [];

  debug(message: string, details?: LogDetails): void {
    this.log('debug', message, details);
  }

  info(message: string, details?: LogDetails): void {
    this.log('info', message, details);
  }

  warn(message: string, details?: LogDetails): void {
    this.log('warn', message, details);
  }

  error(message: string, details?: LogDetails): void {
    this.log('error', message, details);
  }

  private log(level: LogLevel, message: string, details: LogDetails = {}): void {
    if (!passes(level, this.threshold) || this.sinks.length === 0) {
      return;
    }
    const entry: LogEntry = {
      level,
      message,
      context: details.context ?? 'app',
      timestamp: new Date().toISOString(),
      ...(details.requestId ? { requestId: details.requestId } : {}),
      ...(details.data ? { data: sanitizeLogData(details.data) } : {}),
    };
    for (const sink of this.sinks) {
      try {
        sink.write(entry);
      } catch {
        // A broken sink must not break the app, nor the other sinks. Nowhere left to report it.
      }
    }
  }
}
