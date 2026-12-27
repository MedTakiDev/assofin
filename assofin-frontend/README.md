# Assofin front end

The Angular 22 application of Assofin: standalone components, signals, PrimeNG 22 with the Aura theme. It talks to the Spring Boot API in `../assofin`. The root `README.md` covers the back end and the architecture.

## Run it

**Prerequisites:** Node.js 22.22.3, the version in `.nvmrc` that CI uses too (`nvm use` picks it up), and the back end running (root `README.md`, "Run the back end locally").

```bash
cp .env.example .env   # the defaults work for local development
npm ci
npm start              # http://localhost:4200
```

Sign in with the administrator created at the back end's first start (`ADMIN_EMAIL`, `ADMIN_PASSWORD`).

**One origin, as in production.** `npm start` forwards every `/api` request to the back end on `http://localhost:8080` (`proxy.conf.json`). The browser only ever talks to `localhost:4200`, so there's no cross-origin request and no CORS in development, just as in production, where the reverse proxy serves the app and the API under one address. If your back end runs on another port, change `target` in `proxy.conf.json`.

## Environment variables

`@ngx-env/builder` reads them from `.env` at build time, and only names starting with `NG_APP_`. They end up in the JavaScript sent to the browser: **never put a secret here**.

| Variable                     | Meaning                                                                                                                                                                                                                                                                                          | Default                                              |
| ---------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ---------------------------------------------------- |
| `NG_APP_API_BASE_URL`        | Empty: the API is on the app's own origin (the proxy in development, the reverse proxy in production). Set it only when the API is elsewhere, to an origin such as `https://api.example.org`, never with a path: the app adds `/api/v1`. Another origin breaks the CSRF header (see Conventions) | empty                                                |
| `NG_APP_API_TIMEOUT`         | Milliseconds before an API call is abandoned; the user then sees "The server took too long to answer"                                                                                                                                                                                            | `30000`                                              |
| `NG_APP_PRIMEUI_LICENSE_KEY` | PrimeNG licence key, if you have one. **Public, not a secret**: like every value here, it is readable in the browser                                                                                                                                                                             | empty                                                |
| `NG_APP_LOG_LEVEL`           | The least severe level written to the browser console: `debug`, `info`, `warn`, `error` or `off`                                                                                                                                                                                                 | `debug` in development, `warn` in a production build |

The values are checked when the app loads: a wrong one (`localhost:8080` without `http://`, a URL with a path, a timeout of `30s`) stops it with a message in the browser console naming the variable.

## Scripts

