import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { By } from '@angular/platform-browser';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { APP_CONFIG } from '@core/config/app.config';
import { provideApiHttpClient } from '@core/interceptors/api-interceptors';
import { LoginPage } from '@features/auth/pages/login-page/login-page';
import { TEST_APP_CONFIG } from '../testing/test-providers';
import { provideTestI18n } from '../testing/i18n';
import { ADMIN_PROFILE, mockNotifications, problemBody, signInAs } from '../testing/auth-fixtures';
import { routes } from './app.routes';

/**
 * FE-04, the app's real routes: guards, layouts, pages and the login page together. Only the
 * server is fake.
 */
describe('App routes (FE-04)', () => {
  let http: HttpTestingController;
  let router: Router;
  let harness: RouterTestingHarness;

  const page = (): string => harness.routeNativeElement?.textContent ?? '';
  const unauthorized = { status: 401, statusText: 'Unauthorized' };

  beforeEach(async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes),
        provideApiHttpClient(),
        provideHttpClientTesting(),
        { provide: APP_CONFIG, useValue: TEST_APP_CONFIG },
        provideTestI18n(),
        mockNotifications(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    harness = await RouterTestingHarness.create();
  });

  afterEach(() => http.verify());

  it('a direct link while signed out: sign in, then land on that link', async () => {
    const visit = harness.navigateByUrl('/reports/7?year=2026');
    const session = await vi.waitFor(() => http.expectOne('/api/v1/users/me'));
    session.flush(problemBody(401, 'AUTHENTICATION_REQUIRED'), unauthorized);
    http.expectOne('/api/v1/auth/refresh').flush(problemBody(401, 'SESSION_EXPIRED'), unauthorized);
    await visit;
    expect(router.url).toBe('/auth?returnUrl=%2Freports%2F7%3Fyear%3D2026');

    // The real login page, as the user would submit it.
    const login = harness.routeDebugElement!.query(By.directive(LoginPage))
      .componentInstance as LoginPage;
    login.onLogin({ email: ADMIN_PROFILE.email, password: 'test-password' });
    http.expectOne('/api/v1/auth/login').flush({ message: 'Login successful' });
    http.expectOne('/api/v1/users/me').flush(ADMIN_PROFILE);
    await vi.waitFor(() => expect(router.url).toBe('/reports/7?year=2026'));
    await harness.fixture.whenStable();
    expect(page()).toContain('Page not found'); // no such page yet: inside the shell, signed in
  });

  describe('signed in', () => {
    beforeEach(() => signInAs(ADMIN_PROFILE));

    it('the home page', async () => {
      await harness.navigateByUrl('/');
      expect(page()).toContain('Welcome, admin@example.org');
    });

    it('the sign-in page sends a signed-in user home', async () => {
      await harness.navigateByUrl('/auth');
      expect(router.url).toBe('/');
    });

    it('the 403 page', async () => {
      await harness.navigateByUrl('/403');
      expect(page()).toContain('Access denied');
    });

    it('a mistyped address: the 404 page', async () => {
      await harness.navigateByUrl('/rolse');
      expect(router.url).toBe('/rolse');
      expect(page()).toContain('Page not found');
    });
  });
});
