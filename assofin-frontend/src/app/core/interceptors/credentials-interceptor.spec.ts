import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { APP_CONFIG } from '@core/config/app.config';
import { credentialsInterceptor } from './credentials-interceptor';

describe('credentialsInterceptor (FE-06)', () => {
  let client: HttpClient;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([credentialsInterceptor])),
        provideHttpClientTesting(),
        {
          provide: APP_CONFIG,
          useValue: { apiUrl: 'https://api.example.org/api/v1', timeout: 1000, primeNgKey: '' },
        },
      ],
    });
    client = TestBed.inject(HttpClient);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends the cookies to the API', () => {
    client.get('https://api.example.org/api/v1/users/me').subscribe();
    expect(http.expectOne('https://api.example.org/api/v1/users/me').request.withCredentials).toBe(
      true,
    );
  });

  it('never sends them anywhere else', () => {
    client.get('https://cdn.example.net/api/v1/users/me').subscribe();
    client.get('/img/logo.png').subscribe();
    expect(http.expectOne('https://cdn.example.net/api/v1/users/me').request.withCredentials).toBe(
      false,
    );
    expect(http.expectOne('/img/logo.png').request.withCredentials).toBe(false);
  });
});
