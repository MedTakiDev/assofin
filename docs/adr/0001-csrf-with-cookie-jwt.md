# ADR 0001: CSRF protection with cookie-based sign-in

- **Status:** accepted (SEC-07, December 2026)
- **Applies to:** the API (`assofin/`) and the Angular app (`assofin-frontend/`)

## Context

The access and refresh tokens are HttpOnly cookies, so JavaScript never sees them (AUTH-02). The
browser adds those cookies to every request to the API, including a request that another website
makes it send: a hidden form posting to `/api/v1/roles`, for example. Until SEC-07, CSRF protection
was disabled, so such a request would have run with the user's rights.

`SameSite=Strict` on the cookies already stops most of these requests, but it is not enough on its
own:

- it depends on the browser, and older or misconfigured browsers ignore it;
- "same site" is wider than "same origin": a page on another subdomain of the same site counts as
  same-site, so it would get the cookies;
- a profile or proxy could relax it to `Lax` or `None` later without anyone noticing.

## Decision

The double-submit cookie pattern, built into Spring Security (`csrf.spa()`) and Angular
(`withXsrfConfiguration`).

1. Every API response sets an `XSRF-TOKEN` cookie holding a random token. It is readable by
   JavaScript (not HttpOnly), `Path=/` so every page of the app can read it, and `Secure` and
   `SameSite` like the session cookies.
2. Angular copies it into an `X-XSRF-TOKEN` header on every POST, PUT, PATCH and DELETE.
3. The API refuses a state-changing request whose header is missing or different from the cookie:
   **403**, code **`CSRF_TOKEN_INVALID`** (Problem Details, and an `ACCESS_DENIED` audit entry with
   reason `csrf_token_missing_or_invalid`).

Another website can make the browser send the cookie, but it can't read it, so it can't produce the
header. GET, HEAD and OPTIONS need no token: they change nothing.

### What is exempt

| Endpoint | Token required | Why |
|---|---|---|
| `POST /auth/login` | No | There is no session yet to abuse. A forged login could only sign the victim into an account the attacker knows, and the throttle limits attempts. The app may also post it before it has any cookie |
| `POST /auth/refresh` | **Yes** | It renews the session: a forged call would rotate the victim's refresh token |
| `POST /auth/logout` | **Yes** | A forged call would sign the victim out |
| Everything else | **Yes** | |

The Actuator port (8081) has its own filter chain without CSRF: it has no cookies and no sign-in.

### Swagger UI

When the API docs are exposed (`EXPOSE_API_DOCS=true`, development only), Swagger UI copies the
cookie into the header itself (`springdoc.swagger-ui.csrf`). So "Try it out" works: sign in through
`POST /auth/login` first.

## Consequences

- **The app and the API must be on the same origin.** Angular sends the header only to relative and
  same-origin URLs: it never gives the token to another site. With `NG_APP_API_BASE_URL` set to a
  different origin, every POST, PUT, PATCH and DELETE would be refused with `CSRF_TOKEN_INVALID`.
  Keep it empty (the default): the dev proxy in development, the reverse proxy in production. If the
  API ever has to live on another origin, this ADR must be revisited (for example, read the token
  from a response and add the header with an interceptor).
- **Every client of the API sends the header.** Integration tests use Spring Security's `csrf()`;
  `UserJourneyTest` does it the way a browser does, from the cookie. A script calling the API reads
  the `XSRF-TOKEN` cookie from any response and sends it back in `X-XSRF-TOKEN`.
- **A token that expired with the cookie jar** (a cleared cookie, a new browser): the next response
  brings a new one, so reloading the page fixes it. The front end can treat
  `CSRF_TOKEN_INVALID` as "reload and retry".
- **Test pitfall:** Spring Security's `csrf()` test helper permanently replaces the CSRF repository
  of the application context it runs in. `CsrfProtectionTest`, which checks the real cookie, uses a
  fresh context (`@DirtiesContext`).

## Where it is

- `assofin/.../shared/security/SecurityConfig.java`: `csrf.spa()` and the login exemption.
- `assofin/.../shared/security/csrf/CsrfCookieRepositoryFactory.java`: the cookie.
- `assofin/.../shared/security/handlers/RestAccessDeniedHandler.java`: the 403.
- `assofin-frontend/src/app/core/interceptors/api-interceptors.ts`: `provideApiHttpClient()`.
- Tests: `CsrfProtectionTest`, `UserJourneyTest`, `xsrf.spec.ts`.
