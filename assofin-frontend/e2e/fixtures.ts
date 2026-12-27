import { expect, test as base } from '@playwright/test';

/**
 * The tests' `test`: every page is watched, and a test fails if the page reported a Content
 * Security Policy violation or an uncaught error, even when its own checks passed. A header that
 * blocks part of the app (OPS-01) shows up here, not only a broken journey.
 */
export const test = base.extend<{ pageProblems: string[] }>({
  pageProblems: [
    async ({ page }, use) => {
      const problems: string[] = [];
      await page.addInitScript(() => {
        document.addEventListener('securitypolicyviolation', (event) => {
          // eslint-disable-next-line no-console -- runs in the browser page: how Playwright hears of it.
          console.error(`CSP violation: ${event.violatedDirective} blocked ${event.blockedURI}`);
        });
      });
      page.on('console', (message) => {
        if (
          message.type() === 'error' &&
          /Content Security Policy|CSP violation/.test(message.text())
        ) {
          problems.push(message.text());
        }
      });
      page.on('pageerror', (error) => problems.push(`Uncaught: ${error.message}`));
      await use(problems);
      expect(problems, 'what the page reported').toEqual([]);
    },
    { auto: true },
  ],
});

export { expect };
