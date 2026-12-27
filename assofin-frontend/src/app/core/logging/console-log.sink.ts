/* eslint-disable no-console -- the console sink: the one place allowed to write to the console (LOG-01). */
import { Injectable } from '@angular/core';
import { LogEntry } from './log-entry';
import { LogSink } from './log-sink';

/** Writes entries to the browser console, at the console method of their level. */
@Injectable({ providedIn: 'root' })
export class ConsoleLogSink implements LogSink {
  write(entry: LogEntry): void {
    const reference = entry.requestId ? ` (request ${entry.requestId})` : '';
    const line = `[${entry.context}] ${entry.message}${reference}`;
    const args: unknown[] = entry.data ? [line, entry.data] : [line];
    switch (entry.level) {
      case 'debug':
        console.debug(...args);
        break;
      case 'info':
        console.info(...args);
        break;
      case 'warn':
        console.warn(...args);
        break;
      case 'error':
        console.error(...args);
        break;
    }
  }
}
