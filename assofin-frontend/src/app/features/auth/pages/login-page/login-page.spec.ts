import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { APP_CONFIG } from '@core/config/app.config';
import { SKIP_GLOBAL_ERROR } from '@core/errors/skip-global-error';
import { provideApiHttpClient } from '@core/interceptors/api-interceptors';
import { NotificationService } from '@core/services/notification.service';
import { LoginPage } from './login-page';
import { TEST_APP_CONFIG } from '../../../../../testing/test-providers';
import { provideTestI18n } from '../../../../../testing/i18n';
import { ADMIN_PROFILE } from '../../../../../testing/auth-fixtures';

/** FE-03: every login error is shown once, under the form, never as a toast. */
describe('LoginPage', () => {
  let component: LoginPage;
  let fixture: ComponentFixture<LoginPage>;
  let http: HttpTestingController;
  const show = vi.fn();
  const credentials = { email: 'admin@example.org', password: 'secret-password' };

  const problem = (status: number, code: string) => ({
    type: 'about:blank',
    title: 'Title',
    status,
    detail: 'detail',
    code,
    timestamp: '2026-12-26T12:00:00Z',
  });

  beforeEach(async () => {
    show.mockClear();
    await TestBed.configureTestingModule({
      imports: [LoginPage],
      providers: [
        // The app's real HTTP setup, so the test sees what the user would.
        provideApiHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: APP_CONFIG, useValue: TEST_APP_CONFIG },
        provideTestI18n(),
        { provide: NotificationService, useValue: { show } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(LoginPage);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  function answerLogin(status: number, body: object): void {
    component.onLogin(credentials);
    const request = http.expectOne('/api/v1/auth/login');
    expect(request.request.context.get(SKIP_GLOBAL_ERROR)).toBe(true);
    request.flush(body, { status, statusText: `status ${status}` });
    fixture.detectChanges();
  }

  const shownMessage = (): string =>
    (fixture.nativeElement as HTMLElement).querySelector('.form-error')?.textContent?.trim() ?? '';

  it('a wrong password: one inline message, no toast', () => {
    answerLogin(401, problem(401, 'BAD_CREDENTIALS'));
    expect(shownMessage()).toBe('Invalid email or password. Please try again.');
    expect(show).not.toHaveBeenCalled();
    expect(component.isLoading()).toBe(false);
  });

  it('a server error: shown inline too, since login skips the global toast', () => {
    answerLogin(503, problem(503, 'SESSION_STORE_UNAVAILABLE'));
    expect(shownMessage()).toBe('Something went wrong on our side. Please try again later.');
    expect(show).not.toHaveBeenCalled();
  });

  it.each([
    ['a page of the app', '/roles/1?tab=permissions', '/roles/1?tab=permissions'],
    ['another site (open redirect)', 'https://evil.example', '/'],
    ['a protocol-relative link', '//evil.example', '/'],
  ])('success with a returnUrl to %s (FE-04)', async (_case, returnUrl, expected) => {
    const router = TestBed.inject(Router);
    await router.navigate([], { queryParams: { returnUrl } });
    const navigate = vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);
    answerLogin(200, { message: 'Login successful' });
    http.expectOne('/api/v1/users/me').flush(ADMIN_PROFILE);
    expect(navigate).toHaveBeenCalledWith(expected);
  });

  it('success: the profile is loaded first (FE-01), then no message and the app opens', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    answerLogin(200, { message: 'Login successful' });
    expect(navigate).not.toHaveBeenCalled(); // not before the profile is known

    http.expectOne('/api/v1/users/me').flush(ADMIN_PROFILE);
    fixture.detectChanges();
    expect(shownMessage()).toBe('');
    expect(navigate).toHaveBeenCalledWith('/');
  });
});
