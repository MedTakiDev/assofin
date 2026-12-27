import { HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { SKIP_GLOBAL_ERROR } from '@core/errors/skip-global-error';
import { provideTestApp } from '../../../../testing/test-providers';
import { AuthRepository } from './auth.repository';

/** TST-01: each session call, its URL, method and body, and who handles its errors. */
describe('AuthRepository', () => {
  let repository: AuthRepository;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: provideTestApp() });
    repository = TestBed.inject(AuthRepository);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('getSession: GET /users/me, errors handled globally (a 401 ends the session)', async () => {
    const result = firstValueFrom(repository.getSession());
    const request = http.expectOne('/api/v1/users/me');
    expect(request.request.method).toBe('GET');
    expect(request.request.context.get(SKIP_GLOBAL_ERROR)).toBe(false);
    request.flush({ id: 1 });
    expect(await result).toEqual({ id: 1 });
  });

  it('login: POST /auth/login with the credentials; the page shows its own errors', () => {
    void firstValueFrom(repository.login({ email: 'a@example.org', password: 'p' }));
    const request = http.expectOne('/api/v1/auth/login');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ email: 'a@example.org', password: 'p' });
    expect(request.request.context.get(SKIP_GLOBAL_ERROR)).toBe(true);
    request.flush({});
  });

  it('refresh: POST /auth/refresh with an empty body; the refresh interceptor decides on errors', () => {
    void firstValueFrom(repository.refresh());
    const request = http.expectOne('/api/v1/auth/refresh');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({});
    expect(request.request.context.get(SKIP_GLOBAL_ERROR)).toBe(true);
    request.flush(null, { status: 204, statusText: 'No Content' });
  });

  it('logout: POST /auth/logout, errors handled globally', () => {
    void firstValueFrom(repository.logout());
    const request = http.expectOne('/api/v1/auth/logout');
    expect(request.request.method).toBe('POST');
    expect(request.request.context.get(SKIP_GLOBAL_ERROR)).toBe(false);
    request.flush(null);
  });
});
