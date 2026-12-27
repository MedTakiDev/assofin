/** The levels, least severe first. A logger set to one level drops the levels before it. */
export const LOG_LEVELS = ['debug', 'info', 'warn', 'error'] as const;
export type LogLevel = (typeof LOG_LEVELS)[number];

/** A minimum level, or 'off': nothing logged at all. */
export type LogThreshold = LogLevel | 'off';
export const LOG_THRESHOLDS: readonly LogThreshold[] = [...LOG_LEVELS, 'off'];

export function isLogThreshold(value: string): value is LogThreshold {
  return (LOG_THRESHOLDS as readonly string[]).includes(value);
}

/** Whether an entry at `level` passes a logger set to `threshold`. */
export function passes(level: LogLevel, threshold: LogThreshold): boolean {
  return threshold !== 'off' && LOG_LEVELS.indexOf(level) >= LOG_LEVELS.indexOf(threshold);
}
