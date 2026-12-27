import { TestBed } from '@angular/core/testing';
import { HttpClient, HttpContext, HttpErrorResponse } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom, throwError } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { APP_CONFIG } from '@core/config/app.config';
import { SKIP_GLOBAL_ERROR } from '@core/errors/skip-global-error';
import { ApiProblem, NETWORK_ERROR, UNKNOWN_ERROR } from '@core/models/api-problem';
import { LogEntry } from '@core/logging/log-entry';
import { LOG_SINKS } from '@core/logging/log-sink';
import { NotificationService } from '@core/services/notification.service';
import { provideApiHttpClient } from './api-interceptors';
import { provideTestI18n } from '../../../testing/i18n';

/** FE-03: one error shape for callers, and a toast only where no screen can help. */
describe('errorInterceptor (FE-03)', () => {
  const show = vi.fn();
  const clearSession = vi.fn();
  let signedIn = false;
  let logged: LogEntry[];
  let client: HttpClient;
  let http: HttpTestingController;

  const problem = (status: number, code: string, extra: Partial<ApiProblem> = {}): ApiProblem => ({
    type: 'about:blank',
    title: 'title for developers',
    status,
    detail: `detail of ${code}`,
    code,
    timestamp: '2026-12-26T12:00:00Z',
    requestId: 'req-123',
    ...extra,
  });

  /** A GET /api/v1/roles that fails with `body` and `status`; resolves to what the caller gets. */
  async function failWith(
    status: number,
    body: object | string,
    context?: HttpContext,
    headers?: Record<string, string>,
  ): Promise<unknown> {
    const result = firstValueFrom(client.get('/api/v1/roles', { context }));
    http
      .expectOne('/api/v1/roles')
      .flush(body, { status, statusText: `status ${status}`, headers });
    return result.catch((error: unknown) => error);
  }

  beforeEach(() => {
    show.mockClear();
    clearSession.mockClear();
    signedIn = false;
    logged = [];
    TestBed.configureTestingModule({
      providers: [
        provideApiHttpClient(),
        provideHttpClientTesting(),
        { provide: APP_CONFIG, useValue: { apiUrl: '/api/v1', timeout: 5000, primeNgKey: '' } },
        { provide: NotificationService, useValue: { show } },
        provideTestI18n(),
        { provide: LOG_SINKS, useValue: { write: (e: LogEntry) => logged.push(e) }, multi: true },
        {
          provide: AuthService,
          useValue: {
            clearSession,
            isAuthenticated: () => signedIn,
            // AUTH-01 tries a refresh on every 401; here it always answers "session over", so
            // these tests see the error interceptor's own handling.
            refreshSession: () => throwError(() => ({ status: 401, code: 'SESSION_EXPIRED' })),
          },
        },
      ],
    });
    client = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  describe('what the caller gets', () => {
    it('the API problem itself, never an HttpErrorResponse', async () => {
      const error = await failWith(404, problem(404, 'ENTITY_NOT_FOUND'));
      expect(error).not.toBeInstanceOf(HttpErrorResponse);
      expect(error).toMatchObject({ status: 404, code: 'ENTITY_NOT_FOUND' });
    });

    it('NETWORK_ERROR with status 0 when there is no answer', async () => {
      const result = firstValueFrom(client.get('/api/v1/roles')).catch((e: unknown) => e);
      http.expectOne('/api/v1/roles').error(new ProgressEvent('error'));
      expect(await result).toMatchObject({ status: 0, code: NETWORK_ERROR });
    });

    it('UNKNOWN_ERROR, status kept, for a body that is not Problem Details', async () => {
      const error = await failWith(502, '<html>Bad Gateway</html>');
      expect(error).toMatchObject({ status: 502, code: UNKNOWN_ERROR });
    });

    it('the Retry-After seconds of a 429', async () => {
      const error = await failWith(429, problem(429, 'TOO_MANY_ATTEMPTS'), undefined, {
        'Retry-After': '300',
      });
      expect(error).toMatchObject({ code: 'TOO_MANY_ATTEMPTS', retryAfterSeconds: 300 });
    });
  });

  describe('global toasts', () => {
    it.each([
      [0, NETWORK_ERROR, 'Cannot reach the server. Check your internet connection.'],
      [403, 'ACCESS_DENIED', 'You do not have permission to do this.'],
      [403, 'CSRF_TOKEN_INVALID', 'This page is out of date. Reload it and try again.'],
      [429, 'TOO_MANY_ATTEMPTS', 'Too many attempts. Please wait a few minutes and try again.'],
      [500, 'SERVER_ERROR', 'Something went wrong on our side. Please try again later.'],
      [
        503,
        'SESSION_STORE_UNAVAILABLE',
        'Something went wrong on our side. Please try again later.',
      ],
    ])('%i %s: one toast, "%s"', async (status, code, summary) => {
      if (status === 0) {
        const result = firstValueFrom(client.get('/api/v1/roles')).catch((e: unknown) => e);
        http.expectOne('/api/v1/roles').error(new ProgressEvent('error'));
        await result;
      } else {
        await failWith(status, problem(status, code));
      }
      expect(show).toHaveBeenCalledTimes(1);
      expect(show).toHaveBeenCalledWith(expect.objectContaining({ summary }));
    });

    it('5xx: the toast quotes the request id for support', async () => {
      await failWith(500, problem(500, 'SERVER_ERROR'));
      expect(show).toHaveBeenCalledWith(expect.objectContaining({ detail: 'Reference: req-123' }));
    });

    it('never shows the API title, which is for developers', async () => {
      await failWith(403, problem(403, 'ACCESS_DENIED'));
      expect(JSON.stringify(show.mock.calls)).not.toContain('title for developers');
    });

    it.each([
      [400, 'VALIDATION_FAILED'],
      [404, 'ENTITY_NOT_FOUND'],
      [409, 'PROTECTED_RESOURCE'],
      [422, 'UNPROCESSABLE'],
    ])('%i %s: no toast, the caller shows it', async (status, code) => {
      const error = await failWith(status, problem(status, code));
      expect(show).not.toHaveBeenCalled();
      expect(error).toMatchObject({ status, code });
    });
  });

  describe('401', () => {
    it('clears the session and says it expired, when someone was signed in', async () => {
      signedIn = true;
      await failWith(401, problem(401, 'AUTHENTICATION_REQUIRED'));
      expect(clearSession).toHaveBeenCalledTimes(1);
      expect(show).toHaveBeenCalledWith(
        expect.objectContaining({ summary: 'Your session has expired. Please sign in again.' }),
      );
    });

    it('clears the session silently on an anonymous visit (nobody was signed in)', async () => {
      await failWith(401, problem(401, 'AUTHENTICATION_REQUIRED'));
      expect(clearSession).toHaveBeenCalledTimes(1);
      expect(show).not.toHaveBeenCalled();
    });
  });

  describe('SKIP_GLOBAL_ERROR', () => {
    const skip = () => new HttpContext().set(SKIP_GLOBAL_ERROR, true);

    it('a 401 neither clears the session nor shows a toast (a wrong password at login)', async () => {
      signedIn = true;
      const error = await failWith(401, problem(401, 'BAD_CREDENTIALS'), skip());
      expect(clearSession).not.toHaveBeenCalled();
      expect(show).not.toHaveBeenCalled();
      expect(error).toMatchObject({ code: 'BAD_CREDENTIALS' });
    });

    it('a 5xx shows no toast either, and still reaches the caller', async () => {
      const error = await failWith(500, problem(500, 'SERVER_ERROR'), skip());
      expect(show).not.toHaveBeenCalled();
      expect(error).toMatchObject({ status: 500 });
    });
  });

  it('leaves requests that are not for the API alone', async () => {
    const result = firstValueFrom(client.get('/img/missing.png')).catch((e: unknown) => e);
    http.expectOne('/img/missing.png').flush('', { status: 404, statusText: 'Not Found' });
    expect(await result).toBeInstanceOf(HttpErrorResponse);
    expect(show).not.toHaveBeenCalled();
  });
  describe('one log line per failure (LOG-01)', () => {
    it('a 5xx: error, with method, path, status, code and request id; never the body', async () => {
      await failWith(500, problem(500, 'SERVER_ERROR', { detail: 'secret stack detail' }));
      expect(logged).toEqual([
        expect.objectContaining({
          level: 'error',
          context: 'http',
          message: 'API call failed',
          requestId: 'req-123',
          data: { method: 'GET', path: '/api/v1/roles', status: 500, code: 'SERVER_ERROR' },
        }),
      ]);
      expect(JSON.stringify(logged)).not.toContain('secret stack detail');
    });

    it('the path without its query: it may hold what the user searched for', async () => {
      const result = firstValueFrom(client.get('/api/v1/users?email=amina@example.org'));
      http
        .expectOne('/api/v1/users?email=amina@example.org')
        .flush(problem(400, 'VALIDATION_FAILED'), { status: 400, statusText: 'Bad Request' });
      await result.catch(() => undefined);
      expect(logged[0]?.data).toMatchObject({ path: '/api/v1/users' });
      expect(JSON.stringify(logged)).not.toContain('amina');
    });

    it.each([
      [0, 'error'],
      [503, 'error'],
      [404, 'warn'],
      [408, 'warn'],
      [429, 'warn'],
      [401, 'info'],
    ])('status %i: %s', async (status, level) => {
      if (status === 0) {
        const result = firstValueFrom(client.get('/api/v1/roles')).catch(() => undefined);
        http.expectOne('/api/v1/roles').error(new ProgressEvent('error'));
        await result;
      } else {
        await failWith(status, problem(status, 'SOME_CODE'));
      }
      expect(logged.map((e) => e.level)).toEqual([level]);
    });

    it('the request id: from the body, else the response header, else the one sent', async () => {
      await failWith(502, '<html>Bad Gateway</html>', undefined, {
        'X-Request-Id': 'from-header-1',
      });
      expect(logged[0]?.requestId).toBe('from-header-1');

      const result = firstValueFrom(client.get('/api/v1/roles')).catch(() => undefined);
      const sent = http.expectOne('/api/v1/roles');
      sent.flush('<html>Bad Gateway</html>', { status: 502, statusText: 'Bad Gateway' });
      await result;
      expect(logged[1]?.requestId).toBe(sent.request.headers.get('X-Request-Id'));
      expect(logged[1]?.requestId).toMatch(/^[A-Za-z0-9-]{8,64}$/);
    });

    it('logged even with SKIP_GLOBAL_ERROR: the caller shows it, the log still has it', async () => {
      await failWith(
        500,
        problem(500, 'SERVER_ERROR'),
        new HttpContext().set(SKIP_GLOBAL_ERROR, true),
      );
      expect(show).not.toHaveBeenCalled();
      expect(logged).toHaveLength(1);
    });
  });
});
