import { ErrorHandler, Provider } from '@angular/core';
import { ConsoleLogSink } from './console-log.sink';
import { GlobalErrorHandler } from './global-error-handler';
import { LogThreshold } from './log-level';
import { LOG_SINKS } from './log-sink';
import { LOG_THRESHOLD } from './logger.service';

/** Logging as the app uses it (LOG-01): the level, the console, and the global error handler. */
export function provideLogging(threshold: LogThreshold): Provider[] {
  return [
    { provide: LOG_THRESHOLD, useValue: threshold },
    { provide: LOG_SINKS, useExisting: ConsoleLogSink, multi: true },
    { provide: ErrorHandler, useClass: GlobalErrorHandler },
  ];
}
