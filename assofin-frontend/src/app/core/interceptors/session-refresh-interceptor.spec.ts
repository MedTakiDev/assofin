import { TestBed } from '@angular/core/testing';
import {
  HttpTestingController,
  provideHttpClientTesting,
  TestRequest,
} from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { APP_CONFIG } from '@core/config/app.config';
import { ApiService } from '@core/services/api.service';
import { NotificationService } from '@core/services/notification.service';
import { TEST_APP_CONFIG } from '../../../testing/test-providers';
import { provideTestI18n } from '../../../testing/i18n';
import { ADMIN_PROFILE, problemBody } from '../../../testing/auth-fixtures';
import { provideApiHttpClient, XSRF_COOKIE, XSRF_HEADER } from './api-interceptors';
import { SESSION_REFRESH_SETTLE_MS } from './session-refresh-interceptor';

const ROLES = '/api/v1/roles';
const REFRESH = '/api/v1/auth/refresh';
const ME = '/api/v1/users/me';

/** AUTH-01, front end: renew an expired session silently, retry once, never loop. */
describe('sessionRefreshInterceptor (AUTH-01)', () => {
  let api: ApiService;
  let auth: AuthService;
  let http: HttpTestingController;
  const show = vi.fn();

  const fail = (
    request: TestRequest,
    status: number,
    code: string,
    headers?: Record<string, string>,
  ) => request.flush(problemBody(status, code), { status, statusText: code, headers });
  const expired = (request: TestRequest) => fail(request, 401, 'AUTHENTICATION_REQUIRED');

  /** Lets the refresh, the 0 ms settle timer and the retry run. */
  const settle = () => new Promise((resolve) => setTimeout(resolve, 0));

  async function signIn(): Promise<void> {
    const session = firstValueFrom(auth.checkSession());
    http.expectOne(ME).flush(ADMIN_PROFILE);
    await session;
  }

  beforeEach(() => {
    show.mockClear();
    TestBed.configureTestingModule({
      providers: [
        provideApiHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: APP_CONFIG, useValue: TEST_APP_CONFIG },
        provideTestI18n(),
        { provide: NotificationService, useValue: { show } },
        { provide: SESSION_REFRESH_SETTLE_MS, useValue: 0 },
      ],
    });
    api = TestBed.inject(ApiService);
    auth = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    document.cookie = `${XSRF_COOKIE}=; path=/; expires=Thu, 01 Jan 1970 00:00:00 GMT`;
  });

  it('an expired session is renewed and the call retried: the caller only sees the data', async () => {
    await signIn();
    const result = firstValueFrom(api.get('roles'));

    expired(http.expectOne(ROLES));
    http
      .expectOne({ method: 'POST', url: REFRESH })
      .flush(null, { status: 204, statusText: 'No Content' });
    await settle();
    http.expectOne(ROLES).flush({ content: [] });

    await expect(result).resolves.toEqual({ content: [] });
    expect(auth.isAuthenticated()).toBe(true);
    expect(show).not.toHaveBeenCalled();
  });

  it('calls that fail together share one refresh, then each is retried', async () => {
    await signIn();
    const results = [api.get('roles'), api.get('users/me'), api.get('roles/1')].map((call) =>
      firstValueFrom(call),
    );

    for (const request of http.match(() => true)) {
      expired(request);
    }
    http.expectOne(REFRESH).flush(null, { status: 204, statusText: 'No Content' }); // one, or this fails
    await settle();
    http.expectOne(ROLES).flush({ content: [] });
    http.expectOne(ME).flush(ADMIN_PROFILE);
    http.expectOne('/api/v1/roles/1').flush({ id: 1 });

    await expect(Promise.all(results)).resolves.toHaveLength(3);
  });

  it('a POST is retried with its body and the CSRF header (a 401 means nothing ran)', async () => {
    document.cookie = `${XSRF_COOKIE}=token-1; path=/`;
    await signIn();
    const result = firstValueFrom(api.post('roles', { name: 'TREASURER' }));

    expired(http.expectOne(ROLES));
    http.expectOne(REFRESH).flush(null, { status: 204, statusText: 'No Content' });
    await settle();
    const retry = http.expectOne(ROLES);
    expect(retry.request.body).toEqual({ name: 'TREASURER' });
    expect(retry.request.headers.get(XSRF_HEADER)).toBe('token-1');
    retry.flush({ id: 7 }, { status: 201, statusText: 'Created' });

    await expect(result).resolves.toEqual({ id: 7 });
  });

  it('refresh 401: the session is over, cleared once, the caller gets its own 401', async () => {
    await signIn();
    const result = firstValueFrom(api.get('roles')).catch((e: unknown) => e);

    expired(http.expectOne(ROLES));
    fail(http.expectOne(REFRESH), 401, 'SESSION_EXPIRED');

    expect(await result).toMatchObject({ status: 401, code: 'AUTHENTICATION_REQUIRED' });
    expect(auth.isAuthenticated()).toBe(false);
    expect(show).toHaveBeenCalledTimes(1);
    expect(show).toHaveBeenCalledWith(
      expect.objectContaining({ summary: 'Your session has expired. Please sign in again.' }),
    );
  });

  it('refresh 503: "try later", not a sign-out', async () => {
    await signIn();
    const result = firstValueFrom(api.get('roles')).catch((e: unknown) => e);

    expired(http.expectOne(ROLES));
    fail(http.expectOne(REFRESH), 503, 'SESSION_STORE_UNAVAILABLE');

    expect(await result).toMatchObject({ status: 503, code: 'SESSION_STORE_UNAVAILABLE' });
    expect(auth.isAuthenticated()).toBe(true);
    expect(show).toHaveBeenCalledWith(
      expect.objectContaining({
        summary: 'Something went wrong on our side. Please try again later.',
      }),
    );
  });

  it('refresh 429: not a sign-out, and the wait is kept', async () => {
    await signIn();
    const result = firstValueFrom(api.get('roles')).catch((e: unknown) => e);

    expired(http.expectOne(ROLES));
    fail(http.expectOne(REFRESH), 429, 'TOO_MANY_ATTEMPTS', { 'Retry-After': '120' });

    expect(await result).toMatchObject({ status: 429, retryAfterSeconds: 120 });
    expect(auth.isAuthenticated()).toBe(true);
    expect(show).toHaveBeenCalledWith(
      expect.objectContaining({
        summary: 'Too many attempts. Please wait 2 minutes and try again.',
      }),
    );
  });

  it('never loops: a retried call that gets 401 again is not refreshed again', async () => {
    await signIn();
    const result = firstValueFrom(api.get('roles')).catch((e: unknown) => e);

    expired(http.expectOne(ROLES));
    http.expectOne(REFRESH).flush(null, { status: 204, statusText: 'No Content' });
    await settle();
    expired(http.expectOne(ROLES));

    expect(await result).toMatchObject({ status: 401 });
    http.expectNone(REFRESH);
    expect(auth.isAuthenticated()).toBe(false);
  });

  it.each([
    ['auth/login', { email: 'a@b.c', password: 'x' }],
    ['auth/logout', {}],
  ])('a 401 from %s is never refreshed', async (path, body) => {
    const result = firstValueFrom(api.post(path, body)).catch((e: unknown) => e);
    expired(http.expectOne(`/api/v1/${path}`));
    expect(await result).toMatchObject({ status: 401 });
    http.expectNone(REFRESH);
  });

  it('other errors are not retried (a 500 may have done something)', async () => {
    await signIn();
    const result = firstValueFrom(api.post('roles', { name: 'X' })).catch((e: unknown) => e);
    fail(http.expectOne(ROLES), 500, 'SERVER_ERROR');
    expect(await result).toMatchObject({ status: 500 });
    http.expectNone(REFRESH);
  });

  it('reopening the app after the access cookie expired keeps the user signed in', async () => {
    const session = firstValueFrom(auth.checkSession());

    expired(http.expectOne(ME));
    http.expectOne(REFRESH).flush(null, { status: 204, statusText: 'No Content' });
    await settle();
    http.expectOne(ME).flush(ADMIN_PROFILE);

    expect(await session).toEqual(ADMIN_PROFILE);
    expect(auth.isAuthenticated()).toBe(true);
  });
});
