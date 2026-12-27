/**
 * Fails early, with what to do, when the back end or the credentials are missing: otherwise every
 * test would time out on the sign-in page with nothing explaining why.
 */
export default async function globalSetup(): Promise<void> {
  const missing = ['E2E_ADMIN_EMAIL', 'E2E_ADMIN_PASSWORD'].filter((name) => !process.env[name]);
  if (missing.length > 0) {
    throw new Error(
      `Set ${missing.join(' and ')}: the bootstrap admin of the back end under test ` +
        '(its ADMIN_EMAIL and ADMIN_PASSWORD). See README.md, "End-to-end tests".',
    );
  }
  const health =
    process.env['E2E_API_HEALTH_URL'] ?? 'http://localhost:8081/actuator/health/readiness';
  try {
    const response = await fetch(health);
    if (!response.ok) {
      throw new Error(`status ${response.status}`);
    }
  } catch (error) {
    throw new Error(
      `The back end is not ready at ${health} (${String(error)}). Start it first: README.md, "End-to-end tests".`,
      { cause: error },
    );
  }
}
