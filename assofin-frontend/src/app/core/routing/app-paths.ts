/**
 * The app's fixed paths, in one place (FE-04): guards, pages and the shell navigate with these,
 * never with a string of their own. Feature paths stay in each feature's routes file.
 */
export const APP_PATHS = {
  /** The sign-in page. */
  auth: '/auth',
  /** The signed-in home page. */
  home: '/',
  /** "You don't have access to this page." */
  forbidden: '/403',
} as const;

/** The query parameter that carries the page to go back to after signing in. */
export const RETURN_URL_PARAM = 'returnUrl';

/**
 * The return URL, if it is safe to navigate to; otherwise null.
 *
 * It comes from the address bar, so anyone can write it: a link to the sign-in page with
 * `?returnUrl=https://evil.example` must not send the user there after they sign in (an open
 * redirect). Only one of the app's own paths is accepted: starting with a single '/', not '//' or
 * '/\' (which browsers read as another site), and not the sign-in page itself (a loop).
 */
export function safeReturnUrl(raw: string | null | undefined): string | null {
  if (!raw || !raw.startsWith('/') || raw.startsWith('//') || raw.startsWith('/\\')) {
    return null;
  }
  if (
    raw === APP_PATHS.auth ||
    raw.startsWith(APP_PATHS.auth + '/') ||
    raw.startsWith(APP_PATHS.auth + '?')
  ) {
    return null;
  }
  return raw;
}
