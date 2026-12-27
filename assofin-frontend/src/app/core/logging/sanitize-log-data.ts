import { HttpErrorResponse } from '@angular/common/http';

/** Keys whose values never reach a log, at any depth: credentials and session secrets. */
export const SENSITIVE_KEY = /password|token|secret|authorization|cookie/i;

const MAX_DEPTH = 5;
const MAX_STRING = 1000;
/** A stack is what makes an uncaught error fixable: it gets more room. */
const MAX_STACK = 4000;
const REMOVED = '[removed]';

/**
 * A copy of `data` that is safe to log: sensitive keys removed (not masked: even their length says
 * something), long strings cut, cycles and deep nesting stopped. An Error keeps its name, message
 * and stack; an HttpErrorResponse only its status and URL, never the body it carries.
 */
export function sanitizeLogData(data: Record<string, unknown>): Record<string, unknown> {
  return sanitizeObject(data, 0, new WeakSet());
}

function cut(value: string, max: number): string {
  return value.length > max ? `${value.slice(0, max)}…` : value;
}

function sanitize(value: unknown, depth: number, seen: WeakSet<object>): unknown {
  if (typeof value === 'string') {
    return cut(value, MAX_STRING);
  }
  if (typeof value === 'function' || typeof value === 'symbol') {
    return undefined;
  }
  if (typeof value === 'bigint') {
    return value.toString();
  }
  if (value === null || typeof value !== 'object') {
    return value;
  }
  if (value instanceof Date) {
    return value.toISOString();
  }
  if (value instanceof HttpErrorResponse) {
    return { status: value.status, url: value.url?.split(/[?#]/)[0] ?? null };
  }
  if (seen.has(value)) {
    return '[circular]';
  }
  if (depth >= MAX_DEPTH) {
    return '[too deep]';
  }
  seen.add(value);
  if (value instanceof Error) {
    return {
      name: value.name,
      message: sanitize(value.message, depth + 1, seen),
      stack: value.stack === undefined ? undefined : cut(value.stack, MAX_STACK),
    };
  }
  if (Array.isArray(value)) {
    return value.map((item) => sanitize(item, depth + 1, seen));
  }
  return sanitizeObject(value as Record<string, unknown>, depth, seen);
}

function sanitizeObject(
  value: Record<string, unknown>,
  depth: number,
  seen: WeakSet<object>,
): Record<string, unknown> {
  seen.add(value);
  const clean: Record<string, unknown> = {};
  for (const [key, item] of Object.entries(value)) {
    if (SENSITIVE_KEY.test(key)) {
      clean[key] = REMOVED;
      continue;
    }
    const safe = sanitize(item, depth + 1, seen);
    if (safe !== undefined) {
      clean[key] = safe;
    }
  }
  return clean;
}