| Command                                   | What it does                                                                                        |
| ----------------------------------------- | --------------------------------------------------------------------------------------------------- |
| `npm start`                               | Development server with reload                                                                      |
| `npm run build`                           | Production build into `dist/`, with strict type and template checking                               |
| `npm test`                                | Unit tests (Vitest) in watch mode                                                                   |
| `npm run test:ci`                         | Unit tests once, with a coverage report in `coverage/`; fails below the coverage minimum            |
| `npm run e2e`                             | End-to-end tests in Chromium against a running back end (see [End-to-end tests](#end-to-end-tests)) |
| `npm run lint`                            | ESLint: Angular rules, template accessibility, no `console`, no `any`                               |
| `npm run format` / `npm run format:check` | Prettier: rewrite the files / only check them                                                       |
| `npm run generate:api`                    | Validate the API contract and regenerate the TypeScript types from it                               |
| `npm run check:api`                       | Validate the contract; fail if the committed types are out of date (CI)                             |

**On every push,** GitHub Actions runs the same checks (`.github/workflows/frontend-ci.yml`): `npm ci`, `check:api`, lint, the formatting check, `test:ci` and the build, a scan of `package-lock.json` for known vulnerabilities, and the end-to-end tests against the front end's Docker image and a back end built from the same commit. Accepted findings live in `osv-scanner.toml`, each with a reason and an expiry date.

**Before each commit,** a git hook (husky and lint-staged) runs ESLint and Prettier on the staged front-end files and fixes what it can. `npm ci` and `npm install` install it, through the `prepare` script. To skip it once: `git commit --no-verify`. **From an IDE** (IntelliJ, VS Code started from the desktop): those don't read `~/.bashrc`, so the hook loads nvm's default Node itself. With another Node manager, make Node visible to the IDE (e.g. load it in `~/.profile` and log in again, or start the IDE from a terminal).

## Tests

- **Unit tests** (`*.spec.ts` next to each file, Vitest through `ng test`): services, guards, interceptors and components, with `HttpTestingController` instead of a server. `npm run test:ci` fails if coverage drops below **90 % of statements, functions and lines, or 85 % of branches** (`coverageThresholds` in `angular.json`; measured: about 98 % and 96 %). Raise the minimum when coverage grows, never lower it to let a change through.
- **End-to-end tests** (`e2e/*.e2e.ts`, Playwright): the real app in a real browser against the real API. They find what unit tests can't, such as an element covering a button.

### End-to-end tests

They sign in as the back end's bootstrap admin, so they need a running back end and its credentials:

1. Start the back end as usual (root README, "Run the back end locally"). Use a database you don't mind tests signing in to; the tests change no data.
2. Run, with the `ADMIN_EMAIL` and `ADMIN_PASSWORD` of that back end:

   ```bash
   npx playwright install chromium   # once: downloads the browser
   E2E_ADMIN_EMAIL=... E2E_ADMIN_PASSWORD=... npm run e2e
   ```

Playwright starts `npm start` itself, or reuses one already running. With `E2E_BASE_URL` set, it starts nothing and tests what runs there, the Docker image for instance (CI does that). `E2E_API_HEALTH_URL` changes where it checks the back end (defaults: `http://localhost:4200` and the back end's readiness check on port 8081). A failed test keeps a screenshot and a trace in `test-results/e2e/`: `npx playwright show-trace <file>`.

On CI, the `e2e` job starts PostgreSQL and Redis, builds and starts the back end, builds and starts the front end's image, and generates every secret for that run only: none is stored anywhere. Every test also fails if the page reports a Content Security Policy violation or an uncaught error (`e2e/fixtures.ts`).

## Docker image

`Dockerfile` builds the app with Node and serves it with nginx (unprivileged, uid 101, port 8080), both images pinned by digest. CI builds it on every push and runs the end-to-end tests against it.

```bash
docker build -t assofin-frontend --build-arg NG_APP_LOG_LEVEL=error .
docker run -d -p 8080:8080 -e API_UPSTREAM=http://backend:8080 assofin-frontend
```

- **Build arguments:** the `NG_APP_*` variables of the table above. They are written into the JavaScript, so a different value means a different image, and they must never hold a secret. `.env` is never copied into the image.
- **`API_UPSTREAM`** (when the container starts): the back end's origin as the container reaches it, without a path. The container refuses to start without it, or with a path.
- **What nginx does:**
  - `/api/` goes to the back end, with the browser's host (port included), address and scheme. Without the port, the back end would treat every POST as cross-origin and refuse it.
  - Any other path is a file of the build, or `index.html`, so direct links work.
  - `/healthz` answers 200 for the container's healthcheck, whatever the state of the back end.
- **Caching:** files with a content hash in their name (`main-…js`, `chunk-…js`, `styles-…css`) are cached for a year; everything else, `index.html` and the translations included, is revalidated on each use, so a release shows at once. Text files are gzipped.
- **Security headers** (`nginx/security-headers.conf`): a Content Security Policy (scripts from this origin only; styles also inline, as Angular and PrimeNG insert them), `nosniff`, no framing, `Referrer-Policy: same-origin`, a Permissions-Policy and `Cross-Origin-Opener-Policy`. **HSTS is not set here:** the HTTPS proxy in front should send it. The end-to-end tests fail on any CSP violation, so a header that blocks part of the app shows up in CI. Critical-CSS inlining is off (`angular.json`): it needs an inline script, which the CSP refuses.

## Structure

```text
src/app/
├─ core/            Used by the whole app
│  ├─ api/          The API's types, generated from the contract (generated/: never edit it)
│  ├─ auth/         The session: AuthService (current user, permissions), AuthRepository (HTTP), DTOs, *appHasPermission
│  ├─ config/       APP_CONFIG, built from the environment variables
│  ├─ guards/       authGuard (signed in, with returnUrl), guestGuard (signed out), permissionGuard (route data)
│  ├─ errors/       The error texts, keyed by code; SKIP_GLOBAL_ERROR
│  ├─ i18n/         Transloco setup, LanguageService (lang, dir, saved choice), switcher, translated titles
│  ├─ interceptors/ correlation (X-Request-Id), credentials, error (every failure as an ApiProblem, logged), session refresh, timeout; provideApiHttpClient
│  ├─ logging/      LoggerService, sinks (the console), cleaning of logged data, GlobalErrorHandler; provideLogging
│  ├─ models/       ApiProblem: the API's error body (RFC 9457)
│  ├─ navigation/   NAV_ITEMS: the main navigation, each entry with the permissions it needs
│  ├─ routing/      APP_PATHS (/auth, /, /403); safeReturnUrl (no redirect to another site)
│  └─ services/     ApiService (every HTTP call), NotificationService (toasts)
├─ features/        One folder per business area, loaded on demand (auth/, home/, errors/ for 403 and 404)
└─ layouts/         AuthLayout (signed-out pages), MainLayout (the signed-in shell)
```

Path aliases (`tsconfig.json`): `@core/*`, `@auth/*` (`core/auth`), `@features/*`, `@layouts/*`. A `shared/` folder, for UI pieces used by several features, gets its `@shared/*` alias when it is created.

## Add a feature

Take `features/auth/` as the model.

1. **Folder** `src/app/features/<feature>/`: `<feature>.routes.ts` exporting its routes, `pages/` for routed components, `components/` for the rest. A feature may use `core/`; features don't import each other.
2. **Route:** add it to the `children` of the protected route in `app.routes.ts`, before the 404, lazily loaded, with `canMatch: [permissionGuard]` and `data: requirePermissions('<feature>:read')` (or `requireAnyPermission(...)`). Without the permission the user gets the 403 page, and the feature's code isn't even downloaded. In templates, `*appHasPermission="'<feature>:create'"` hides what the user can't use; the back end checks every call anyway. The permissions come from the back end (root `README.md`, "Add a feature").
3. **HTTP:** call the API through `ApiService` (`get`, `post`, `put`, `patch`, `delete`, with a path such as `'roles/1'`), never `HttpClient` directly. The interceptors add the cookies and the timeout, and renew an expired session then retry once (AUTH-01). Errors arrive as an `ApiProblem` (`toApiProblem`): branch on its `code`, never on the text.
4. **Errors:** the interceptor already shows a toast for most failures, and logs every one. Show a message on the page only where the user can act on it. To log something else, `inject(LoggerService).warn('Export failed', { context: 'roles', data: { roleId } })`: a few fields that help, never form values.
5. **Components:** standalone, `inject()` for dependencies, signals for state. List in `imports` exactly what the template uses: a missing import can fail silently (FE-09).
6. **Texts:** never write a sentence in a template or in code. Add a key to `public/i18n/en.json`, `fr.json` and `ar.json` (a test fails if one lacks it), then `{{ 'roles.title' | transloco }}` in templates or `injectTranslate()` in code. Give the route a `title: 'titles.roles'` and, if it is in the navigation, an entry in `core/navigation/navigation.ts` with the route's permissions. Use logical CSS properties (`margin-inline-start`, `inset-inline-end`), so Arabic is laid out right to left with the same rules.
7. **Accessibility:** every input has a `<label for>`; a message that appears goes in an `aria-live` region; a decorative image gets `alt=""`. `npm run lint` checks the template rules.
8. **Tests:** a `*.spec.ts` next to the file, with the providers it needs (`provideTestApp()`, or `provideHttpClient()`, `provideHttpClientTesting()`, `provideRouter([])`, `provideTestI18n()`, ...). `provideTestI18n()` loads the real translation files, so a spec checks the English texts users see.

## Conventions

- **JavaScript never sees a sign-in token.** The API sets them in HttpOnly cookies; nothing stores one in `localStorage` or `sessionStorage`.
- **CSRF header:** `provideApiHttpClient()` copies the `XSRF-TOKEN` cookie into an `X-XSRF-TOKEN` header on every POST, PUT, PATCH and DELETE. Angular does it only for same-origin requests, so keep `NG_APP_API_BASE_URL` empty: with another origin, those requests get 403 `CSRF_TOKEN_INVALID`. See `../docs/adr/0001-csrf-with-cookie-jwt.md`.
- **API types are generated, never written,** from `../docs/api/openapi.json` (paths in `api-contract.config.cjs`). After a back-end change, `npm run generate:api` (see the root README, "API contract"); the compiler then shows every place the change affects.
- **Each feature owns its API types:** a feature names the ones it uses in its own model file, e.g. `features/roles/models/role.model.ts` with `export type Role = ApiSchemas['Role'];`, and its components and services import that file. ESLint enforces it: only `*.model.ts` files (and `core/auth/dto/*.dto.ts`, the session shared by the whole app) may import `@core/api/api-types`, and only `api-types.ts` may import `generated/`.
- **API errors:** callers always get an `ApiProblem` (status, `code`, `detail`), made in one place, `errorInterceptor`. It shows a toast only for what no screen can handle: network down, session expired, 403, timeout, 429 and 5xx. 400, 404, 409 and 422 are the caller's to show; `fieldErrors(problem)` maps a validation error onto form fields. A caller that handles everything itself (login) sets `SKIP_GLOBAL_ERROR` in the request's context. The texts the user sees are in `core/errors/error-messages.ts`, keyed by `code`; never show the API's `title`.
- **Languages:** English, French and Arabic (`core/i18n/languages.ts`). The app starts in the language chosen last time, else the browser's, else English; only that language code is kept in `localStorage`. Arabic sets `dir="rtl"` on `<html>`. Texts that come from the API (a 409's `detail`) stay in the API's language.
- **Logs:** through `LoggerService` only; ESLint fails on `console.*` anywhere else. Two exceptions, each with its reason: the console sink, and the one line in `main.ts` that reports a failed start (the logger doesn't exist yet).
  - **What is logged:** every failed API call (method, path without the query, status, `code`, request id), and every uncaught error with its stack. 5xx and no answer are errors, 401 is info, other 4xx warnings.
  - **Never:** form values, response bodies, or a key named like a password, token, secret, authorization or cookie, which the logger removes at any depth.
  - **Request id:** every API call sends an `X-Request-Id`; a console line quotes it as `(request …)`, and the back end's log lines for that call carry the same id.
  - **More destinations:** a remote sink (Sentry, an endpoint) is one more `LOG_SINKS` provider; no call site changes.
- **No `any`; strict TypeScript and templates:** the build fails otherwise.
