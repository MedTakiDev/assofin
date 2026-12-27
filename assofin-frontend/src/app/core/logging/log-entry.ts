import { LogLevel } from './log-level';

/** One log entry, as every sink receives it. */
export interface LogEntry {
  level: LogLevel;
  message: string;
  /** Where it comes from: 'http', 'app', a feature's name... */
  context: string;
  /** ISO 8601, in UTC. */
  timestamp: string;
  /** The X-Request-Id of the API call concerned: the back end's log lines for it carry the same. */
  requestId?: string;
  /** Extra fields, already cleaned by sanitizeLogData. */
  data?: Record<string, unknown>;
}
