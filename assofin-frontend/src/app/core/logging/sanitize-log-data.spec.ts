import { HttpErrorResponse } from '@angular/common/http';
import { sanitizeLogData } from './sanitize-log-data';

/** LOG-01: what may reach a log. */
describe('sanitizeLogData', () => {
  it('removes credentials and session secrets, at any depth, whatever the case', () => {
    const clean = sanitizeLogData({
      email: 'kept@example.org',
      password: 'hunter2',
      form: { newPassword: 'x', confirm: { accessToken: 'y', refresh_token: 'z' } },
      headers: { Authorization: 'Bearer a', Cookie: 'b', 'X-XSRF-TOKEN': 'c' },
      list: [{ clientSecret: 'd', name: 'n' }],
    });
    expect(clean).toEqual({
      email: 'kept@example.org',
      password: '[removed]',
      form: {
        newPassword: '[removed]',
        confirm: { accessToken: '[removed]', refresh_token: '[removed]' },
      },
      headers: { Authorization: '[removed]', Cookie: '[removed]', 'X-XSRF-TOKEN': '[removed]' },
      list: [{ clientSecret: '[removed]', name: 'n' }],
    });
    expect(JSON.stringify(clean)).not.toMatch(/hunter2|Bearer|"[xyzbcd]"/);
  });

  it('an Error: name, message and stack, which a plain copy would lose', () => {
    const error = new TypeError('boom');
    expect(sanitizeLogData({ error })).toEqual({
      error: {
        name: 'TypeError',
        message: 'boom',
        stack: error.stack!.slice(0, 4000) + (error.stack!.length > 4000 ? '…' : ''),
      },
    });
    expect((sanitizeLogData({ error })['error'] as { stack: string }).stack).toContain('boom');
  });

  it('an HttpErrorResponse: status and path only, never the body it carries', () => {
    const response = new HttpErrorResponse({
      status: 400,
      url: '/api/v1/auth/login?x=1',
      error: { password: 'p', note: 'body text' },
    });
    expect(sanitizeLogData({ response })).toEqual({
      response: { status: 400, url: '/api/v1/auth/login' },
    });
  });

  it('stops cycles and deep nesting, cuts long strings, drops functions', () => {
    const cycle: Record<string, unknown> = { name: 'a' };
    cycle['self'] = cycle;
    const deep = { a: { b: { c: { d: { e: { f: 'too far' } } } } } };
    const clean = sanitizeLogData({
      cycle,
      deep,
      long: 'x'.repeat(5000),
      fn: () => 1,
      when: new Date(0),
    });
    expect(clean['cycle']).toEqual({ name: 'a', self: '[circular]' });
    expect(JSON.stringify(clean['deep'])).toContain('[too deep]');
    expect((clean['long'] as string).length).toBe(1001);
    expect('fn' in clean).toBe(false);
    expect(clean['when']).toBe('1970-01-01T00:00:00.000Z');
  });

  it('never changes what it was given', () => {
    const data = { password: 'p', nested: { token: 't' } };
    sanitizeLogData(data);
    expect(data).toEqual({ password: 'p', nested: { token: 't' } });
  });
});
