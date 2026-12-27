import { TestBed } from '@angular/core/testing';
import { HttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { APP_CONFIG } from '@core/config/app.config';
import { NotificationService } from '@core/services/notification.service';
import { provideApiHttpClient } from './api-interceptors';
import { REQUEST_TIMEOUT } from './timeout-interceptor';
import { provideTestI18n } from '../../../testing/i18n';

describe('timeoutInterceptor (FE-06)', () => {
  const TIMEOUT_MS = 30;
  const show = vi.fn();
  let client: HttpClient;
  let http: HttpTestingController;

  beforeEach(() => {
    show.mockClear();
    TestBed.configureTestingModule({
      providers: [
        // The app's real HTTP setup: errorInterceptor must come before timeoutInterceptor.
        provideApiHttpClient(),
        provideHttpClientTesting(),
        {
          provide: APP_CONFIG,
          useValue: { apiUrl: '/api/v1', timeout: TIMEOUT_MS, primeNgKey: '' },
        },
        { provide: NotificationService, useValue: { show } },
        provideTestI18n(),
        { provide: AuthService, useValue: { clearSession: vi.fn(), isAuthenticated: () => false } },
      ],
    });
    client = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
  });

  it('turns a slow API call into a 408 REQUEST_TIMEOUT that the error interceptor reports', async () => {
    const result = firstValueFrom(client.get('/api/v1/roles'));
    const request = http.expectOne('/api/v1/roles');

    const error: unknown = await result.catch((e: unknown) => e);

    // errorInterceptor (FE-03) hands the caller the problem itself.
    expect(error).toMatchObject({ status: 408, code: REQUEST_TIMEOUT });
    expect(request.cancelled).toBe(true); // the request itself is abandoned
    expect(show).toHaveBeenCalledWith(
      expect.objectContaining({ summary: 'The server took too long to answer. Please try again.' }),
    );
  });

  it('lets an answer in time through untouched', async () => {
    const result = firstValueFrom(client.get('/api/v1/roles'));
    http.expectOne('/api/v1/roles').flush({ content: [] });
    await expect(result).resolves.toEqual({ content: [] });
    expect(show).not.toHaveBeenCalled();
  });

  it('does not time out requests that are not for the API', async () => {
    const result = firstValueFrom(client.get('/img/logo.png', { responseType: 'text' }));
    const request = http.expectOne('/img/logo.png');
    await new Promise((resolve) => setTimeout(resolve, TIMEOUT_MS * 3));
    request.flush('image');
    await expect(result).resolves.toBe('image');
  });
});
