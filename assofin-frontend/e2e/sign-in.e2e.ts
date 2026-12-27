import { expect, test } from './fixtures';
import type { Cookie } from '@playwright/test';
import { ADMIN, signIn, signInAsAdmin } from './admin';

/**
 * The session cookies under the back end's names in any profile: `access_token` and
 * `refresh_token` in development, `__Host-access_token` and `__Secure-refresh_token` in
 * production. A check for the exact development name would always pass "no session cookie"
 * against production.
 */
function sessionCookie(cookies: Cookie[], name: 'access_token' | 'refresh_token') {
  return cookies.find((c) => c.name === name || c.name.endsWith(`-${name}`));
}

/**
 * TST-01 step 7: the sign-in journey, in a real browser, against the real API. Each test starts
 * with no cookies and empty storage (a new browser context).
 */
test.describe('signing in and out', () => {
  test('a wrong password: the error is shown, and nobody is signed in', async ({ page }) => {
    await page.goto('/');
    await expect(page).toHaveURL(/\/auth/);

    await signIn(page, ADMIN.email, 'not-the-password');

    await expect(page.locator('.form-error')).toHaveText(
      'Invalid email or password. Please try again.',
    );
    await expect(page).toHaveURL(/\/auth/);
    expect(sessionCookie(await page.context().cookies(), 'access_token')).toBeUndefined();
  });

  test('the admin signs in: the shell, the title, HttpOnly cookies, nothing in storage', async ({
    page,
  }) => {
    await page.goto('/auth');
    await expect(page).toHaveTitle('Sign in · Assofin');

    await signInAsAdmin(page);

    await expect(page).toHaveURL(/\/$/);
    await expect(page).toHaveTitle('Home · Assofin');
    await expect(page.getByText(/^Signed in as /)).toBeVisible();
    await expect(page.getByRole('navigation').getByRole('link', { name: 'Home' })).toHaveAttribute(
      'aria-current',
      'page',
    );

    // AUTH-02: the session lives in HttpOnly cookies only. JavaScript can't read them, and
    // nothing about the session is kept where JavaScript can.
    const cookies = await page.context().cookies();
    for (const name of ['access_token', 'refresh_token'] as const) {
      expect(sessionCookie(cookies, name)).toMatchObject({
        httpOnly: true,
        sameSite: 'Strict',
      });
    }
    expect(await page.evaluate(() => document.cookie)).not.toMatch(/access_token|refresh_token/);
    const storage = await page.evaluate(() =>
      JSON.stringify({ ...localStorage, ...sessionStorage }),
    );
    expect(storage).not.toMatch(/token|eyJ/i);
  });

  test('a direct link: sign in first, then back to that page', async ({ page }) => {
    await page.goto('/no-such-page?tab=x');
    await expect(page).toHaveURL(/\/auth\?returnUrl=%2Fno-such-page%3Ftab%3Dx$/);

    await signInAsAdmin(page);

    await expect(page).toHaveURL(/\/no-such-page\?tab=x$/);
    await expect(page.getByRole('heading', { name: 'Page not found' })).toBeVisible();
  });

  test('a reload keeps the session; sign-out ends it', async ({ page }) => {
    await page.goto('/auth');
    await signInAsAdmin(page);

    await page.reload();
    await expect(page.getByRole('button', { name: 'Sign out' })).toBeVisible();

    await page.getByRole('button', { name: 'Sign out' }).click();
    await expect(page).toHaveURL(/\/auth/);
    expect(sessionCookie(await page.context().cookies(), 'access_token')).toBeUndefined();

    // The session is over on the server too: the home page sends back to sign-in.
    await page.goto('/');
    await expect(page).toHaveURL(/\/auth/);
  });
});

test.describe('the rest of the stack', () => {
  test('every API call carries an X-Request-Id, and the API answers with the same', async ({
    page,
  }) => {
    const answered = page.waitForResponse((r) => r.url().endsWith('/api/v1/users/me'));
    await page.goto('/');
    const response = await answered;
    const sent = response.request().headers()['x-request-id'];

    expect(sent).toMatch(/^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/);
    expect(response.headers()['x-request-id']).toBe(sent);
  });

  test('Arabic: the page turns right to left, and stays so after a reload', async ({ page }) => {
    await page.goto('/auth');
    await page.getByLabel('Language').selectOption('ar');

    await expect(page.locator('html')).toHaveAttribute('dir', 'rtl');
    await expect(page.locator('html')).toHaveAttribute('lang', 'ar');
    await expect(page.getByLabel('البريد الإلكتروني')).toBeVisible();

    await page.reload();
    await expect(page.locator('html')).toHaveAttribute('dir', 'rtl');
    await expect(page).toHaveTitle(/· Assofin$/);
  });
});
