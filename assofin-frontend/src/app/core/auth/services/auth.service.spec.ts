import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { APP_CONFIG } from '@core/config/app.config';
import { provideApiHttpClient } from '@core/interceptors/api-interceptors';
import { TEST_APP_CONFIG } from '../../../../testing/test-providers';
import { provideTestI18n } from '../../../../testing/i18n';
import { ADMIN_PROFILE, mockNotifications, problemBody } from '../../../../testing/auth-fixtures';
import { AuthService } from './auth.service';

const ME = '/api/v1/users/me';
const LOGIN = '/api/v1/auth/login';
const LOGOUT = '/api/v1/auth/logout';
const REFRESH = '/api/v1/auth/refresh';

/** FE-01: the session state machine, through the app's real HTTP setup. */
describe('AuthService (FE-01)', () => {
  let auth: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideApiHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: APP_CONFIG, useValue: TEST_APP_CONFIG },
        provideTestI18n(),
        mockNotifications(),
      ],
    });
    auth = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  describe('login()', () => {
    it('signs in, loads the profile, and only then emits it', async () => {
      const result = firstValueFrom(auth.login({ email: 'a@b.c', password: 'secret' }));
      http.expectOne(LOGIN).flush({ message: 'Login successful' });
      expect(auth.isAuthenticated()).toBe(false); // not before the profile is known

      http.expectOne(ME).flush(ADMIN_PROFILE);

      await expect(result).resolves.toEqual(ADMIN_PROFILE);
      expect(auth.currentUser()).toEqual(ADMIN_PROFILE);
      expect(auth.isInitialized()).toBe(true);
    });

    it('a refused login loads nothing and changes nothing', async () => {
      const result = firstValueFrom(auth.login({ email: 'a@b.c', password: 'wrong' }));
      http.expectOne(LOGIN).flush(problemBody(401, 'BAD_CREDENTIALS'), {
        status: 401,
        statusText: 'Unauthorized',
      });

      await expect(result).rejects.toMatchObject({ code: 'BAD_CREDENTIALS' });
      http.expectNone(ME);
      expect(auth.isAuthenticated()).toBe(false);
    });
  });

  describe('checkSession()', () => {
    it('parallel callers share one request', async () => {
      const first = firstValueFrom(auth.checkSession());
      const second = firstValueFrom(auth.checkSession());

      http.expectOne(ME).flush(ADMIN_PROFILE); // one request, or expectOne fails

      expect(await first).toEqual(ADMIN_PROFILE);
      expect(await second).toEqual(ADMIN_PROFILE);
    });

    it('401: nobody is signed in, remembered, never an error', async () => {
      const result = firstValueFrom(auth.checkSession());
      http.expectOne(ME).flush(problemBody(401, 'AUTHENTICATION_REQUIRED'), {
        status: 401,
        statusText: 'Unauthorized',
      });
      // AUTH-01 tries the refresh cookie first; there is none either.
      http.expectOne(REFRESH).flush(problemBody(401, 'SESSION_EXPIRED'), {
        status: 401,
        statusText: 'Unauthorized',
      });

      expect(await result).toBeNull();
      expect(auth.isInitialized()).toBe(true);
      expect(await firstValueFrom(auth.checkSession())).toBeNull(); // from memory, no request
    });

    it('a server error gives null for now, but asks again next time', async () => {
      const result = firstValueFrom(auth.checkSession());
      http.expectOne(ME).flush(problemBody(503, 'SESSION_STORE_UNAVAILABLE'), {
        status: 503,
        statusText: 'Service Unavailable',
      });
      expect(await result).toBeNull();
      expect(auth.isInitialized()).toBe(false); // an outage is not a sign-out

      const retry = firstValueFrom(auth.checkSession());
      http.expectOne(ME).flush(ADMIN_PROFILE);
      expect(await retry).toEqual(ADMIN_PROFILE);
    });
  });

  describe('logout()', () => {
    async function signIn(): Promise<void> {
      const result = firstValueFrom(auth.checkSession());
      http.expectOne(ME).flush(ADMIN_PROFILE);
      await result;
    }

    it('clears the state', async () => {
      await signIn();
      const result = firstValueFrom(auth.logout(), { defaultValue: undefined });
      http.expectOne(LOGOUT).flush(null);
      await result;
      expect(auth.isAuthenticated()).toBe(false);
      expect(auth.isInitialized()).toBe(true);
    });

    it('clears the state even when the call fails, and still reports the failure', async () => {
      await signIn();
      const result = firstValueFrom(auth.logout(), { defaultValue: undefined });
      http.expectOne(LOGOUT).flush(problemBody(503, 'SESSION_REVOCATION_UNAVAILABLE'), {
        status: 503,
        statusText: 'Service Unavailable',
      });
      await expect(result).rejects.toMatchObject({ code: 'SESSION_REVOCATION_UNAVAILABLE' });
      expect(auth.isAuthenticated()).toBe(false);
    });
  });
});
