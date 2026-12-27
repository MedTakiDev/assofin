import { HttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom, of } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { APP_CONFIG } from '@core/config/app.config';
import { NotificationService } from '@core/services/notification.service';
import { TEST_APP_CONFIG } from '../../../testing/test-providers';
import { provideTestI18n } from '../../../testing/i18n';
import { provideApiHttpClient } from './api-interceptors';
import { SESSION_REFRESH_SETTLE_MS } from './session-refresh-interceptor';

/** LOG-01: every API call carries an X-Request-Id, through the app's real HTTP setup. */
describe('correlationInterceptor', () => {
  let client: HttpClient;
  let http: HttpTestingController;
  const refreshSession = vi.fn(() => of(undefined));

  beforeEach(() => {
    refreshSession.mockClear();
    TestBed.configureTestingModule({
      providers: [
        provideApiHttpClient(),
        provideHttpClientTesting(),
        { provide: APP_CONFIG, useValue: TEST_APP_CONFIG },
        // The retry follows the refresh at once: no real wait, which a busy machine could stretch
        // past vi.waitFor's limit (it did once, in a full run).
        { provide: SESSION_REFRESH_SETTLE_MS, useValue: 0 },
        { provide: NotificationService, useValue: { show: vi.fn() } },
        provideTestI18n(),
        {
          provide: AuthService,
          useValue: { refreshSession, clearSession: vi.fn(), isAuthenticated: () => true },
        },
      ],
    });
    client = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  const idOf = (url: string): string | null => {
    const request = http.expectOne(url);
    const id = request.request.headers.get('X-Request-Id');
    request.flush({});
    return id;
  };

  it('an id on every API call, GET or not, in the format the API keeps', () => {
    void firstValueFrom(client.get('/api/v1/roles'));
    void firstValueFrom(client.post('/api/v1/users', {}));
    expect(idOf('/api/v1/roles')).toMatch(/^[A-Za-z0-9-]{8,64}$/);
    expect(idOf('/api/v1/users')).toMatch(/^[A-Za-z0-9-]{8,64}$/);
  });

  it('two calls, two ids', () => {
    void firstValueFrom(client.get('/api/v1/roles'));
    void firstValueFrom(client.get('/api/v1/users'));
    expect(idOf('/api/v1/roles')).not.toBe(idOf('/api/v1/users'));
  });

  it('nothing on other requests: a translation file, another site', () => {
    void firstValueFrom(client.get('/i18n/en.json'));
    void firstValueFrom(client.get('https://cdn.example.org/x.js', { responseType: 'text' }));
    expect(idOf('/i18n/en.json')).toBeNull();
    expect(idOf('https://cdn.example.org/x.js')).toBeNull();
  });

  it('an id already set is kept', () => {
    void firstValueFrom(
      client.get('/api/v1/roles', { headers: { 'X-Request-Id': 'chosen-by-caller' } }),
    );
    expect(idOf('/api/v1/roles')).toBe('chosen-by-caller');
  });

  it('the retry after a session refresh keeps the id: it is the same call', async () => {
    const result = firstValueFrom(client.get('/api/v1/roles'));
    const first = http.expectOne('/api/v1/roles');
    const sent = first.request.headers.get('X-Request-Id');
    first.flush(
      { status: 401, code: 'SESSION_EXPIRED', type: '', title: '', detail: '', timestamp: '' },
      { status: 401, statusText: 'Unauthorized' },
    );
    const retry = await vi.waitFor(() => http.expectOne('/api/v1/roles'));
    expect(retry.request.headers.get('X-Request-Id')).toBe(sent);
    retry.flush({});
    await result;
    expect(refreshSession).toHaveBeenCalledTimes(1);
  });
});
