import { TestBed } from '@angular/core/testing';
import {
  HttpClient,
  HttpErrorResponse,
  provideHttpClient,
  withInterceptors,
} from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { APP_CONFIG } from '@core/config/app.config';
import { toApiProblem } from '@core/models/api-problem';
import { NotificationService } from '@core/services/notification.service';
import { API_INTERCEPTORS } from './api-interceptors';
import { REQUEST_TIMEOUT } from './timeout-interceptor';

describe('timeoutInterceptor (FE-06)', () => {
  const TIMEOUT_MS = 30;
  const show = vi.fn();
  let client: HttpClient;
  let http: HttpTestingController;

  beforeEach(() => {
    show.mockClear();
    TestBed.configureTestingModule({
      providers: [
        // The app's real list and order: errorInterceptor must come before timeoutInterceptor.
        provideHttpClient(withInterceptors(API_INTERCEPTORS)),
        provideHttpClientTesting(),
        {
          provide: APP_CONFIG,
          useValue: { apiUrl: '/api/v1', timeout: TIMEOUT_MS, primeNgKey: '' },
        },
        { provide: NotificationService, useValue: { show } },
        { provide: AuthService, useValue: { clearSession: vi.fn() } },
      ],
    });
    client = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
  });

  it('turns a slow API call into a 408 REQUEST_TIMEOUT that the error interceptor reports', async () => {
    const result = firstValueFrom(client.get('/api/v1/roles'));
    const request = http.expectOne('/api/v1/roles');

    const error: unknown = await result.catch((e: unknown) => e);

    expect(error).toBeInstanceOf(HttpErrorResponse);
    expect((error as HttpErrorResponse).status).toBe(408);
    expect(toApiProblem(error)?.code).toBe(REQUEST_TIMEOUT);
    expect(request.cancelled).toBe(true); // the request itself is abandoned
    expect(show).toHaveBeenCalledWith(
      expect.objectContaining({ summary: 'The server took too long to answer.' }),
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
