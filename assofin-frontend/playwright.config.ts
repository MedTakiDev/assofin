import { defineConfig, devices } from '@playwright/test';

/**
 * End-to-end tests (TST-01): the real app in Chromium, against a real back end with PostgreSQL and
 * Redis; the back end must already run. Without E2E_BASE_URL, Playwright starts the front end
 * (`npm start`, whose proxy sends /api to localhost:8080). With it, the tests use what runs there:
 * on CI, the front end's Docker image (OPS-01). See README.md, "End-to-end tests".
 */
const CI = !!process.env['CI'];
const GIVEN_URL = process.env['E2E_BASE_URL'];
const BASE_URL = GIVEN_URL ?? 'http://localhost:4200';

export default defineConfig({
  testDir: './e2e',
  testMatch: '**/*.e2e.ts',
  globalSetup: './e2e/global-setup.ts',
  // One worker: the tests share one back end, and its sign-in limits count per account.
  workers: 1,
  fullyParallel: false,
  forbidOnly: CI,
  // No retries: a test that passes on the second try is a bug to find, not to hide.
  retries: 0,
  timeout: 30_000,
  reporter: CI ? [['list'], ['html', { open: 'never' }]] : 'list',
  outputDir: 'test-results/e2e',
  use: {
    baseURL: BASE_URL,
    locale: 'en-US',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
  },
  projects: [{ name: 'chromium', use: { ...devices['Desktop Chrome'] } }],
  webServer: GIVEN_URL
    ? undefined
    : {
        command: 'npm start -- --port 4200',
        url: BASE_URL,
        // Locally, a running `npm start` is reused; on CI, always a fresh one.
        reuseExistingServer: !CI,
        timeout: 180_000,
        env: { NG_APP_API_BASE_URL: '' },
      },
});
