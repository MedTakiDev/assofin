import { APP_PATHS, safeReturnUrl } from './app-paths';

/** FE-04: the return URL comes from the address bar, so only the app's own paths are followed. */
describe('safeReturnUrl', () => {
  it.each(['/roles', '/roles/1?tab=permissions#top', '/403', '/authors'])('keeps %s', (url) => {
    expect(safeReturnUrl(url)).toBe(url);
  });

  it.each([
    ['missing', null],
    ['empty', ''],
    ['another site', 'https://evil.example'],
    ['protocol-relative', '//evil.example/path'],
    ['backslash trick', '/\\evil.example'],
    ['javascript', 'javascript:alert(1)'],
    ['relative', 'roles'],
    ['the sign-in page (a loop)', APP_PATHS.auth],
    ['the sign-in page with a query', `${APP_PATHS.auth}?returnUrl=/x`],
    ['under the sign-in page', `${APP_PATHS.auth}/x`],
  ])('refuses %s', (_case, url) => {
    expect(safeReturnUrl(url)).toBeNull();
  });
});
