import { expect, Page } from '@playwright/test';

/** The bootstrap admin of the back end under test; checked by global-setup.ts. Never in the code. */
export const ADMIN = {
  email: process.env['E2E_ADMIN_EMAIL'] ?? '',
  password: process.env['E2E_ADMIN_PASSWORD'] ?? '',
};

/** Fills the sign-in form and submits it, the way a user does. */
export async function signIn(page: Page, email: string, password: string): Promise<void> {
  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Sign in' }).click();
}

/** Signs in as the admin from the sign-in page and waits for the signed-in shell. */
export async function signInAsAdmin(page: Page): Promise<void> {
  await signIn(page, ADMIN.email, ADMIN.password);
  await expect(page.getByRole('button', { name: 'Sign out' })).toBeVisible();
}
