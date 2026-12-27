import { InjectionToken } from '@angular/core';
import { LogEntry } from './log-entry';

/** Where entries go. Must never throw; the logger guards against it anyway. */
export interface LogSink {
  write(entry: LogEntry): void;
}

/**
 * The sinks, a multi token: provideLogging() adds the console. A remote sink (Sentry, or a future
 * POST /client-logs) is one more `{ provide: LOG_SINKS, useClass: ..., multi: true }`, and no call
 * site changes. Without any (most specs), entries go nowhere.
 */
export const LOG_SINKS = new InjectionToken<readonly LogSink[]>('LOG_SINKS');
