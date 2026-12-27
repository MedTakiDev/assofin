import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from '@auth/services/auth.service';
import { APP_CONFIG } from '@core/config/app.config';
import { ApiService } from '@core/services/api.service';
import { NotificationService } from '@core/services/notification.service';
import { provideApiHttpClient, XSRF_COOKIE, XSRF_HEADER } from './api-interceptors';
import { provideTestI18n } from '../../../testing/i18n';

/** SEC-07: the app copies the CSRF cookie into the header the back end checks. */
describe('CSRF header (SEC-07)', () => {
  let api: ApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    document.cookie = `${XSRF_COOKIE}=token-from-the-server; path=/`;
    TestBed.configureTestingModule({
      providers: [
        provideApiHttpClient(),
        provideHttpClientTesting(),
        { provide: APP_CONFIG, useValue: { apiUrl: '/api/v1', timeout: 1000, primeNgKey: '' } },
        { provide: NotificationService, useValue: { show: vi.fn() } },
        provideTestI18n(),
        { provide: AuthService, useValue: { clearSession: vi.fn(), isAuthenticated: () => false } },
      ],
    });
    api = TestBed.inject(ApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    document.cookie = `${XSRF_COOKIE}=; path=/; expires=Thu, 01 Jan 1970 00:00:00 GMT`;
  });

  it('sends the cookie value in X-XSRF-TOKEN on POST, PUT, PATCH and DELETE', () => {
    api.post('roles', {}).subscribe();
    api.put('roles/1', {}).subscribe();
    api.patch('roles/1', {}).subscribe();
    api.delete('roles/1').subscribe();

    for (const request of http.match(() => true)) {
      expect(request.request.headers.get(XSRF_HEADER), request.request.method).toBe(
        'token-from-the-server',
      );
    }
  });

  it('sends nothing on GET, which changes nothing', () => {
    api.get('users/me').subscribe();
    expect(http.expectOne('/api/v1/users/me').request.headers.has(XSRF_HEADER)).toBe(false);
  });
});
