import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { firstValueFrom } from 'rxjs';
import { APP_CONFIG } from '@core/config/app.config';
import { ApiService, joinApiUrl } from './api.service';

describe('joinApiUrl (FE-06)', () => {
  it.each([
    ['/api/v1', 'users/me', '/api/v1/users/me'],
    ['/api/v1', '/users/me', '/api/v1/users/me'],
    ['/api/v1/', 'roles/', '/api/v1/roles'],
    ['https://api.example.org/api/v1', '//roles', 'https://api.example.org/api/v1/roles'],
    ['/api/v1', '', '/api/v1'],
  ])('%s + %s = %s', (base, path, expected) => {
    expect(joinApiUrl(base, path)).toBe(expected);
  });
});

describe('ApiService (FE-06)', () => {
  let api: ApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: APP_CONFIG,
          useValue: { apiUrl: 'http://api.test/api/v1', timeout: 1000, primeNgKey: '' },
        },
      ],
    });
    api = TestBed.inject(ApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends each method to the configured API', () => {
    api.get('users/me').subscribe();
    api.post('/auth/login', { email: 'a@b.c' }).subscribe();
    api.put('roles/1', {}).subscribe();
    api.patch('roles/1', { name: 'TREASURER' }).subscribe();
    api.delete('roles/1').subscribe();

    expect(http.expectOne('http://api.test/api/v1/users/me').request.method).toBe('GET');
    expect(http.expectOne('http://api.test/api/v1/auth/login').request.method).toBe('POST');
    expect(http.expectOne({ method: 'PUT', url: 'http://api.test/api/v1/roles/1' })).toBeTruthy();
    const patch = http.expectOne({ method: 'PATCH', url: 'http://api.test/api/v1/roles/1' });
    expect(patch.request.body).toEqual({ name: 'TREASURER' });
    expect(
      http.expectOne({ method: 'DELETE', url: 'http://api.test/api/v1/roles/1' }),
    ).toBeTruthy();
  });

  it('does not touch errors: errorInterceptor turns them into an ApiProblem (FE-03)', async () => {
    const result = firstValueFrom(api.get('roles/9'));
    http
      .expectOne('http://api.test/api/v1/roles/9')
      .flush({ code: 'ENTITY_NOT_FOUND', status: 404 }, { status: 404, statusText: 'Not Found' });
    await expect(result).rejects.toBeInstanceOf(HttpErrorResponse);
  });
});
