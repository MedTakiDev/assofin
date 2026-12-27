import { API_PATH, AppConfig, buildAppConfig, isApiRequest } from './app.config';

describe('buildAppConfig (FE-06)', () => {
  it('uses the same origin and 30 seconds when nothing is set', () => {
    expect(buildAppConfig({}, true)).toEqual({
      apiUrl: API_PATH,
      timeout: 30_000,
      primeNgKey: '',
      logLevel: 'debug',
    });
    expect(buildAppConfig({ apiBaseUrl: '  ', apiTimeout: '' }).apiUrl).toBe('/api/v1');
  });

  it('adds the API path to an origin, whatever trailing slashes it has', () => {
    expect(buildAppConfig({ apiBaseUrl: 'https://api.example.org' }).apiUrl).toBe(
      'https://api.example.org/api/v1',
    );
    expect(buildAppConfig({ apiBaseUrl: 'http://localhost:8080//' }).apiUrl).toBe(
      'http://localhost:8080/api/v1',
    );
  });

  it.each([
    'localhost:8080', // no scheme
    'ftp://example.org',
    'http://localhost:8080/api/v1', // a path: the app adds it, it would be doubled
    'http://localhost:8080?x=1',
    'not a url',
  ])('refuses %s with a message naming the variable', (value) => {
    expect(() => buildAppConfig({ apiBaseUrl: value })).toThrow(/NG_APP_API_BASE_URL/);
  });

  it('reads the timeout in milliseconds and refuses anything else', () => {
    expect(buildAppConfig({ apiTimeout: '5000' }).timeout).toBe(5000);
    for (const value of ['0', '-1', '1.5', '30s', 'abc']) {
      expect(() => buildAppConfig({ apiTimeout: value }), value).toThrow(/NG_APP_API_TIMEOUT/);
    }
  });

  it('logs everything in development and warn and error in production, unless set (LOG-01)', () => {
    expect(buildAppConfig({}, true).logLevel).toBe('debug');
    expect(buildAppConfig({ logLevel: ' ' }, false).logLevel).toBe('warn');
    expect(buildAppConfig({ logLevel: 'ERROR' }, true).logLevel).toBe('error');
    expect(buildAppConfig({ logLevel: 'off' }, false).logLevel).toBe('off');
    for (const value of ['verbose', 'warning', '3']) {
      expect(() => buildAppConfig({ logLevel: value }), value).toThrow(/NG_APP_LOG_LEVEL/);
    }
  });
});

describe('isApiRequest', () => {
  const sameOrigin: AppConfig = { apiUrl: '/api/v1', timeout: 1, primeNgKey: '', logLevel: 'off' };
  const otherOrigin: AppConfig = { ...sameOrigin, apiUrl: 'https://api.example.org/api/v1' };

  it('matches the API and nothing that merely starts like it', () => {
    expect(isApiRequest('/api/v1/users/me', sameOrigin)).toBe(true);
    expect(isApiRequest('/api/v1', sameOrigin)).toBe(true);
    expect(isApiRequest('/api/v10/users', sameOrigin)).toBe(false);
    expect(isApiRequest('/img/logo.png', sameOrigin)).toBe(false);
    expect(isApiRequest('https://api.example.org/api/v1/roles', otherOrigin)).toBe(true);
    expect(isApiRequest('https://evil.example/api/v1/roles', otherOrigin)).toBe(false);
  });
});
