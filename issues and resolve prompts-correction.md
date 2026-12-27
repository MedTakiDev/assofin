# Assofin Boilerplate: Engineering Review, Issues & Fix Prompts

> Scope: the whole repo on branch `setup-role-domain-backend` (Spring Boot 4.1 / Java 21 backend in `assofin/`, Angular 22 + PrimeNG frontend in `assofin-frontend/`, Docker Compose infra at the root).
> Reviewed read-only. No code was changed and nothing was committed.

---

## 0. Review status (updated 2026-11-05, after SEC-05)

> This file is a corrected copy of `issues and resolve prompts.md`. **Nothing was deleted:** every original line is still here, in the same order. Corrections are only added, directly under each heading. Where a correction and the original disagree, the correction wins.

**Checked against:** branch `admin-bootstrap-user-provisioning` at commit `0dc6d1f`, by reading the code, running `./mvnw test` (87 tests pass) and running `ng build` (**it fails**).

**Stickers:** ✅ DONE · 🟡 PARTIAL (the main problem is fixed, work remains) · ⬜ OPEN · 🗑️ OBSOLETE (no longer applies) · ⏸️ DEFERRED (applies only if a feature returns) · ✏️ corrected prompt

**Totals:** 54 done · 0 partial · 2 open · 2 obsolete · 1 deferred (updated 2026-12-27: step 1.7 done, PR #6 merged into `main` as the merge commit `4283ffe`, CI green on `main`, so **Phase 1 and stage C are complete** and only stage D (OPS-03, OPS-04) is left; step 1.7 verified on the real `prod` image and `b223d1f` (e2e cookie checks) pushed, partial until the pull request to `main` is opened and merged; step 1.6 done in `a98f89e`, `POST /users` with no escalation, so stage C1 is complete and only step 1.7 is left of Phase 1; OPS-01 front end done, so OPS-01 is fully done and stage B complete; SEC-02 and HYG-01 checked against the commits and found complete, partial → done; TST-01 front end done, so TST-01 is fully done, stage B7 started; LOG-01 front end done, so LOG-01 is fully done and stage B6 complete; FE-07 done, stage B6 started; FE-04 done, stage B5 complete; AUTH-01 front end done, so AUTH-01 is fully done; FE-01 done, stage B5 started; FE-05 done, stage B4 complete; FE-03 done, stage B4 started; 2026-12-26: SEC-07 done, stage B3 complete; OPS-02 done, stage B2 complete; FE-06 done, SEC-07 unblocked; FE-08 done; FE-02 done; FE-09 done, stage B1 complete; TST-01 done (back end), stage A7 and the back-end plan complete; OPS-01 done (back end); LOG-01 done (back end); SEC-06 done, stage A6 complete; SEC-08 done, AUTH-02 done, AUTH-01 done (back end); 2026-12-25: AUTH-01 partial, AUTH-02 added; SEC-09 done, BUG-05 done; 2026-12-24: BUG-04 done, stage A6 started; PER-03 done, stage A5 complete; BUG-10 done, BUG-09 done; ARC-01 done, stage A5 started; 2026-12-23: ERR-01 done, stage A4 complete; BUG-11 done, PER-04 done, stage A3 complete; 2026-12-15: PER-01 done, ARC-04 done, BUG-01 improvements done, PER-02 done, ARC-02 done, HYG-01 back end done including Spotless; 2026-11-08: CFG-03 and CFG-04 done, OPS-01 partial, new issues OPS-02, OPS-03 and OPS-04 added; 2026-11-07 for CFG-01, CFG-02 and CFG-05)

> **Order of work changed:** back end first, then front end, and Phase 1 is finished last. **Follow [section 8](#8-current-plan-back-end-first-feature-freeze)**, not section 5 or section 7.

### The five most important corrections

1. 🔴 **The frontend does not compile**, since `70fc7f8` and `97ed947`. See [FE-09](#fe-09). Nobody noticed because there is no CI.
2. 🔴 **`POST /users` was never built**, so the application has no way to create a user. See [step 1.6](#phase-1-6). ✅ **Built in `a98f89e` (2026-12-27, stage C1)**, with a rule the prompt didn't have: nobody can give an account a permission they don't hold.
3. ✅ **`SEC-05`'s prompt would have weakened security** if followed as written. Resolved with the corrected prompt in [SEC-05](#sec-05).
4. 🟠 **`SPRING_PROFILES_ACTIVE` falls back to `dev`**, and no issue tracked it. Added to [CFG-01](#cfg-01).
5. 🟠 **Login events never fire**, because `ProviderManager` is built by hand. This blocks [SEC-06](#sec-06) and [LOG-01](#log-01).

### Status of every item


| Item | Status | Current state |
|---|---|---|
| [1.1](#phase-1-1) | ✅ DONE | PR #5 opened from `setup-role-domain-backend`. |
| [1.2](#phase-1-2) | ✅ DONE | `cb93693` Merge pull request #5. |
| [1.3](#phase-1-3) | ✅ DONE | Branch `admin-bootstrap-user-provisioning` exists, 18 commits ahead of `main`. |
| [1.4](#phase-1-4) | ✅ DONE | Removed in `2a5921c`, `6bd7b1e`, `e2c3212`, `70fc7f8`. **But `70fc7f8` broke the frontend build, see FE-09.** |
| [1.5](#phase-1-5) | ✅ DONE | Commits `e6c0248`, `641e42a`, `932eda5`, `6f5d1ae`, `a5c3b50`, with Testcontainers tests. |
| [1.6](#phase-1-6) | ✅ DONE | Postponed to stage C. **Never built.** No endpoint creates users, so only the bootstrap admin can exist. **Update 2026-12-27:** built in `a98f89e` (stage C1): `POST /users` with `user:create`, 201 with a `User` DTO, 400/403/404/409; the role may only grant permissions the caller holds; no `Location` (no `GET /users/{id}`). 416 back-end tests. |
| [1.7](#phase-1-7) | ✅ DONE | Postponed to stage C, the last step of the whole plan. **Update 2026-12-27:** every definition-of-done item checked on the real `prod` image with an empty database (see the sticker); `b223d1f` fixes the e2e cookie checks for production names. **Left:** open the pull request (description ready) and merge it with a merge commit. **Update:** done. PR #6 merged as `4283ffe` (a merge commit: every hash kept), all 14 checks green on the PR and all 11 on `main`; Dependabot started. |
| [SEC-01](#sec-01) | ✅ DONE | Self-registration removed in Phase 1. |
| [SEC-02](#sec-02) | ✅ DONE | Credential prints removed in `97ed947`. Back end finished by LOG-01 (`1687c1b`: no prints left, and the build forbids them). The front end's `console.*` calls remain (LOG-01 front end, stage B6). **Update 2026-12-27:** finished by LOG-01 front end (`5d44610`): `console` only in the console sink and the failed-start line of `main.ts`, and ESLint refuses any other. |
| [SEC-03](#sec-03) | ✅ DONE | Commits `bfadae2`, `a997a15`, `03a69ad`, with `GlobalExceptionHandlerTest` (15 tests). |
| [SEC-04](#sec-04) | ✅ DONE | Commit `3417d4b`, with 31 cookie tests. |
| [SEC-05](#sec-05) | ✅ DONE | Commit `0dc6d1f`, with 30 new tests. |
| [SEC-06](#sec-06) | ✅ DONE | `25bb7ab`: failed logins limited per email and per address, requests to login and refresh per address, in Redis; 429 with `Retry-After` before the password check; same answer for unknown emails. Completes stage A6. |
| [SEC-07](#sec-07) | ✅ DONE | `0ec3be7`: `csrf.spa()` with a readable `XSRF-TOKEN` cookie (`Path=/`), only `/auth/login` exempt, 403 `CSRF_TOKEN_INVALID`; Angular `withXsrfConfiguration`; ADR 0001. 393 back-end tests, 40 front-end. |
| [SEC-08](#sec-08) | ✅ DONE | All three steps were already in the code (Phase 1, `a97068c`, `db3bf4e`); checked and closed 2026-12-26. The server's `--requirepass` was measured: hidden from `ps`, visible only in `docker inspect`, like every env var (accepted, commented in `compose.yaml`). |
| [SEC-09](#sec-09) | ✅ DONE | `01d61bd`: key checked once at startup, `iss`/`aud` required, `jti`, 30s skew, identity-only claims, `Clock`. Refresh tokens in AUTH-01. |
| [BUG-01](#bug-01) | ✅ DONE | Auditing works (`e6c0248`). Improvements done in `bbbeda6`: `AuditableEntity`, `Instant`, a `Clock`-backed time source, `createdBy`/`updatedBy`. |
| [BUG-02](#bug-02) | ✅ DONE | `RoleInitializer` + `AdminUserInitializer`, tested. |
| [BUG-03](#bug-03) | ✅ DONE | Fixed for system roles (`641e42a`), proven by a test. The validation gap moved to BUG-10 is closed (`4b16225`). |
| [BUG-04](#bug-04) | ✅ DONE | `a5c3b50` (root cause), `f62446b`: `AuthenticatedUser` principal, narrow filter catch, disabled/locked users refused, open-in-view off. |
| [BUG-05](#bug-05) | ✅ DONE | `14c65e1`: `/users/me` returns `RoleSummaryDTO` (name, sorted permissions), `UserMapper`, strict JSON test, Angular DTO aligned. |
| [BUG-06](#bug-06) | ⏸️ DEFERRED | No mail is sent today. Applies only when mail returns. |
| [BUG-07](#bug-07) | 🗑️ OBSOLETE | The activation flow was removed in Phase 1. |
| [BUG-08](#bug-08) | ✅ DONE | Fixed in `8092269`. The ArchUnit rule moves to ARC-02. |
| [BUG-09](#bug-09) | ✅ DONE | `065ac4d`: `GET /roles` works without parameters, whitelisted sort, shared `PageResponse<T>`. N+1 fixed by PER-03 (`10a1468`). |
| [BUG-10](#bug-10) | ✅ DONE | `4b16225`: PATCH semantics, role-name rules, `DELETE /roles/{id}`, system roles protected (V3 `system` column). |
| [BUG-11](#bug-11) | ✅ DONE | `157a6d5`: `BusinessException` hierarchy, one handler using the catalog status, no generic exceptions in services (ArchUnit). |
| [ERR-01](#err-01) | ✅ DONE | `ae36534`: RFC 9457 Problem Details everywhere (401/403 included), stable string codes, OpenAPI schema, Angular `ApiProblem`. |
| [PER-01](#per-01) | ✅ DONE | Flyway `V1__init_schema.sql`, `ddl-auto: validate` in every profile, `show-sql` gone from prod. Tests run the real migrations. |
| [PER-02](#per-02) | ✅ DONE | `166271b`: one sequence per table, safe `equals`/`hashCode`, unique grants, `@Version` with a 409. `LocalDate` → `Instant` moved to the BUG-01 improvements. |
| [PER-03](#per-03) | ✅ DONE | `10a1468`: `GET /roles` costs 3 statements for any page size (was 30 for 20 roles); per-request user load kept, proven to be one query. |
| [PER-04](#per-04) | ✅ DONE | `c4abc23`: transactions on every service method, batched permission sync, JDBC batching, two ArchUnit rules. |
| [ARC-01](#arc-01) | ✅ DONE | `327c94b`: `PermissionProvider` beans, one format `role:read` (V2 keeps grants), `@RequiresPermission`, `ProductPermissions` gone. |
| [ARC-02](#arc-02) | ✅ DONE | `47b3f2e`. `shared/`, `bootstrap/`, no `infrastructure/`; `/roles`; 9 ArchUnit rules. The cycle exception left for ARC-01 is removed (`327c94b`). |
| [ARC-03](#arc-03) | 🗑️ OBSOLETE | Redis was removed. **Keep the lesson when it returns.** |
| [ARC-04](#arc-04) | ✅ DONE | `bed3daf`: LDAP fields removed, email normalized, one password policy (12 characters to 72 bytes), `DelegatingPasswordEncoder`. |
| [CFG-01](#cfg-01) | ✅ DONE | `104930f`, with the simple approach. `ddl-auto`/`show-sql` in prod left to PER-01, now done. |
| [CFG-02](#cfg-02) | ✅ DONE | `687e7c1`. Secret scanning handed over to OPS-01. |
| [CFG-03](#cfg-03) | ✅ DONE | `f22721d` and `a97068c`. Images pinned, healthchecks, ports on `127.0.0.1`. Backend and frontend services handed over to OPS-01 step 1. |
| [CFG-04](#cfg-04) | ✅ DONE | `10a38c5`. Mail copy, subjects and `FRONTEND_BASE_URL` handed over to BUG-06. |
| [CFG-05](#cfg-05) | ✅ DONE | `60afa07`. Coverage threshold to TST-01, Spotless binding to HYG-01. |
| [OPS-01](#ops-01) | ✅ DONE | CI in `89b6016`; the rest in `fb3174a`: back-end image (digest-pinned, non-root, healthcheck) built by CI, Actuator on port 8081 with its own security chain, graceful shutdown, Hikari limits, OpenAPI metadata, README. Front-end image in B7, front-end CI in OPS-02. Front end `fd0681c` (2026-12-27): the front end's image (nginx-unprivileged, uid 101, digest-pinned), `/api/` proxied to `API_UPSTREAM` with the port kept in `Host`, CSP and security headers, caching, healthcheck; CI builds it, refuses root, and runs the e2e tests against it. |
| [LOG-01](#log-01) | ✅ DONE | Back end `1687c1b`: request id everywhere, `AUDIT` trail from security events, ECS JSON in production, password-free DTOs, ArchUnit + Checkstyle print bans. Front end `5d44610`: `LoggerService` with sinks and cleaned data, `X-Request-Id` on every API call, every failed call and uncaught error logged, no `console.*` outside the sink and `main.ts`. |
| [TST-01](#tst-01) | ✅ DONE | `cb61425`: end-to-end `UserJourneyTest` (real server, browser-like cookie jar) and a JaCoCo minimum in `verify` (90 % lines, 75 % branches). 383 tests, 95.9 % / 80.8 % covered. Front end `ccbb637`: the CLI stubs replaced by real specs, a coverage gate (90 % statements, functions, lines; 85 % branches), six Playwright tests against the real back end, run on CI; they found and fixed a sign-in click bug. |
| [HYG-01](#hyg-01) | ✅ DONE | Back end done: `6e699df` (dead code, `assert`, login returns 200), `6d4f8de` + `b61269c` (Spotless check in `verify`, `.gitattributes`). Front end remains (stage B6). **Update 2026-12-27:** the front-end items were done by later issues: Prettier scripts (FE-08 `52c543b`), the `title` signal removed (FE-07 `05ccb50`), `auth.service.ts` rewritten (FE-01 `929696b`) with unused code refused by ESLint, `console.*` replaced (LOG-01 `5d44610`); `.editorconfig` there since `548f6d3`. |
| [FE-01](#fe-01) | ✅ DONE | `929696b`: `login()` loads the profile before emitting (no more loop); `checkSession()` never errors, remembers only a 401, shares one request; `logout()` clears in `finalize`; `MainLayout` leaves on session end. 85 front-end tests. Follow-up `92e6c17`: `src/testing/auth-fixtures.ts`, left out of `929696b`. |
| [FE-02](#fe-02) | ✅ DONE | `0e3452a`: `strict`, `noUncheckedIndexedAccess`, `strictTemplates`, `strictStandalone`, extended diagnostics as errors; no `any` left; `ApiProblem.requestId`. The code was already strict-clean; probes confirmed each flag. |
| [FE-03](#fe-03) | ✅ DONE | `da60ed9`: `errorInterceptor` rethrows an `ApiProblem` for every failure; toasts only for 0, 401 (when signed in), 403, 408, 429, 5xx; `SKIP_GLOBAL_ERROR` (login); one inline login message; texts keyed by code. 71 front-end tests. i18n of the texts in FE-07. |
| [FE-04](#fe-04) | ✅ DONE | `8266daa`: `APP_PATHS`, `guestGuard` on `/auth`, `authGuard` with a checked `returnUrl` (no open redirect), `permissionGuard` from typed route data, home/403/404 pages, `*appHasPermission`. 130 front-end tests. |
| [FE-05](#fe-05) | ✅ DONE | `225d4fe`, `d380204`: contract committed at `docs/api/openapi.json` and guarded by `OpenApiContractTest`; front-end types generated from it (`generate:api`/`check:api`, CI); public schema names, `@PermissionValues`, real status codes. 400 back-end tests, 75 front-end. |
| [FE-06](#fe-06) | ✅ DONE | `7e563b3`: `joinApiUrl`, `patch()`, `API_PATH`, validated config, `API_INTERCEPTORS` (credentials → error → timeout), dev proxy (same origin). 21 new tests. |
| [FE-07](#fe-07) | ✅ DONE | `05ccb50` + `61142d2`: English, French, Arabic (RTL) with Transloco; the signed-in shell (user, sign-out, navigation by permission); translated page titles; favicon. Logger left to [LOG-01](#log-01). 157 front-end tests. **Update:** the logger came with LOG-01 (`5d44610`). |
| [FE-08](#fe-08) | ✅ DONE | `52c543b`: angular-eslint (a11y, `no-console`, `no-explicit-any`), Prettier scripts and a one-time format, husky + lint-staged, project README, focus after navigation, live login error. `test:ci` waits for the specs (B7). |
| [FE-09](#fe-09) | ✅ DONE | `4eb0b1b`: `ng build` passes again (imports restored, nested form removed). `ng test` still fails on CLI stubs (TST-01, B7). Inline login error and input icons left as found. **Update:** `ng test` green since OPS-02 (`943be88`), the stubs replaced in TST-01 (`ccbb637`); the login error shown since FE-08 (`52c543b`); the input icons fixed in TST-01 (`ccbb637`). |
| [AUTH-01](#auth-01) | ✅ DONE | Back end `db3bf4e` + corrections `6662806`: rotated refresh tokens in Redis, losing tab 204, honest logout 503 (AUTH-02 replaced the token format). Front end `70bb605`: silent refresh on 401, one shared refresh, one retry, a 503/429 refresh is not a sign-out. 96 front-end tests. |
| [AUTH-02](#auth-02) | ✅ DONE | `bd28e2b`: refresh token = signed, versioned JWT (own key); one Redis record per session (100 rotations: 1 record, 1 index entry); user checked before the rotation; cookie gets the time left. Small follow-ups listed in the sticker. |
| [OPS-02](#ops-02) | ✅ DONE | `943be88`: `frontend-ci.yml` (lint, format, tests with coverage, build; OSV scan), `.nvmrc`, Dependabot npm with Angular grouped. 19 vulnerabilities fixed, 3 unreachable ones excepted. Test suite green (38). First GitHub run after the push. **Update:** runs on every push since; it gained the end-to-end job (TST-01 `ccbb637`), which tests the front end's image since OPS-01 (`fd0681c`). |
| [OPS-03](#ops-03) | ⬜ OPEN | **New. CD for the back end.** Stage D, needs a target server. |
| [OPS-04](#ops-04) | ⬜ OPEN | **New. CD for the front end.** Stage D, after OPS-03. |

---

## 1. Overall rating

| Area | Score /10 | Comment |
|---|---|---|
| Project structure / modularity | **6.5** | Package-by-feature (`auth`, `role`, `user`, `permission`), a port/adapter for the token store, and clean Angular `core / features / layouts` folders. Let down by catch-all packages (`handler`, `infrastructure`) and by infrastructure code that hard-codes domain enums. |
| Security | **3** | Good ideas (HttpOnly cookie, hashed activation tokens, method security). Several critical defects, though: every new user becomes ADMIN, passwords go to stdout, error messages leak internals, and `secure(false)` is hard-coded. |
| Correctness | **3.5** | Several runtime bugs on the main paths: JPA auditing isn't enabled, roles aren't seeded, the authority string is double-prefixed, lazy loading runs outside a transaction, and the frontend login loops back to the login page. |
| Error handling & API contract | **4** | A central handler and an error-code catalog exist, but HTTP statuses don't match the catalog, the generic handler catches `AccessDenied` and returns 500, there's no domain exception hierarchy, and the API returns entities. |
| Persistence | **3.5** | `ddl-auto: update` in prod, no migrations, mixed ID strategies, fragile `equals/hashCode`, N+1 queries. |
| Configuration / DevOps | **3.5** | Env-driven config is a good start. But profiles disagree, env var names drift, prod has no Dockerfile, there's no CI, no health checks, and compose files are duplicated. |
| Testing | **1** | One `contextLoads` test that needs live Postgres and Redis. The frontend specs are the CLI-generated "should create" stubs. |
| Code hygiene | **4.5** | Lots of commented-out code, `System.out`/`console.log`, `printStackTrace`, unused imports and classes, typos, leftover text from another project ("Avalon Odyssey"). |
| Frontend architecture | **5.5** | Modern stack (standalone components, signals, functional guards and interceptors, lazy routes, path aliases, a repository layer). But TypeScript `strict` is off, the DTOs don't match the backend, guards are broken or inverted, and the i18n files are empty and never wired up. |

### **Overall: about 4 / 10 against an enterprise-grade standard. It's a promising draft, not yet a reusable boilerplate.**

**Verdict.** The *architecture intent* is senior-level: feature packages, a permission contract interface (`PermissionDefinition`), a Redis token store behind a port, cookie-based JWT, a signal-based auth store, a repository → service → component split on the frontend. The *execution* isn't production-safe yet. A boilerplate gets copied into every future project, so its defects multiply. Fix the 🔴 Critical and 🟠 High items before reusing it anywhere.

### What is already good (keep it)
- Feature-oriented backend packages, and DTOs written as Java `record`s with Bean Validation.
- `ActivationTokenStore` interface plus `RedisActivationTokenStore` adapter. Tokens come from `SecureRandom`, only the **SHA-256 hash** is stored, and they have a TTL. That's a good design.
- `PermissionDefinition` plus per-domain permission enums, synced to the DB at startup.
- `Role.replacePermissions()` updates permissions as a diff instead of delete-all and re-insert.
- JWT in an `HttpOnly`, `SameSite=Strict` cookie, a stateless session, and custom JSON `AuthenticationEntryPoint` / `AccessDeniedHandler`.
- `@ConfigurationProperties` for CORS, JWT and the frontend URL.
- Angular: standalone components, signals, `inject()`, functional `CanMatchFn` guards and `HttpInterceptorFn`, lazy `loadComponent`/`loadChildren`, `@core/*` and `@auth/*` path aliases, env vars through `@ngx-env`.

---

## 2. Issue index

Severity: 🔴 Critical (security hole or broken main flow) · 🟠 High · 🟡 Medium · 🔵 Low / hygiene

> **Phase 1 impact** (see [section 3](#phase-1)): resolves SEC-01 and BUG-02; pulls in BUG-01 and BUG-03 as prerequisites; makes BUG-07 and ARC-03 obsolete; shrinks BUG-06, SEC-06, SEC-08, FE-05 and FE-07.

| ID | Sev | Title |
|---|---|---|
| [SEC-01](#sec-01) | 🔴 | Every registered user gets `ROLE_ADMIN` |
| [SEC-02](#sec-02) | 🔴 | Plain-text credentials logged (backend `System.out` + frontend `console.log`) |
| [SEC-03](#sec-03) | 🔴 | Generic exception handler leaks internal messages and hides `AccessDenied` as 500 |
| [SEC-04](#sec-04) | 🟠 | Cookie `secure(false)` hard-coded in 3 places; cookie max-age not tied to JWT expiry |
| [SEC-05](#sec-05) | 🟠 | Swagger and a non-existent `/ldap/**` are public in every profile |
| [SEC-06](#sec-06) | 🟠 | No brute-force protection or rate limiting on `/auth/login`, `/auth/register`, activation |
| [SEC-07](#sec-07) | 🟡 | CSRF disabled while using cookie auth (relies only on SameSite) |
| [SEC-08](#sec-08) | 🟡 | Redis password length logged at startup; Redis password passed on the healthcheck command line |
| [SEC-09](#sec-09) | 🟡 | JWT: no issuer/audience, no revocation/refresh strategy, no startup check of key strength |
| [BUG-01](#bug-01) | 🔴 | JPA auditing not enabled: `createdDate NOT NULL` inserts fail for Role/RolePermission |
| [BUG-02](#bug-02) | 🔴 | Roles are never seeded: registration throws on a fresh DB; nobody can get role permissions |
| [BUG-03](#bug-03) | 🔴 | Authority string double-prefixed: `"ROLE_" + "ROLE_ADMIN"` = `ROLE_ROLE_ADMIN` |
| [BUG-04](#bug-04) | 🔴 | `User.getAuthorities()` touches LAZY `role` outside a transaction (login/JWT filter) |
| [BUG-05](#bug-05) | 🔴 | `/users/me` returns the JPA `Role` entity (lazy proxy serialization, data leak, contract mismatch) |
| [BUG-06](#bug-06) | 🟠 | `@Async` without `@EnableAsync`; mail failure after the user is saved leaves orphan accounts |
| [BUG-07](#bug-07) | 🟠 | Activation flow is non-atomic (validate → save → consume), is a GET with side effects, and has no resend |
| [BUG-08](#bug-08) | 🟠 | Wrong `@Param` import (`io.lettuce...`) in `RoleRepository` |
| [BUG-09](#bug-09) | 🟠 | `RolePageRequestDTO` `@Min(20)` on `size`, and `page`/`size` default to 0 → every call without params is a 400 |
| [BUG-10](#bug-10) | 🟠 | `UpdateRoleRequestDTO` has `@NotNull` on all fields while the endpoint is PATCH |
| [BUG-11](#bug-11) | 🟡 | `IllegalArgumentException` used for business errors → 500 instead of 409/400 |
| [ERR-01](#err-01) | 🟠 | Error contract: HTTP status ignores `BusinessErrorCodes.httpStatus`, typo `exceptionDec`, no RFC 9457 ProblemDetail, missing handlers |
| [PER-01](#per-01) | 🟠 | `ddl-auto: update` (and `show-sql`) in prod; no Flyway/Liquibase |
| [PER-02](#per-02) | 🟡 | Mixed ID generation strategies; `Permission.equals/hashCode` on mutable `id`; `LocalDate` audit fields |
| [PER-03](#per-03) | 🟡 | N+1 queries when listing roles and building authorities; JWT filter hits the DB on every request |
| [PER-04](#per-04) | 🟡 | Spring vs Jakarta `@Transactional` mixed; missing transactions at service boundaries |
| [ARC-01](#arc-01) | 🟠 | `PermissionRegistry` hard-codes domain enums (infrastructure depends on domains); test enum `ProductPermissions` ships in `main` |
| [ARC-02](#arc-02) | 🟡 | Package layout inconsistencies (`handler`, `infrastructure`, interface in `entity` package, singular/plural routes) |
| [ARC-03](#arc-03) | 🟡 | Redundant custom Redis config shadows Spring Boot auto-config |
| [ARC-04](#arc-04) | 🟡 | `User` entity design: email is username, `username = "first last"`, unused LDAP fields, `@Builder` on entities |
| [CFG-01](#cfg-01) | 🟠 | Profile configs drift (prod file titled "dev", wrong host, different env names, hard-coded port, SMTP auth always on) |
| [CFG-02](#cfg-02) | 🟠 | `.env` handling: Spring never loads `.env`; inline comments and spaces corrupt values; wrong comment on expiry; stale `.gitignore` paths |
| [CFG-03](#cfg-03) | 🟡 | `compose.example.yaml` duplicates and drifts from `compose.yaml`; `spring-boot-docker-compose` overlaps manual config |
| [CFG-04](#cfg-04) | 🟡 | Hard-coded sender/subject from another project, CORS placeholder origin, context-path trailing slash |
| [CFG-05](#cfg-05) | 🟡 | `pom.xml`: both springdoc **webmvc and webflux** starters; empty metadata placeholders; no quality plugins |
| [OPS-01](#ops-01) | 🟠 | No Dockerfiles, no CI pipeline, no Actuator/health, no structured logging, no root README |
| [LOG-01](#log-01) | 🟠 | No logging strategy: SLF4J + structured logs, correlation id, audit trail, frontend `LoggerService`, `no-console` / ArchUnit / Checkstyle guardrails (remaining SEC-02 scope) |
| [TST-01](#tst-01) | 🟠 | Essentially zero tests; the only test needs live infra |
| [HYG-01](#hyg-01) | 🔵 | Commented-out code, unused classes/imports/fields, `printStackTrace`, TODOs, typos |
| [FE-01](#fe-01) | 🔴 | Login loop: session state cached as "unauthenticated" and never refreshed after login |
| [FE-02](#fe-02) | 🟠 | TypeScript `strict` mode and `strictTemplates` disabled |
| [FE-03](#fe-03) | 🟠 | Error handling chain broken: `ApiService` unwraps errors, components read wrong fields, `notificationService.show(string)` |
| [FE-04](#fe-04) | 🟠 | Guards: `reverseAuthGuard` inverted and unused; redirects to non-existent `/dashboard` and `/login` |
| [FE-05](#fe-05) | 🟠 | Frontend/backend contract mismatch (permissions format, profile shape, register DTO, id type, signup response) |
| [FE-06](#fe-06) | 🟡 | `ApiService` bugs: broken trailing-slash regex, hard-coded `api/v1` duplicated with backend context path, no `patch`, timeout config unused |
| [FE-07](#fe-07) | 🟡 | Incomplete features: empty signup form, no activation page, empty i18n files not wired, empty `LoggerService`, missing image |
| [FE-08](#fe-08) | 🟡 | Tooling: no ESLint, no Prettier script, undeclared dependency `@primeicons/angular`, nested `<form>`, default title/favicon |

---

<a id="phase-1"></a>
## 3. Phase 1: Closed registration, bootstrapped admin, admin-provisioned users

> **Decision.** For now there is **no public self-registration**. On startup the application creates the `ADMIN` role, which holds every permission, and one default admin account. From then on, only users holding the `user::create` permission (the admin, at first) can create accounts, through `POST /users`. The email activation flow and Redis are removed because nothing uses them any more.

**Resolves:** [SEC-01](#sec-01) (nobody can self-assign a role any more) and [BUG-02](#bug-02) (roles and grants are seeded at startup).
**Also requires in the same branch:** [BUG-01](#bug-01). `Role.createdDate` is `NOT NULL` and auditing is off, so seeding the `ADMIN` role fails without it. Applying [BUG-03](#bug-03) here is strongly recommended because the seeded role names decide the authority strings.
**Makes obsolete or shrinks:** [BUG-07](#bug-07) (activation flow is gone), [ARC-03](#arc-03) (Redis config is gone), the Redis half of [SEC-08](#sec-08), the `/auth/register` and activation parts of [SEC-06](#sec-06), [BUG-06](#bug-06) (no mail is sent during registration any more), the register DTO part of [FE-05](#fe-05), and the signup/activation parts of [FE-07](#fe-07).

### Phase 1 at a glance

| Step | What | Output |
|---|---|---|
| [1.1](#phase-1-1) | Open a PR `setup-role-domain-backend` → `main` | PR URL |
| [1.2](#phase-1-2) | Merge the PR, sync local `main` | `main` contains the role domain work |
| [1.3](#phase-1-3) | Create branch `admin-bootstrap-user-provisioning` | Clean branch off `main` |
| [1.4](#phase-1-4) | Remove self-registration, activation and Redis | App starts without Redis; `/auth/register` gone |
| [1.5](#phase-1-5) | Bootstrap permissions → `ADMIN` role (all permissions) → default admin user | Fresh DB starts with a working admin |
| [1.6](#phase-1-6) | `POST /users` (controller → service → repository), guarded by `user::create` | Admin creates the other accounts |
| [1.7](#phase-1-7) | Verify, then PR the branch to `main` | Phase 1 done |

Each step is one commit, or a small group of commits, so the PR can be reviewed step by step.

---

<a id="phase-1-1"></a>
### 1.1 Open a pull request to `main`

> **✅ DONE** · PR #5 opened from `setup-role-domain-backend`.


The current branch `setup-role-domain-backend` holds the role/permission domain work and the latest review fixes. Merge it first so Phase 1 starts from a clean `main`.

**Before opening it:** decide whether the two review files (`issues and prompts.md`, `issues and resolve prompts.md`) belong in the repo. If they do, move them to `docs/review/` and commit them. If they don't, add them to `.gitignore`. Don't leave them untracked across branch switches.

**Prompt:**
```
In the repo root (branch setup-role-domain-backend):
1. Run `git status` and make sure only intended changes are present. Run the backend build
   (`cd assofin && ./mvnw -q verify`) and the frontend build (`cd assofin-frontend && npm run build`)
   and report failures instead of hiding them.
2. Push the branch: `git push -u origin setup-role-domain-backend`.
3. Open a PR to main with the GitHub CLI:
   gh pr create --base main --head setup-role-domain-backend \
     --title "Role domain backend: roles, permissions, exception handling, frontend audit fixes" \
     --body "<summary of the commits since main: git log --oneline main..HEAD>"
4. Print the PR URL. Do not merge yet.
```

---

<a id="phase-1-2"></a>
### 1.2 Merge the pull request to `main`

> **✅ DONE** · `cb93693` Merge pull request #5.


**Prompt:**
```
1. Check the PR is mergeable and checks (if any) are green: `gh pr view --json mergeable,statusCheckRollup`.
2. Merge with a merge commit (consistent with previous PRs, e.g. #4):
   gh pr merge <PR_NUMBER> --merge --delete-branch
3. Sync locally:
   git checkout main && git pull --ff-only origin main
4. Confirm `git log --oneline -5` shows the merge commit.
```

---

<a id="phase-1-3"></a>
### 1.3 Create the Phase 1 branch

> **✅ DONE** · Branch `admin-bootstrap-user-provisioning` exists, 18 commits ahead of `main`.


**Branch name:** `admin-bootstrap-user-provisioning`. It follows the existing kebab-case style (`setup-role-domain-backend`, `implement-cookie-based-authentication`) and names both halves of the change: the admin created at bootstrap and the admin-driven user provisioning.
Alternatives if you adopt prefixes later: `feature/admin-provisioned-accounts`, `feature/closed-registration-admin-bootstrap`.

```
git checkout main && git pull --ff-only
git checkout -b admin-bootstrap-user-provisioning
```

---

<a id="phase-1-4"></a>
### 1.4 Remove self-registration, account activation and Redis

> **✅ DONE** · Removed in `2a5921c`, `6bd7b1e`, `e2c3212`, `70fc7f8`. **But `70fc7f8` broke the frontend build, see FE-09.**

**Correction:**
- The step's verification (`npm run build` passes) was never met. `70fc7f8` removed the `LoginForm` import from `LoginPage`, so the frontend has not compiled since. See [FE-09](#fe-09).
- Kept on purpose by step 10: `MailService`, `EmailTemplateName`, `templates/activate_account.html`. They are unused today.
- **Decision changed since this step:** Redis was removed because nothing used it. It comes back with refresh tokens, for a concrete reason, see [AUTH-01](#auth-01).


**Where (current code):**
- `auth/controller/AuthenticationController.java`: `register(...)` (`POST /auth/register`) and `activateAccount(...)` (`GET /auth/activate-account`).
- `auth/service/AuthenticationService.java`: `register(...)`, `activateAccount(...)`, `sendActivationEmail(...)` and the dependencies used only by them (`MailService`, `FrontendProperties`, `ActivationTokenService`, `UserRepository`).
- `user/service/UserService.java`: `saveUser(RegistrationRequestDTO)`, the registration-specific "repository-side" write. `UserRepository` has no register-only method. Keep `existsByEmail` and `findByEmail`, because step 1.6 and login still need them.
- `auth/dto/request/RegistrationRequestDTO.java`, `auth/dto/response/RegistrationResponseDTO.java`.
- `auth/activation/` (`ActivationTokenService`, `ActivationTokenStore`).
- `infrastructure/redis/` (`RedisConfig`, `RedisProperties`, `RedisActivationTokenStore`, `components/RedisDebugConfig`).
- `pom.xml`: `spring-boot-starter-data-redis`. `application-dev.yml` / `application-prod.yml`: `spring.data.redis.*`. `application.yml`: `application.frontend.activation-url` (`FRONTEND_ACTIVATION_URL`).
- Root `compose.yaml` **and** `compose.example.yaml` (there is no `docker-compose.yml`): the `redis` service and the `redis-data` volume. Root `.env` / `.env.example`: `REDIS_*` variables.
- `SecurityConfig`: `/auth/**` is `permitAll`, which is broader than needed once register and activate are gone.

**Prompt:**
```
Context: Spring Boot backend in assofin/ (base package com.association.assofin), compose files at
the repo root. Public self-registration and email activation are being removed: accounts will be
created by an administrator (a later step adds POST /users). Delete the code rather than commenting
it out; git history is the archive. Do not touch unrelated code.

A. Registration endpoint and logic
   1. AuthenticationController: delete register(...) (POST /auth/register) and activateAccount(...)
      (GET /auth/activate-account). Remove the now-unused UserService field and the
      `throws MessagingException` / jakarta.mail imports.
   2. AuthenticationService: delete register(...), activateAccount(...), sendActivationEmail(...)
      and the fields only they used (MailService, FrontendProperties, ActivationTokenService,
      UserRepository). Keep authenticate(...) working unchanged.
   3. UserService: delete saveUser(RegistrationRequestDTO) and the RoleEnum.ROLE_ADMIN lookup.
      Keep existsByEmail/findByEmail in UserRepository (still needed).
   4. Delete auth/dto/request/RegistrationRequestDTO and auth/dto/response/RegistrationResponseDTO.

B. Activation token approach
   5. Delete the package auth/activation (ActivationTokenService, ActivationTokenStore).
   6. Delete the package infrastructure/redis entirely (RedisConfig, RedisProperties,
      RedisActivationTokenStore, components/RedisDebugConfig). Remove any
      @EnableConfigurationProperties / @ConfigurationPropertiesScan reference to RedisProperties.
   7. Remove FrontendProperties.activationUrl and the application.frontend.activation-url property
      (delete FrontendProperties if it becomes empty, plus its registration).
   8. pom.xml: remove spring-boot-starter-data-redis (and any lettuce/redis test dependency).
   9. application-dev.yml / application-prod.yml: remove the spring.data.redis block.
      If an auto-config exclusion is needed for tests, add none; Redis must simply be absent.
   10. Mail: leave the mail module (MailService, templates, spring-boot-starter-mail, maildev) in
       place but unused by auth. It will serve future "account created / reset password" emails.
       Delete only templates/activate_account.html and EmailTemplateName.ACTIVATION_ACCOUNT if that
       leaves the code compiling; otherwise leave them and add a TODO referencing this step.

C. Infrastructure
   11. compose.yaml and compose.example.yaml: remove the redis service, its healthcheck and the
       redis-data volume. Remove REDIS_* variables from .env.example (and tell me to remove them
       from my local .env; do not edit .env yourself).

D. Security surface
   12. SecurityConfig: replace the "/auth/**" permitAll with exactly "/auth/login" and
       "/auth/logout" so a future /auth endpoint is not public by accident.

E. Frontend (assofin-frontend/), so the UI does not call a dead endpoint
   13. Remove the signup route from app.routes.ts, the signup-form component, register-request.dto.ts,
       and the register(...) methods in core/auth/repositories/auth.repository.ts and
       core/auth/services/auth.service.ts. Remove any "Create account" link from the login page.

Verification:
   - `grep -rniE "redis|activation|RegistrationRequest|/register" assofin/src assofin-frontend/src compose*.yaml`
     returns nothing (except mail template leftovers explicitly kept in step 10).
   - `cd assofin && ./mvnw -q verify` passes and the app starts with only Postgres running.
   - POST /auth/register now returns 401/404 (not 2xx). `cd assofin-frontend && npm run build` passes.
Commit message: "remove self-registration, email activation and redis".
```

---

<a id="phase-1-5"></a>
### 1.5 Application bootstrap: permissions → `ADMIN` role with all permissions → default admin user

> **✅ DONE** · Commits `e6c0248`, `641e42a`, `932eda5`, `6f5d1ae`, `a5c3b50`, with Testcontainers tests.


**Design:**
- Three idempotent `ApplicationRunner`s in one package `infrastructure/bootstrap`, run in a fixed order:
  1. `PermissionInitializer` (exists, gets `@Order(1)`): syncs every `PermissionDefinition` from the registry into `permission`.
  2. `RoleInitializer` (`@Order(2)`): ensures the system roles exist. `ADMIN` is granted **every** permission in the registry, add-missing-only, so a permission added in code later reaches the admin at the next startup without wiping manual changes. `USER` is created with no permissions.
  3. `AdminUserInitializer` (`@Order(3)`): if **no user holds the `ADMIN` role**, it creates one from configuration.
- Role names are stored **without** the `ROLE_` prefix (`ADMIN`, `USER`), and `User.getAuthorities()` adds `ROLE_` once. This fixes [BUG-03](#bug-03).
- The admin credentials come from env vars, never from code. The password is never logged.

**Prompt:**
```
Context: Spring Boot backend in assofin/. Self-registration was removed (step 1.4). The application
must now bootstrap itself on an empty database: permissions, an ADMIN role holding all permissions,
and a default admin user. Prerequisite (do it first, in this branch): enable JPA auditing as described
in BUG-01, because Role.createdDate is NOT NULL and Role inserts fail without auditing.

1. System roles
   - Replace role/RoleEnum (which implements GrantedAuthority and stores "ROLE_ADMIN") with
     role/SystemRole { ADMIN, USER }, a plain enum. Persist role names without the "ROLE_" prefix.
   - User.getAuthorities(): emit "ROLE_" + role.getName() exactly once, plus one authority per
     permission name. Remove every remaining reference to RoleEnum.

2. User permissions (needed so the admin can be granted, and step 1.6 can check, user management)
   - Create user/permissions/UserPermissions implements PermissionDefinition with
     CREATE("user::create"), READ("user::read"), UPDATE("user::update"), DELETE("user::delete"),
     matching the "role::create" style of RolePermissions.
   - Register UserPermissions in PermissionRegistry (replace the commented UserPermission line).
   - Add userCreate()/userRead()/userUpdate()/userDelete() to PermissionExpressions ("permissions" bean).

3. Bootstrap properties
   - Create a validated @ConfigurationProperties record "application.bootstrap.admin" with
     email (@Email @NotBlank), password (@NotBlank, min 12), firstname, lastname (defaults "System",
     "Administrator"). Bind from ADMIN_EMAIL, ADMIN_PASSWORD, ADMIN_FIRSTNAME, ADMIN_LASTNAME in
     application.yml. Add these to .env.example with placeholder values and a comment that the
     password must be changed in every real environment. Do not edit .env.

4. Initializers (package infrastructure/bootstrap; move PermissionInitializer there)
   - PermissionInitializer: add @Order(1). Keep its logic.
   - RoleInitializer implements ApplicationRunner, @Order(2), @Transactional:
       * for each SystemRole, create the role if roleRepository.existsByName(name) is false;
       * ADMIN: load all Permission rows for the registry values and add the missing ones only
         (do not remove extra grants; document this choice in Javadoc);
       * USER: no permissions by default.
   - AdminUserInitializer implements ApplicationRunner, @Order(3), @Transactional:
       * if userRepository.existsByRole_Name("ADMIN") → log INFO "Admin account present, skipping" and return;
       * if a user already exists with the configured email but is not ADMIN → throw
         IllegalStateException with a clear message (fail fast, never silently promote);
       * otherwise create the user: email, firstname, lastname, password = passwordEncoder.encode(...),
         role = ADMIN, enabled = true, accountLocked = false;
       * log INFO "Bootstrap admin created: <email>". NEVER log the password.
   - Concurrency: rely on the unique constraints (role.name, permission.name, user.email) and catch
     DataIntegrityViolationException in each initializer, treating it as "another instance did it".
   - If the admin properties are missing while no admin exists, startup must fail with a message
     naming the missing env vars (no hard-coded fallback credentials).

5. Repositories
   - UserRepository: add boolean existsByRole_Name(String roleName).
   - RoleRepository: keep findByName; also fix the wrong @Param import (BUG-08) while here.

6. Tests (Testcontainers Postgres, @SpringBootTest)
   - Empty DB → after startup: every registry permission exists; ADMIN holds all of them; USER holds none;
     exactly one admin user exists, enabled, with a BCrypt password.
   - Restarting (running the runners a second time) creates no duplicates.
   - The bootstrap admin can POST /auth/login and then GET /role (200).
Commit message: "bootstrap admin role with all permissions and default admin user".
```

---

<a id="phase-1-6"></a>
### 1.6 Create-user endpoint: `POST /users`

> **✅ DONE** (2026-12-27, stage C1; open until then) · **Never built** until then. No endpoint created users, so only the bootstrap admin could exist. See [section 8](#8-current-plan-back-end-first-feature-freeze).
> **Before (kept for the record):** ⬜ OPEN · POSTPONED to stage C · **Never built.** No endpoint creates users, so only the bootstrap admin can exist.
>
> **Done in `a98f89e`** (13 files, +656 / −25). Full build: **416 tests** pass (401 before + 15), coverage 95.4 % lines and 78.9 % branches (gate 90 / 75), then Checkstyle and formatting. Explained in `realized tasks explanation.md`. First committed as `8ddb07a` with the previous docs commit's message copied by mistake (`docs: close OPS-01 …`, as in `1d34f7f`); reworded with `git commit --amend` and force-pushed as `a98f89e`, same content (no diff between the two).
>
> **Already done before C1, by other issues** (most of the correction below): the email normalized in `User` before every lookup ([ARC-04](#arc-04), `bed3daf`, plus a database check); a taken email is a 409 `ResourceAlreadyExistsException` ([BUG-11](#bug-11)); `createdDate` set by JPA auditing, now `createdAt` ([BUG-01](#bug-01), [PER-02](#per-02)); one password policy, `@ValidPassword` (12+ characters, ≤ 72 bytes, ARC-04 `bed3daf`); `toString()` without the password and the `USER_CREATED` audit event ([LOG-01](#log-01), `1687c1b`).
>
> | Corrected prompt step | Result |
> |---|---|
> | 1. `CreateUserRequestDTO` | ✅ `roleId` and `enabled` kept. Sizes from the columns, not the prompt's: names `@Size(max = 255)` and email `@Size(max = 320)`, as in `V1__init_schema.sql`. Password: `@ValidPassword` (already). No duplicate `@NotNull` was left. `toString()` already safe. Public schema name `CreateUserRequest`. **Found by the tests:** an email pasted with spaces around it got 400 from `@Email`, while login accepts it; the record now trims the email before validation (`User` still lower-cases it) |
> | 2. `UserResponseDTO` + mapper | ✅ `user/dto/response/UserResponseDTO` (schema `User`): `id`, `email`, `firstname`, `lastname` (nullable), `role` (the name), `enabled`, `createdAt`. `UserMapper.toResponse`, in the existing `@Component`. Never the entity |
> | 3. `UserService.createUser` | ✅ Replaces `saveUser` (deleted; its callers, `LoggingFlowTest` and `UserServiceTest`, moved). Email check after normalization → 409 `ENTITY_ALREADY_EXISTS`; two requests racing past it meet `uk_users_email` → 409 `DATA_CONFLICT` (already mapped). `roleService.findById` → 404. Returns the DTO. **Added: no escalation** (`requireCallerHoldsEveryPermissionOf`): the role may only grant permissions the caller holds, else 403 `ACCESS_DENIED` (an `AccessDeniedException`, so the security handler answers and audits it). Without it, `user:create` alone could create an ADMIN account with a chosen password and sign in with it. ADMIN holds every permission, so the prompt's policy "an admin may create another ADMIN" stays; USER holds none, so anyone with `user:create` may create members. No signed-in caller holds nothing (fail closed) |
> | 4. `UserController` | ✅ `@PostMapping`, `@ResponseStatus(CREATED)`, `@RequiresPermission(UserPermissions.Names.CREATE)` (the project's form of the prompt's `@PreAuthorize`), `@Valid`, `@Operation`. **No `Location` header**, unlike the prompt: `GET /users/{id}` was deleted in HYG-01, so it would point to nothing; same as `POST /roles`. Contract `docs/api/openapi.json` and the front end's generated types updated (201 the only success status) |
> | 5. Tests | ✅ `UserCreationTest` (13, full context, real PostgreSQL): 201 with the body, the email normalized, no `password` in the response; stored as `{bcrypt}` and matching; a disabled account; 409 when only the case differs; 404 unknown role, nothing saved; 400 with every field named, and an email over 320; no escalation (ADMIN with `user:create` only → 403, nothing saved; a custom role with a permission the caller lacks → 403; with it → 201); 403 without `user:create`; 401 anonymous; 403 `CSRF_TOKEN_INVALID` without the token. `UserJourneyTest` (+1, real server, cookie jar): the admin finds USER in `GET /roles`, creates a member with an upper-case email, the member signs in with a different case and spaces, sees their profile, and gets 403 on `POST /users` (403, not the 409 the taken email would give: the permission comes first) and on `GET /roles`. `RequestValidationTest` (+1, the trim). `LoggingFlowTest`: the member is created through the endpoint; `USER_CREATED` carries the admin as actor and never the password or the email |
>
> **Mutation:** with the escalation check removed, 2 tests fail: 201 instead of 403, so the hole was real.
>
> **Not done:** no screen creates accounts yet (feature freeze); a Playwright test of a member signing in waits for it, and the journey test covers the API. README: an "Accounts" line in Architecture and how to create accounts after the first start.

**Correction: this step is NOT done, although other sections read as if it were.**
- `UserController` has only `GET /users/me`. `grep PostMapping` finds nothing under `user/`.
- `UserService.saveUser(CreateUserRequestDTO)` exists but nothing calls it. It has three defects: it returns the `User` entity, it throws `IllegalArgumentException` (500 instead of 409), and it sets `createdDate` by hand although auditing is on.
- `CreateUserRequestDTO` has drifted from this step on purpose (commit `d282f01`): it uses `roleId` + `enabled`, not `roleName`. Keep `roleId`. But `@Size(min = 8)` conflicts with the 12-character minimum used for the bootstrap admin.
- Email isn't normalized before `existsByEmail`, so `John@x.com` and `john@x.com` can both exist.

**✏️ Corrected prompt (use this instead of the one below):**
```
Context: Spring Boot backend in assofin/. Accounts are created by an administrator. Permissions
"user::create" etc. exist and ADMIN holds them. GlobalExceptionHandler maps EntityExistsException to
409 and EntityNotFoundException to 404. Do not change unrelated code.

1. CreateUserRequestDTO (keep roleId and enabled): password @Size(min = 12, max = 72); remove the
   @NotNull that duplicates @NotEmpty/@NotBlank; firstname/lastname @Size(max = 100); email
   @Size(max = 255). Override toString() so the password can never be logged.
2. Add user/dto/response/UserResponseDTO: id, email, firstname, lastname, roleName, enabled, createdAt.
   Add user/dto/mapper/UserMapper (a @Component like RoleMapper). Never return the entity.
3. UserService.createUser(CreateUserRequestDTO) @Transactional (Spring's annotation), replacing
   saveUser(CreateUserRequestDTO):
   - normalize the email (trim + lower-case) BEFORE existsByEmail;
   - duplicate email -> EntityExistsException (409), not IllegalArgumentException;
   - roleService.findById -> 404 when missing;
   - remove .createdDate(LocalDate.now()): auditing fills it;
   - return UserResponseDTO. Delete saveUser(User) if it stays unused.
4. UserController: @PostMapping + @PreAuthorize("hasAuthority(@permissions.userCreate())") + @Valid.
   Return 201 with a Location header /users/{id} and UserResponseDTO. Add OpenAPI annotations.
5. Tests (use the style of AuthCookieFlowTest): 201 with user::create; 400 invalid body; 403 without
   the permission; 401 anonymous; 409 duplicate email, also when only the case differs; 404 unknown
   role; the password is stored encoded; the password never appears in the response; the new user
   can log in and gets 403 on POST /users.
Commit message: "add admin-only create user endpoint".
```


This replaces "register". The path is `UserController` → `UserService.createUser(...)` → `UserRepository.save(...)`.

**Prompt:**
```
Context: Spring Boot backend in assofin/. Self-registration is removed; an administrator creates
accounts. Permissions "user::create" etc. exist and ADMIN holds them (step 1.5).

1. DTOs (records, in user/dto)
   - request/CreateUserRequestDTO: firstname (@NotBlank, max 100), lastname (@NotBlank, max 100),
     email (@NotBlank @Email, max 255), password (@NotBlank, 12–128 chars), roleName (@NotBlank).
   - response/UserResponseDTO: id, email, firstname, lastname, roleName, enabled, createdAt.
     Never return the User or Role entity (see BUG-05).
   - A small UserMapper (MapStruct if already used for RoleMapper, otherwise a static method).

2. Service: UserService.createUser(CreateUserRequestDTO) @Transactional
   (org.springframework.transaction.annotation.Transactional)
   - Normalize email (trim + lowercase).
   - If userRepository.existsByEmail(email) → throw a business exception mapped to 409
     (BusinessErrorCodes.ENTITY_ALREADY_EXISTS), NOT IllegalArgumentException (see BUG-11).
   - Resolve the role by name via RoleService/RoleRepository → 404 business exception if missing.
   - Build the User: password = passwordEncoder.encode(...), enabled = true (no activation step any more),
     accountLocked = false, username consistent with the existing convention.
   - Persist with userRepository.save(user) and return the mapped UserResponseDTO.
   - Policy: an admin may create another ADMIN. Keep it, but document it in the Javadoc.

3. Controller: UserController
   - @PostMapping, @PreAuthorize("hasAuthority(@permissions.userCreate())"), @Valid body.
   - Return 201 Created with a Location header /users/{id} and the UserResponseDTO body.
   - Add OpenAPI annotations (summary, 201/400/403/409 responses).

4. Tests
   - @WebMvcTest(UserController): 201 with valid body + authority; 400 on invalid body;
     403 without user::create; 401 unauthenticated.
   - Service unit test: duplicate email → 409 exception; unknown role → 404 exception;
     password stored encoded; user enabled.
   - Integration (Testcontainers): bootstrap admin logs in, creates a USER account, the new user
     can log in and gets 403 on POST /users and POST /role.
Commit message: "add admin-only create user endpoint".
```

---

<a id="phase-1-7"></a>
### 1.7 Verify and open the Phase 1 pull request

> **✅ DONE** (2026-12-27, stage C2; partial after the checks, open before) · The last step of the whole plan. See [section 8](#8-current-plan-back-end-first-feature-freeze).
> **Before (kept for the record):** ⬜ OPEN · POSTPONED to stage C, then 🟡 PARTIAL (verified, the pull request still to open).
>
> **Merged (2026-12-27):** [PR #6](https://github.com/MedTakiDev/assofin/pull/6), 121 commits, 381 files, +39,164 / −6,224, with the prepared description (Phase 1, stages A–C, the checks below, deployment notes). Before the merge GitHub reported it mergeable and clean, and all 14 checks passed on `ad1302f` (each workflow ran for the push and for the pull request): back-end build and tests, both images, the front end's lint, tests and build, the e2e tests against the front end's image, the dependency and secret scans. **Merged as a merge commit**, `4283ffe` (parents `cb93693`, the old `main`, and `ad1302f`), so every hash quoted in this file is still in `main`'s history; `main`'s files are identical to the branch's. **CI on `main`:** all 11 checks green, including Dependabot's first three runs, which start only from `main`. The PR's title stayed the one GitHub made from the branch name, "Admin bootstrap user provisioning".
>
> **Verified, PR not yet opened.** Checked on `9e9ed3b` plus the e2e fix, committed as `b223d1f` (1 file, +15 / −6) and pushed. The branch is **119 commits ahead of `main`, 0 behind, and merges cleanly** (`git merge-tree`). Opening the PR is left to the owner (`gh` logged out; outward-facing). Explained in `realized tasks explanation.md`.
>
> **How:** the back end's image under **`prod`** (not `dev` as in CI's e2e job), throwaway containers on a private network (Postgres, then Redis, then the front end's image; all removed, secrets deleted), random secrets, `MAIL_HOST` unreachable on purpose. A script played the browser (cookies kept, CSRF header copied).
>
> | Definition of done | Result |
> |---|---|
> | Empty database + only Postgres → starts, "Bootstrap admin created", no Redis needed | ✅ Migrations V1–V3, 8 permissions, ADMIN and USER, the admin. The log line is now the audit event `BOOTSTRAP_ADMIN_CREATED` (masked email, LOG-01). Readiness 200, health 503 (Redis and mail DOWN, by design). **Outdated item:** Redis came back with AUTH-01; the check today is that it starts and signs in without Redis: ✅, with the access cookie only, and refresh → 401. Starting Redis afterwards: both cookies, refresh 204, **without restarting the API** |
> | Register and activation gone; `/auth/**` not blanket `permitAll` | ✅ `POST /auth/register`, `GET /auth/activate-account`, `POST /ldap/login` → 401 `AUTHENTICATION_REQUIRED` |
> | Admin login; `GET /role` → 200; `POST /users` → 201 | ✅ 200 (cookies `__Host-access_token`, `__Secure-refresh_token`, no JWT in the body); **`GET /roles`** (renamed in ARC-02) 200; `POST /users` 201, the same email in capitals 409 |
> | A user created by the admin logs in and gets 403 on admin endpoints | ✅ 200, profile with role USER; 403 `ACCESS_DENIED` on `POST /users`, `GET /roles`, `POST /roles` |
> | No password or token in logs | ✅ In the run without Redis: the two passwords and the 9 cookie values the server sent (access tokens and CSRF tokens): none in the log; nor the member's email. **Gap:** the run with Redis (refresh tokens) was not scanned, and no test checks the log for a refresh token's value (`RefreshTokenFlowTest` checks only the response body). Worth one assertion in `LoggingFlowTest`. The word "password" appears only in Spring's startup notice and the mail health check's stack trace. Audit trail: `BOOTSTRAP_ADMIN_CREATED`, `LOGIN_SUCCESS`, `USER_CREATED`, `LOGIN_SUCCESS`, `ACCESS_DENIED` ×3 |
> | `./mvnw verify` and `npm run build` pass | ✅ `clean verify`: 416 tests; front end: lint, format, `check:api`, 209 tests with the gate, build (the known bundle warning, 575 kB vs 500 kB) |
> | Statuses: SEC-01, BUG-02 done; BUG-07, ARC-03 obsolete | ✅ Already so in the status table |
> | Added: `npm run build` ([FE-09](#fe-09)), `/ldap/**` gone ([SEC-05](#sec-05)) | ✅ Both, see above |
>
> **Also run:** the six Playwright tests through the front end's image, in front of the `prod` back end, then of a `dev` one: 6 passed each time.
>
> **Found and fixed (`b223d1f`):** the e2e tests found the session cookies by their development names. Against `prod` the positive check failed, and the two "no session cookie" checks would have passed whatever the cookies were. `sessionCookie()` matches `access_token` and `__Host-access_token` alike.
>
> **Pull request (to open):** title "Phase 1: closed registration, bootstrapped admin, admin-provisioned accounts"; the description covers Phase 1, the rest of the branch (stages A–C), the checks above and deployment notes. **Merge with a merge commit**, not squash or rebase: this file and the realized tasks quote the branch's commits by hash. Dependabot and the CI on `main` start after the merge. The prompt's PR body below names only SEC-01 and BUG-02; it predates stages A–C.

**Correction:** add these to the definition of done: `npm run build` passes ([FE-09](#fe-09)) and `/ldap/**` is gone ([SEC-05](#sec-05)). `POST /auth/register` now returns 401 for anonymous callers, because `anyRequest().authenticated()` runs first.


**Definition of done:**
- [x] Empty database + only Postgres running → the app starts, logs "Bootstrap admin created", and no Redis is needed. *(2026-12-27: as `BOOTSTRAP_ADMIN_CREATED`; Redis is back since AUTH-01, sign-in works without it)*
- [x] `POST /auth/register` and `GET /auth/activate-account` no longer exist; `/auth/**` is not blanket `permitAll`.
- [x] Admin login works; `GET /role` → 200; `POST /users` → 201. *(`GET /roles` since ARC-02)*
- [x] A user created by the admin can log in and is refused (403) on admin endpoints.
- [x] No password or token appears in logs.
- [x] `./mvnw verify` and `npm run build` pass; the new tests are green.
- [x] Issue statuses updated in this file: [SEC-01](#sec-01) and [BUG-02](#bug-02) resolved; [BUG-07](#bug-07) and [ARC-03](#arc-03) obsolete.
- [x] *(added)* The pull request to `main` is opened, CI is green on it, and it is merged with a merge commit. *(PR #6, `4283ffe`)*

```
git push -u origin admin-bootstrap-user-provisioning
gh pr create --base main --head admin-bootstrap-user-provisioning \
  --title "Closed registration: bootstrapped admin and admin-provisioned users" \
  --body "Resolves SEC-01, BUG-02 (and BUG-01, BUG-03 as prerequisites). Removes self-registration, email activation and Redis."
```

**Follow-ups (not in Phase 1):** a forced password change on first login for admin-created users (and for the bootstrap admin), `GET/PATCH/DELETE /users` behind `user::read/update/delete`, an admin "Users" page in the frontend, and optionally an email invitation flow that reuses the mail module.

---

## 4. Detailed issues and fix prompts

Each prompt is self-contained and can be pasted into an AI coding assistant (or used as a ticket description). Apply them roughly in index order: the critical ones unblock the rest.

---

<a id="sec-01"></a>
### SEC-01 🔴 Every registered user gets `ROLE_ADMIN`

> **✅ DONE** · Self-registration removed in Phase 1.

**Correction:** the note below says accounts are created through `POST /users`. That endpoint doesn't exist yet, see [step 1.6](#phase-1-6). The vulnerability is closed, but the replacement isn't built. **Update (2026-12-27):** built in `a98f89e`, see step 1.6.


> ✅ **Resolved by [Phase 1](#phase-1).** Self-registration is removed (step [1.4](#phase-1-4)), the admin is bootstrapped (step [1.5](#phase-1-5)) and accounts are created through `POST /users` (step [1.6](#phase-1-6)). The prompt below is kept for reference only; its "register as USER" approach is superseded.
**Where:** `assofin/src/main/java/com/association/assofin/user/service/UserService.java:30` (commit `802a44b` "change default user role to admin role on register").
**Problem:** Self-registration assigns `ROLE_ADMIN`. Anyone on the internet can create an administrator account. That's a privilege escalation by design.
**Impact:** Full compromise of any project built on this boilerplate.

**Prompt:**
```
In the Spring Boot backend at assofin/, self-registration currently assigns ROLE_ADMIN
(UserService.saveUser(RegistrationRequestDTO), line ~30). Fix this securely:

1. Self-registered users must receive the least-privileged default role (ROLE_USER / "USER").
   Make the default role name configurable via @ConfigurationProperties
   (e.g. application.security.default-role=USER) instead of hard-coding it.
2. Provide a safe way to bootstrap the first administrator:
   - Create an ApplicationRunner "AdminBootstrapInitializer" that, only if no user with the
     ADMIN role exists, creates one from env vars (ADMIN_EMAIL, ADMIN_PASSWORD) with the password
     BCrypt-encoded and enabled=true. If the vars are absent, log a WARN and skip.
   - Never log the password.
3. Add an integration test proving that POST /auth/register creates a user whose role is USER,
   and that this user receives 403 on POST /role.
Do not change unrelated code. Explain the change in the commit message.
```

---

<a id="sec-02"></a>
### SEC-02 🔴 Plain-text credentials logged

> **✅ DONE** (2026-12-27; partial until then) · Credential prints removed in `97ed947`. The rest is LOG-01.
>
> **Update (2026-12-27):** both halves of the rest are done. Back end: LOG-01 `1687c1b` (no print left; ArchUnit and Checkstyle fail the build on one, even commented out). Front end: LOG-01 `5d44610` (`LoggerService`; `console.*` only in the console sink and the failed-start line of `main.ts`; ESLint refuses any other, checked with a `console.log` in a component). Nothing is left for SEC-02.

**Correction:**
- The note below ends with "`GlobalExceptionHandler` now logging nothing at all for unexpected errors". That is **no longer true**: `a997a15` logs them with an `errorId`.
- `97ed947` also removed `IconField`, `InputIcon`, `InputPassword` and `InputText` from `login-form.ts`, but the template still uses them. That is part of [FE-09](#fe-09).
- Still in the code: `console.log(data.message)` at `login-page.ts:31`, `console.error` at `api.service.ts:59`, and the commented LDAP block with `getPassword()` in `AuthenticationController`.


> 🟡 **Partially resolved on `admin-bootstrap-user-provisioning`.** The credential prints in `AuthenticationController.authenticate` (and the same prints in its commented-out old implementation), the `console.log` calls in `login-form.ts` (`signIn`) and `login-page.ts` (`onLogin`), and the `printStackTrace()` calls in `GlobalExceptionHandler` are removed. **Still open, moved to [LOG-01](#log-01):** introducing SLF4J project-wide, masked login audit events with the client IP, the frontend `LoggerService`, and the ESLint `no-console` / ArchUnit / Checkstyle guardrails. Leftovers LOG-01 also covers: `System.out.println(...getPassword())` in the commented LDAP block (`AuthenticationController:86-87`), `console.log(data.message)` in `login-page.ts:31`, `console.error` in `api.service.ts:59`, and `GlobalExceptionHandler` now logging nothing at all for unexpected errors.

**Where:** `AuthenticationController.java:39-40` (`System.out.println(email/password)`), `login-form.ts:59` (`console.log('Sending payload:', …)`), `login-page.ts:46,50`.
**Problem:** Passwords end up in server stdout and container logs (shipped to log aggregators) and in the browser console.

**Prompt:**
```
Remove every place where credentials or tokens are printed:
- Backend: AuthenticationController.authenticate prints email and password with System.out.println.
  Delete these lines and also the commented-out blocks that contain the same prints.
  Introduce SLF4J logging (Lombok @Slf4j) project-wide and replace all System.out / printStackTrace
  usage with log.debug/info/warn/error. Never log passwords, JWTs, activation tokens, or full
  request bodies of /auth/**. Log login success/failure as an audit event with the email masked
  (e.g. j***@domain.com) and the client IP.
- Frontend: remove console.log in login-form.ts (signIn) and login-page.ts (onLogin).
  Route any remaining diagnostics through LoggerService (src/app/core/services/logger.service.ts)
  that is a no-op in production builds (use isDevMode()).
- Add an ESLint rule "no-console": "error" (allow only inside LoggerService) and a Checkstyle /
  ArchUnit rule forbidding System.out and printStackTrace in the backend so this can't regress.
```

---

<a id="sec-03"></a>
### SEC-03 🔴 Generic exception handler leaks internals and turns `AccessDenied` into 500

> **✅ DONE** · Commits `bfadae2`, `a997a15`, `03a69ad`, with `GlobalExceptionHandlerTest` (15 tests).

**Delivered beyond the prompt:** identical login responses for locked, disabled and wrong-password cases (account enumeration), the HTTP status taken from `BusinessErrorCodes`, catalog codes in the 401/403 bodies, `/error` permitted, and `spring.web.error.*` pinned.

**Correction to the prompt, for future reference:** the `server.error.*` keys are ignored in Spring Boot 4. They moved to `spring.web.error.*`.

**Optional hardening:** ✅ done in `0dc6d1f`: `.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()` replaced the `"/error"` matcher.

**Where:** `handler/GlobalExceptionHandler.java:128-140` (also 87-115, 59-67).
**Problem:**
- `@ExceptionHandler(Exception.class)` returns `exp.getMessage()` to the client: SQL errors, class names, Hibernate messages. It uses `printStackTrace()` instead of a logger.
- With method security, `@PreAuthorize` failures throw `AuthorizationDeniedException` inside the MVC dispatch. The `Exception.class` handler catches it **before** Spring Security's `ExceptionTranslationFilter` does, so a forbidden user gets **500** and `RestAccessDeniedHandler` never runs. Spring's `NoResourceFoundException` (unknown URL), `HttpRequestMethodNotSupportedException`, `HttpMessageNotReadableException` and `MethodArgumentTypeMismatchException` also become 500.
- `MessagingException` handler returns the raw SMTP message.

**Prompt:**
```
Refactor assofin/.../handler/GlobalExceptionHandler.java:

1. Catch-all Exception handler: log the full exception with SLF4J at ERROR (include a generated
   correlation/trace id), and return a generic body "An unexpected error occurred" plus the trace id.
   Never return exp.getMessage() for unexpected exceptions.
2. Add explicit handlers BEFORE the catch-all, or rethrow, so that Spring Security exceptions are not swallowed:
   - org.springframework.security.access.AccessDeniedException / AuthorizationDeniedException → 403
   - org.springframework.security.core.AuthenticationException → 401
3. Add handlers for common framework exceptions with correct statuses:
   NoResourceFoundException → 404, HttpRequestMethodNotSupportedException → 405,
   HttpMessageNotReadableException → 400, MethodArgumentTypeMismatchException → 400,
   MissingServletRequestParameterException → 400, HandlerMethodValidationException /
   ConstraintViolationException → 400 with field errors.
   Simplest route: make the class extend ResponseEntityExceptionHandler and override
   handleExceptionInternal so all of these share the same body format.
4. MessagingException: log it, return 503/500 with a generic message, no SMTP details.
5. Write @WebMvcTest tests: a user without role::read calling GET /role gets 403 (not 500);
   an unknown URL gets 404; a malformed JSON body gets 400; an unexpected RuntimeException returns a
   body that does NOT contain the exception message.
```

---

<a id="sec-04"></a>
### SEC-04 🟠 Cookie flags hard-coded; cookie lifetime not tied to the JWT

> **✅ DONE** · Commit `3417d4b`, with 31 cookie tests.

**Delivered:** `AuthCookieProperties`, `AuthCookieService`, the cookie renamed to `access_token` (`__Host-access_token` in prod), `Secure` by default, startup validation.

**Correction:** the safe default is undermined by `SPRING_PROFILES_ACTIVE` defaulting to `dev`, see [CFG-01](#cfg-01). `__Host-` also limits [AUTH-01](#auth-01): the refresh cookie needs a narrower path, so it can't use that prefix.

**Where:** `AuthenticationController.java:45-51, 115-121`, `RestAuthenticationEntryPoint.java:31-37`.
**Problem:** `secure(false)` and `maxAge(24h)` are copy-pasted three times. Production won't get `Secure` unless someone remembers to edit code. `JWT_EXPIRATION_MS` and the cookie lifetime can diverge. The cookie name `"token"` is a magic string repeated in four places (including `JwtAuthenticationFilter`).

**Prompt:**
```
Centralize auth cookie creation in the backend:
1. Create AuthCookieProperties (@ConfigurationProperties "application.security.cookie") with:
   name (default "access_token"), secure (default true), sameSite (default "Strict"),
   path (default "/"), domain (optional). Set secure=false only in application-dev.yml.
2. Create an AuthCookieService (component) with createAccessTokenCookie(String jwt) and
   createClearingCookie(). maxAge must be derived from JwtProperties.expiration (ms → seconds).
3. Replace the 3 duplicated ResponseCookie builders (AuthenticationController login/logout,
   RestAuthenticationEntryPoint) and the cookie lookup in JwtAuthenticationFilter with this service.
4. Consider the "__Host-" cookie prefix in prod (requires Secure, Path=/, no Domain).
5. Unit-test AuthCookieService for both profiles.
```

---

<a id="sec-05"></a>
### SEC-05 🟠 Swagger and `/ldap/**` public everywhere

> **✅ DONE** · Commit `0dc6d1f`, with 30 new tests.

**Delivered:** exact public paths, `/ldap/**` and the Springfox paths removed, `/webjars/**` removed, `ApiDocsProperties` off by default, and the error-dispatch rule, tested on a real Tomcat by `ErrorDispatchSecurityTest`.

**Differs from the corrected prompt on purpose:** `springdoc.api-docs.enabled` and `springdoc.swagger-ui.enabled` follow `application.security.expose-api-docs` in `application.yml`, instead of being set only in the prod file. One switch can't disagree with itself, and when it's off the endpoints don't exist.

**Still to check:** open Swagger UI once in a real browser with the `dev` profile.

**Correction:** the prompt predates Phase 1.
- Step 1 says to keep `/auth/**` public and lists `register` and `activate-account`. Those endpoints no longer exist, and `SecurityConfig` already lists exactly `/auth/login` and `/auth/logout`. Following step 1 would make security **worse**.
- The lines are now `SecurityConfig.java:46-61`.

**✏️ Corrected prompt (use this instead of the one below):**
```
In assofin/.../security/SecurityConfig.java:
1. Remove from the permitAll list: "/ldap/**", "/v2/api-docs", "/swagger-resources",
   "/swagger-resources/**", "/configuration/ui", "/configuration/security".
   Keep "/auth/login" and "/auth/logout" exactly as they are.
2. Replace the "/error" matcher with .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll().
3. Create a validated properties record ApiDocsProperties (application.security.expose-api-docs,
   default FALSE, so forgetting the setting is safe). When true, also permit "/v3/api-docs",
   "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html".
4. application-dev.yml: expose-api-docs=true. application-prod.yml: set
   springdoc.api-docs.enabled=false and springdoc.swagger-ui.enabled=false as a second layer.
5. Remove "/webjars/**" if the Swagger UI still loads in dev without it.
6. Tests: with the flag off, GET /v3/api-docs returns 401 for anonymous; with it on (a @SpringBootTest
   using properties = "application.security.expose-api-docs=true"), it returns 200; GET /ldap/x
   returns 401 for anonymous.
```

**Where:** `SecurityConfig.java:45-57`.
**Problem:** API docs are public in production. `/ldap/**` is permitted although no such endpoint exists, so it would silently expose any future LDAP controller. `/v2/api-docs`, `/swagger-resources` and `/configuration/**` are springfox-era leftovers.

**Prompt:**
```
In SecurityConfig:
1. Move public paths into a constant or properties list. Keep only "/auth/**" public by default.
   List the specific public auth endpoints (login, register, activate-account, logout) instead of a
   wildcard if possible.
2. Remove "/ldap/**", "/v2/api-docs", "/swagger-resources/**", "/configuration/**".
3. Expose "/v3/api-docs/**" and "/swagger-ui/**" only when a property
   application.security.expose-api-docs=true (true in dev, false in prod). Also set
   springdoc.api-docs.enabled / springdoc.swagger-ui.enabled per profile.
4. Add tests: in the prod profile GET /v3/api-docs returns 401/404; in dev it returns 200.
```

---

<a id="sec-06"></a>
### SEC-06 🟠 No brute-force or abuse protection

> **✅ DONE** (2026-12-26) · `25bb7ab` (19 files, +787 / −13). Stage A6, back end. Full build: **349 tests** pass (337 before + 12), then the formatting check. Explained in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. Count failed logins per email **and** per address in Redis | ✅ `AuthThrottle` + `RedisAuthThrottleStore`, fixed windows (`throttle-login-begin.lua`, `throttle-login-end.lua`). The attempt is counted as a failure **in advance**, in the same atomic step as the check, then taken back if it wasn't one: 12 parallel guesses against a limit of 3 give exactly 3 password checks. A success clears the email's failures, never the address's. Email normalized (trim, lower case) |
> | 1b. Hook via Spring Security events | ⚠️ Not used, on purpose: the hand-built `ProviderManager` publishes no events (the blocker noted below). Counting is explicit in `AuthenticationService.authenticate`, which can't be switched off by a configuration change. A server failure (`InternalAuthenticationServiceException`, e.g. database down) is **not** counted |
> | 1c. 429 or account lock | ✅ 429 `TOO_MANY_ATTEMPTS` with `Retry-After` (whole seconds, rounded up), **before** the password is checked. No `accountLocked`: a database lock would let anyone lock victims out until an admin acts |
> | 2. Rate-limit per address | ✅ `/auth/login` and `/auth/refresh` share one request limit per address (`throttle-hit.lua`). A 429 on refresh keeps the cookies. Register and activation no longer exist |
> | 3. Configurable thresholds | ✅ `AuthThrottleProperties` (`application.security.auth-throttle`): 10 failures per email and 50 per address per 15 min (OWASP ASVS: ≤ 100 per account and hour; room for a shared office address), 60 requests per address per minute. Checked at startup. The test profile sets very high limits |
> | 4. No user enumeration | ✅ Unknown email, wrong password and locked/disabled account all count as one failure and get the same 401 body (tested byte for byte, without the timestamp); the 429 is the same for every limit. `hideUserNotFoundExceptions` unchanged |
> | 5. Integration tests with Redis | ✅ `AuthThrottleTest` (12). Mutation checks: `>` instead of `>=` in the limit (7 tests fail), database failure counted as a guess (exactly its test fails) |
>
> **Decisions:**
> - **Client address** = `getRemoteAddr()`; no header read in our code. Behind a proxy: `SERVER_FORWARD_HEADERS_STRATEGY=native` (README), never without one.
> - **Redis outage:** limits skipped with an ERROR log, like the access-only login of AUTH-01 (outage tests confirm logins still work). BCrypt still slows each guess.
> - **No email or address in clear:** keys under `assofin:throttle:v1:` hold SHA-256 fingerprints; every key expires.
>
> **Known limits:** anyone can block an email for one window by failing on purpose (the price of a per-account limit); fixed windows allow up to twice a limit across a boundary; no cap on sessions per user (the request limit only slows their growth); the scripts use two keys, so not Redis Cluster ready (same as AUTH-02).
>
> **For LOG-01:** the "login refused" and "limits not applied" lines are the first candidates for audit events and alerts.
>

**Correction:**
- "The Redis instance already in the stack" is false today. Do this after [AUTH-01](#auth-01) brings Redis back.
- Step 2 no longer applies: `/auth/register` and `/auth/activate-account` are gone. Rate-limit `/auth/login` and `/auth/refresh`.
- **Blocking detail the prompt misses:** `SecurityBeansConfig` builds `new ProviderManager(...)` by hand. A hand-built `ProviderManager` uses a no-op event publisher, so `AuthenticationFailureBadCredentialsEvent` **never fires**. Inject `AuthenticationEventPublisher` and call `setAuthenticationEventPublisher(...)` first. [LOG-01](#log-01) needs the same fix.
- A 429 or a lock must not reveal whether the email exists. Count per email **and** per IP.


> ℹ️ **After [Phase 1](#phase-1)** only `/auth/login` needs protection; `/auth/register` and activation are gone.
**Where:** `/auth/login`, `/auth/register`, `/auth/activate-account`.
**Problem:** Unlimited password guessing, mass registration (and mail flooding), token guessing. `accountLocked` exists on `User` but nothing ever sets it.

**Prompt:**
```
Add abuse protection to the auth endpoints using the Redis instance already in the stack:
1. A LoginAttemptService that counts failed logins per email AND per IP in Redis with TTL
   (e.g. 5 failures / 15 min). Hook it via AuthenticationFailureBadCredentialsEvent and
   AuthenticationSuccessEvent listeners. When the threshold is hit, reject with 429 (or lock the
   account temporarily via accountLocked + lockedUntil) and return a generic message.
2. Rate-limit /auth/register and /auth/activate-account per IP (e.g. Bucket4j with a Redis backend,
   or a simple Redis INCR+EXPIRE filter).
3. Make the thresholds configurable via @ConfigurationProperties.
4. Return identical messages and similar timing for "unknown email" vs "wrong password"
   to avoid user enumeration (keep hideUserNotFoundExceptions = true).
5. Add integration tests with Testcontainers Redis.
```

---

<a id="sec-07"></a>
### SEC-07 🟡 CSRF disabled with cookie-based auth

> **✅ DONE** (2026-12-26) · Commit `0ec3be7` (29 files, +511 / −57). Explained in `realized tasks explanation.md`. **This completes stage B3.** Decision recorded in `docs/adr/0001-csrf-with-cookie-jwt.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. SPA token repository | ✅ `csrf.spa()` (Spring Security 7.1: `CookieCsrfTokenRepository.withHttpOnlyFalse()` + `SpaCsrfTokenRequestHandler`). Cookie built in `CsrfCookieRepositoryFactory`: `XSRF-TOKEN`, **`Path=/`** (the default, the context path `/api/v1`, hides it from the app's pages), `Secure`, `SameSite` and domain from `AuthCookieProperties`. No extra cookie filter: `spa()` already writes the cookie on every response (probed, and guarded by `CsrfProtectionTest`) |
> | 2. Exemptions | ✅ Only `/auth/login` (`PublicEndpoints.LOGIN`). **`/auth/refresh` and `/auth/logout` require the token** (the correction's explicit decision): a forged call would rotate or end the victim's session |
> | 3. Angular | ✅ `provideApiHttpClient()` in `api-interceptors.ts`: the FE-06 interceptors plus `withXsrfConfiguration({cookieName: 'XSRF-TOKEN', headerName: 'X-XSRF-TOKEN'})`, used by `app.config.ts` and the specs |
> | 4. CORS | ✅ `X-XSRF-TOKEN` in the `allowedHeaders` default; `CorsPolicyTest` preflight checks it |
> | 5. Tests | ✅ `CsrfProtectionTest` (9 cases, the real cookie, never the `csrf()` helper): readable cookie with `Path=/`; no header → 403; wrong header → 403; matching header → 201; PATCH and DELETE protected; login without token → 200; refresh and logout without token → 403; GET needs none. `UserJourneyTest` sends the header from the cookie like a browser, checks `SameSite=Strict` on the real server and that a forged POST gets 403 `CSRF_TOKEN_INVALID`. `xsrf.spec.ts`: header on POST/PUT/PATCH/DELETE, none on GET. 28 existing MockMvc write requests get `.with(csrf())` |
> | ADR | ✅ `docs/adr/0001-csrf-with-cookie-jwt.md`: context, decision, exemption table, Swagger UI, consequences (same origin required, other clients, test pitfall) |
>
> **Also:** a CSRF refusal is no longer reported as a missing permission: new code `CSRF_TOKEN_INVALID` (403, Problem Details) in `RestAccessDeniedHandler`, audited as `ACCESS_DENIED` with reason `csrf_token_missing_or_invalid`. Swagger UI sends the header (`springdoc.swagger-ui.csrf`), tested in `ApiDocsExposedTest`. READMEs and `.env.example`: a cross-origin `NG_APP_API_BASE_URL` breaks every write request.
>
> **Found on the way:** Spring Security's `csrf()` test helper permanently replaces the CSRF repository of the application context it runs in, so in a shared context no response carried the cookie any more (7 failures when run after `RoleManagementTest`). `CsrfProtectionTest` uses a fresh context (`@DirtiesContext`); production is not affected.
>
> **Verified:** `./mvnw clean verify`: **393 tests**, Checkstyle, Spotless, coverage 95.9 % lines / 80.7 % branches. Front end: lint, format check, **40 tests**, build. **Mutations,** each reverted: cookie path left at its default → `UserJourneyTest` fails; wrong header name in Angular → `xsrf.spec.ts` fails. One line not covered: the cookie domain, set only when a domain is configured.

**Correction:**
- Step 2: `/auth/register` is gone. Ignore CSRF for `/auth/login` only, and decide for `/auth/refresh` explicitly (it should require the token if the SPA can send it).
- The "activation email link" reason in the problem statement no longer applies.
- Angular sends the XSRF header only to same-origin or relative URLs. `ApiService` currently calls an absolute URL, so the dev proxy in [FE-06](#fe-06) must come first.

**Where:** `SecurityConfig.java:43`.
**Problem:** With JWT in a cookie, CSRF protection matters. `SameSite=Strict` mitigates most of it, but sub-domain attacks, older browsers, and any future switch to `Lax` (needed for cross-site redirects such as the activation email link landing logged-in) would open the hole.

**Prompt:**
```
Re-enable CSRF protection for the cookie-based JWT setup:
1. Use CookieCsrfTokenRepository.withHttpOnlyFalse() with a CsrfTokenRequestAttributeHandler
   (SPA pattern from the Spring Security reference "Single-Page Applications").
2. Ignore CSRF only for /auth/login and /auth/register (pre-auth endpoints), or accept the token there too.
3. On the Angular side, configure provideHttpClient(withXsrfConfiguration({cookieName:'XSRF-TOKEN',
   headerName:'X-XSRF-TOKEN'})). Note that Angular only attaches the header to relative / same-origin URLs,
   so serve the API via a dev proxy (proxy.conf.json) or through the same origin in production.
4. Add "X-XSRF-TOKEN" to CORS allowed headers.
5. Add tests that a state-changing request without the CSRF header is rejected with 403.
Document the decision in an ADR (docs/adr/0001-csrf-with-cookie-jwt.md).
```

---

<a id="sec-08"></a>
### SEC-08 🟡 Secret-related logging and exposure

> **✅ DONE** (2026-12-26) · No new code: the three steps were already done by other commits; this closes the issue after checking them, plus one comment in `compose.yaml`.
>
> | Step | Result | Where |
> |---|---|---|
> | 1. Remove `RedisDebugConfig` | ✅ Deleted. No log line anywhere prints a password, a secret or anything derived from one (searched every `log`/`println` in `src/main`) | Phase 1 |
> | 2. Healthcheck without `redis-cli -a` | ✅ `REDISCLI_AUTH: ${REDIS_PASSWORD}` and `redis-cli ping` | `db3bf4e` (AUTH-01) |
> | 3. Ports on `127.0.0.1` | ✅ Postgres, Redis and both MailDev ports, with a comment explaining why (Docker publishes past the host firewall) | `a97068c` (CFG-03) |
>
> **Found while checking, not in the prompt:** the Redis **server** receives its password on the command line (`--requirepass ${REDIS_PASSWORD}`). Measured with a throwaway `redis:8.10.2-alpine` container and a fake password:
>
> | Where | Password visible? |
> |---|---|
> | Host `ps`, `/proc/<pid>/cmdline` | **No**: Redis overwrites its arguments; they read `redis-server *:6379` |
> | `docker inspect` (`Args`) | Yes |
>
> **Accepted, not changed:** `docker inspect` also shows every environment variable (`POSTGRES_PASSWORD`, `REDISCLI_AUTH`), and whoever may run it controls Docker, which is root on Linux. Moving the password to a generated config file would hide it from nobody new, and would mean wrapping the image's entrypoint, which drops root privileges. A comment in `compose.yaml` records the measurement, so the line isn't "fixed" by mistake. For production (OPS-01): pass secrets as files (Docker or orchestrator secrets), not environment variables.
>

**Correction:** step 1 is done (the class was deleted in Phase 1). Step 3 is still open: `compose.yaml` publishes `"${POSTGRES_PORT}:5432"` on every interface. Step 2 **comes back** when Redis returns: use `REDISCLI_AUTH`, never `redis-cli -a`. **Update:** all three steps done, see the sticker above (`compose.yaml` binds every port to 127.0.0.1, and the Redis healthcheck reads `REDISCLI_AUTH`).


> ℹ️ **Redis parts are obsolete after [Phase 1](#phase-1)**, because Redis is removed.
**Where:** `infrastructure/redis/components/RedisDebugConfig.java`, `compose.yaml` Redis healthcheck (`redis-cli -a ${REDIS_PASSWORD}`).
**Problem:** A debug bean logs the password length (it helps an attacker and is noise in prod). The password appears in `docker inspect` and the process list.

**Prompt:**
```
1. Delete RedisDebugConfig entirely (or restrict it to @Profile("dev") and log only host/port,
   never anything derived from the password).
2. In compose.yaml change the Redis healthcheck to use the REDISCLI_AUTH environment variable
   instead of "-a <password>": environment: REDISCLI_AUTH=${REDIS_PASSWORD}; test: ["CMD","redis-cli","ping"].
3. Ensure Postgres/Redis ports are bound to 127.0.0.1 in dev ("127.0.0.1:${POSTGRES_PORT}:5432").
```

---

<a id="sec-09"></a>
### SEC-09 🟡 JWT hardening

> **✅ DONE** (2026-12-25) · `01d61bd` (back end and `.env.example`). Full build: 271 tests pass (256 before + 15 new), then the formatting check. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. Validated properties, key built once, fail fast under 256 bits | ✅ `JwtService` decodes and checks the key once, in its constructor: not Base64, or under 32 bytes, stops the startup with a clear message. The parser is built once too. `JwtProperties` was already `@Validated` with a `Duration`; it gains `issuer`, `audience` (`@NotBlank`) and `clockSkew` (default 30s, not negative) |
> | 2. `iss`, `aud`, `jti`, clock skew | ✅ Written on every token and required on parsing (`requireIssuer`, `requireAudience`); random `jti`; 30s skew. Defaults `assofin` / `assofin-web`, overridable with `JWT_ISSUER` / `JWT_AUDIENCE` (commented in `.env.example`) |
> | 3. One authority source | ✅ As the correction decided: authorities reloaded from the DB on every request; the `authorities` **and** `fullname` claims are removed. A token holds exactly `jti, iss, aud, sub, iat, exp`. `AuthenticatedUser.displayName()` (used only for `fullname`) removed |
> | 4. Refresh tokens | ➖ Moved to [AUTH-01](#auth-01) |
> | 5. `Clock` instead of `Date`, unit tests | ✅ Times come from the shared `Clock` bean. `JwtServiceTest` (15 cases, no Spring): claims, unique `jti`, expired after the skew and accepted within it, wrong key, wrong issuer, wrong audience, a token without `iss`/`aud`, garbage, someone else's token, 16/31-byte and non-Base64 keys, `toString` without the key |
>
> The `.env.example` comment ("15 minutes = 86400000 ms") was already fixed earlier (`24h`). **Deployment note:** tokens issued before `01d61bd` have no `iss`/`aud` and are refused, so signed-in users log in once again.

**Correction (historical):**
- Step 4 is too large to live here. It moved to its own issue, [AUTH-01](#auth-01).
- Step 4 says Redis "like the activation token". That code was deleted.
- Step 4 scopes the cookie to `/auth/refresh`. That is too narrow: **logout also needs the refresh cookie** to revoke it. Use `/api/v1/auth`.
- Step 3 decision: keep reloading the user from the DB and **drop** the `authorities` claim, because a disabled user or a changed role then applies immediately. Also drop the `fullname` claim: a JWT is readable, so it shouldn't carry personal data it doesn't need.
- `JwtProperties.expiration` should become a `Duration`, and `AuthCookieService` follows.
- `.env.example` says "15 minutes = 86400000 ms". That value is 24 hours.

**Where:** `security/jwt/JwtService.java`, `JwtProperties.java`.
**Problem:** No `iss`/`aud` claims, so any token signed with the key is accepted. There's no `jti`, revocation, or refresh token, so logout only deletes the browser cookie and a stolen token stays valid until it expires (24h in `.env.example`). The key is Base64-decoded on every call, and a missing or short secret is only discovered at the first login. The `authorities` claim is written but never read, because authorities are reloaded from the DB anyway. That's inconsistent.

**Prompt:**
```
Harden JwtService/JwtProperties:
1. Annotate JwtProperties with @Validated; require secretKey @NotBlank and expiration @Positive.
   Build the SecretKey once (constructor / @PostConstruct) and fail fast at startup if it decodes to
   fewer than 256 bits.
2. Add issuer and audience (configurable) on generation and require them on parsing
   (Jwts.parser().requireIssuer(..).requireAudience(..)). Add a jti (UUID) claim. Allow a small
   clock skew (e.g. 30s).
3. Decide on one authority source: either keep reloading the user from the DB (then drop the
   "authorities" claim) or trust the claims and skip the DB hit. Document the choice.
4. Implement short-lived access tokens (e.g. 15 min) plus a refresh token (opaque, stored hashed in
   Redis like the activation token, rotated on use, in a separate HttpOnly cookie scoped to
   /auth/refresh). Add POST /auth/refresh. On logout, delete the refresh token from Redis and
   optionally denylist the access token jti until its expiry.
5. Replace java.util.Date with Instant / Clock injection so expiry logic is testable; write unit
   tests for valid, expired, wrong-signature, wrong-issuer tokens.
```

---

<a id="bug-01"></a>
### BUG-01 🔴 JPA auditing is not enabled

> **✅ DONE** · Auditing works (`e6c0248`), proven by a test. The stage A3 improvements are done too (`bbbeda6`, 2026-12-15). Full build: 139 tests pass, then the formatting check. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. `JpaAuditingConfig` with a `Clock`-backed `DateTimeProvider` | ✅ One application-wide `Clock` bean in UTC. The `auditingDateTimeProvider` reads it and cuts to microseconds (PostgreSQL's precision), so the value in memory equals the value read back |
> | 2. `AuditableEntity` | ✅ In `shared/persistence`: `createdAt`/`updatedAt` (`Instant`, `timestamp with time zone`), `createdBy`/`updatedBy`. No setters; the "created" fields are `updatable = false`. `updatedAt`/`updatedBy` are also set on insert |
> | 2b. `AuditorAware` reading the `SecurityContext` | ✅ The signed-in user's name (the email), or `system` when nobody is signed in or the request is anonymous (startup seeding) |
> | 3. Entities extend it; duplicates removed | ✅ `User`, `Role`, `RolePermission` and also `Permission`. Columns renamed `created_date` → `created_at`, `last_modified_date` → `updated_at`. The manual `.createdDate(LocalDate.now())` in `UserService` was already removed in [PER-02](#per-02) |
> | 4. Test on Postgres | ✅ `AuditingTest` (3 tests, `@SpringBootTest` with a clock the test controls, not `@DataJpaTest`, which wouldn't load the auditing config), plus `JpaAuditingConfigTest` (5 unit tests) |
>
> ⚠️ Existing dev databases must be recreated (`docker compose down -v`): `ddl-auto: update` keeps the old `NOT NULL created_date` column, and every insert would fail.

**Correction (historical):** the reported failure is fixed: `JpaAuditingConfig` enables auditing, and `BootstrapInitializersTest` proves the creation time is filled. ~~The items below are improvements, not this bug, and stay on the plan: `AuditableEntity`, a `Clock`-backed `DateTimeProvider`, `Instant` instead of `LocalDate`, `createdBy`/`updatedBy`. `.createdDate(LocalDate.now())` at `UserService.java:37` is removed by [step 1.6](#phase-1-6).~~ Done, see above.


> ⚠️ **Prerequisite of [Phase 1](#phase-1), step [1.5](#phase-1-5).** Seeding the `ADMIN` role fails until auditing is enabled.
**Where:** `AssofinApplication.java` (no `@EnableJpaAuditing`), `Role.java:37-39`, `RolePermission.java:36-38`, `User.java:49-54`.
**Problem:** `@CreatedDate` and `@LastModifiedDate` are never populated. `createdDate` is `nullable = false`, so `POST /role` (and every `RolePermission` insert) fails with a constraint violation, which then shows up as a misleading 409 "resource already exists". `UserService` works around it by setting `createdDate` manually.

**Prompt:**
```
Fix auditing in the backend:
1. Create a JpaAuditingConfig @Configuration with @EnableJpaAuditing(dateTimeProviderRef="auditingDateTimeProvider")
   and a DateTimeProvider bean backed by an injectable java.time.Clock (UTC).
2. Create an abstract @MappedSuperclass "AuditableEntity" with @EntityListeners(AuditingEntityListener.class)
   and fields createdAt (Instant, @CreatedDate, nullable=false, updatable=false), updatedAt (Instant,
   @LastModifiedDate), and optionally createdBy/updatedBy with an AuditorAware<String> that reads the
   SecurityContext.
3. Make User, Role, RolePermission (and Permission if needed) extend it. Remove their duplicated
   audit fields and the manual .createdDate(LocalDate.now()) in UserService.
4. Add a @DataJpaTest (Testcontainers Postgres) proving createdAt/updatedAt are set on insert/update.
```

---

<a id="bug-02"></a>
### BUG-02 🔴 Roles are never seeded; no permissions are granted to any role

> **✅ DONE** · `RoleInitializer` + `AdminUserInitializer`, tested.


> ✅ **Resolved by [Phase 1](#phase-1), step [1.5](#phase-1-5)** (`RoleInitializer` + `AdminUserInitializer`). The prompt below is kept for reference; its "POST /auth/register succeeds" test no longer applies.
**Where:** `UserService.java:30` → `RoleService.findByName` throws `EntityNotFoundException`; `PermissionInitializer` seeds only permissions.
**Problem:** On a fresh database, registration fails with 404 "Role … not found". Even after a role row is inserted by hand, no role has any permission, so `/role` endpoints are unreachable. That's a bootstrap deadlock.

**Prompt:**
```
Implement deterministic seeding of roles and their permissions:
1. Prefer Flyway (see PER-01): add migrations that insert base roles (ADMIN, USER) and the
   role↔permission grants for ADMIN. If permissions stay code-driven, keep PermissionInitializer
   but add a RoleInitializer (ApplicationRunner, @Order after permissions) that:
   - ensures roles defined in a "SystemRole" enum exist (ADMIN, USER),
   - grants ADMIN every PermissionDefinition from the registry (idempotent, using Role.replacePermissions
     or add-missing-only to avoid overwriting admin customizations, document which),
   - grants USER a configurable minimal set (possibly empty).
2. Make the initializers idempotent and safe to run concurrently on multiple instances
   (unique constraints + catch DataIntegrityViolationException, or Flyway only).
3. Integration test: on an empty DB the app starts, POST /auth/register succeeds, and the bootstrap
   admin can call GET /role.
```

---

<a id="bug-03"></a>
### BUG-03 🔴 Authority double prefix `ROLE_ROLE_ADMIN`

> **✅ DONE** · Fixed for system roles (`641e42a`), proven by a test. One validation gap moved to [BUG-10](#bug-10).

**Correction:** steps 1 and 2 are done (`SystemRole`, one `ROLE_` prefix). Step 4 is also covered: `BootstrapInitializersTest:85-88` asserts `ROLE_ADMIN` and rejects `ROLE_ROLE_ADMIN`. (An earlier version of this note wrongly said that test didn't exist.)

**Remaining gap, tracked in [BUG-10](#bug-10):** step 3. `CreateRoleRequestDTO.name` is only `@NotNull`, so `POST /role` with `ROLE_MANAGER` still produces `ROLE_ROLE_MANAGER`, and blank names are accepted. Only a user with `role::create` can trigger it. **Closed by BUG-10 (`4b16225`):** names must match `^(?!ROLE_)[A-Z][A-Z0-9_]*$`, at most 50 characters.


> ⚠️ **Handled in [Phase 1](#phase-1), step [1.5](#phase-1-5)** (`SystemRole` names stored without the `ROLE_` prefix).
**Where:** `RoleEnum.java` (`ROLE_ADMIN`), `User.java:61` (`"ROLE_" + role.getName()`).
**Problem:** The DB role name looks up `RoleEnum.ROLE_ADMIN.name()` = `"ROLE_ADMIN"`, and `getAuthorities()` prepends `ROLE_` again. `hasRole('ADMIN')` will never match. `RoleEnum` implementing `GrantedAuthority` with an unused `displayName` adds to the confusion.

**Prompt:**
```
Normalize role naming:
1. Store role names WITHOUT the "ROLE_" prefix in the DB (ADMIN, USER). Rename RoleEnum to
   SystemRole { ADMIN, USER } and remove its GrantedAuthority implementation and unused displayName.
2. In the authority mapping, add exactly one "ROLE_" prefix (or use a GrantedAuthorityDefaults bean
   and keep it consistent everywhere).
3. Validate role names in CreateRoleRequestDTO: @NotBlank, @Size(max=50), @Pattern("^[A-Z][A-Z0-9_]*$"),
   and reject names starting with "ROLE_".
4. Unit test: a user with role ADMIN gets authority "ROLE_ADMIN" (exactly once) plus its permissions.
```

---

<a id="bug-04"></a>
### BUG-04 🔴 Lazy `role` accessed outside a transaction

> **✅ DONE** (2026-12-24) · Root cause in `a5c3b50`, the rest in `f62446b` (back end only). Full build: 252 tests pass (244 before + 8 new), then the formatting check; no `LazyInitializationException` and no open-in-view warning in the log. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. Fetch user, role and permissions in one query | ✅ Already in `a5c3b50` (`findByEmail` with the entity graph); name kept, as the correction allowed |
> | 2. Immutable `AuthenticatedUser`, `User` no longer `UserDetails` | ✅ `shared/security/AuthenticatedUser` record (id, email, names, hash, enabled, locked, authorities as an unmodifiable set; `toString` without the hash). `UserDetailsServiceImpl` builds it in a `@Transactional(readOnly = true)`; the authority mapping moved there from `User.getAuthorities()`. `AuthenticationService` expects it. ArchUnit: no `..entity..` class may implement `UserDetails` |
> | 3. Narrow catch, DEBUG log, `shouldNotFilter` | ✅ Only `JwtException`, `IllegalArgumentException` and `UsernameNotFoundException` leave the request anonymous; a database outage propagates (5xx). Login and logout are skipped, through `PublicEndpoints` (shared with `SecurityConfig`). **Also fixed:** a valid token kept working for a disabled or locked user; the filter now refuses them at the next request |
> | 4. `spring.jpa.open-in-view=false` | ✅ Set, with a comment |
> | 5. End-to-end test | ✅ (`/users/me` part done in BUG-05, `14c65e1`) Bootstrap admin → login → `GET /roles` (`BootstrapInitializersTest`), plus `JwtAuthenticationFilterTest` with a real token (valid; disabled, locked, deleted → 401) and `JwtFilterFailureTest` (outage not swallowed; logout skips the filter). ➖ `GET /users/me` waits for [BUG-05](#bug-05): its DTO still holds the `Role` entity |

**Correction:** the 🔴 failure is fixed and proven by `bootstrapAdminCanLogInAndReadRoles`: `findByEmail` carries the `@EntityGraph`. Remaining work:
- Step 2: `User` still implements `UserDetails` and is stored in the `SecurityContext`.
- Step 3: `JwtAuthenticationFilter` still has `catch (Exception ex)`, so a database outage becomes a 401, the cookie is cleared, and nothing is logged.
- Step 4: `spring.jpa.open-in-view` isn't set.
- Step 5: "register → activate" no longer exists. Use bootstrap admin → login → `GET /users/me`.
- Step 1 can keep the name `findByEmail`. A rename isn't needed.
- Do step 2 together with [BUG-05](#bug-05): both stop the entity from leaving the persistence layer.

**Where:** `User.java:45-46` (`@ManyToOne(fetch = LAZY) Role role`), `User.getAuthorities()`, `UserDetailsServiceImpl`, `JwtAuthenticationFilter:53-59`.
**Problem:** `loadUserByUsername` returns a detached `User` whose `role` (and `role.rolePermissions → permission`) are lazy proxies. `DaoAuthenticationProvider` and the JWT filter then call `getAuthorities()` outside any session, which throws a `LazyInitializationException`. Open-session-in-view doesn't cover servlet filters. In the filter, the exception is swallowed by `catch (Exception)`, so every authenticated request silently becomes anonymous → 401. *(Verify with a test; this is the likely root cause of "authorities" problems.)* Also, the JPA entity is used as the security principal and stored in the `SecurityContext`.

**Prompt:**
```
Decouple the security principal from the JPA entity and load authorities eagerly:
1. Add a repository method that fetches the user with role and permissions in one query:
   @EntityGraph(attributePaths = {"role", "role.rolePermissions", "role.rolePermissions.permission"})
   Optional<User> findWithAuthoritiesByEmailIgnoreCase(String email);
2. Create an immutable "AuthenticatedUser" record implementing UserDetails (id, email, passwordHash,
   enabled, locked, Set<GrantedAuthority>). UserDetailsServiceImpl (@Transactional(readOnly=true))
   maps the entity to it. Remove UserDetails from the User entity.
3. In JwtAuthenticationFilter, catch only io.jsonwebtoken.JwtException / IllegalArgumentException and
   log them at DEBUG. Do not catch every Exception (DB outages must surface as 5xx, not 401).
   Also skip the filter for public paths via shouldNotFilter().
4. Set spring.jpa.open-in-view=false explicitly to make lazy-loading bugs visible.
5. Integration test: register → activate → login → GET /users/me returns 200 with permissions.
```

---

<a id="bug-05"></a>
### BUG-05 🔴 `/users/me` returns a JPA entity

> **✅ DONE** (2026-12-25) · `14c65e1` (back end and front end in one commit). Full build: 256 tests pass (252 before + 4 new), then the formatting check. Front end type-checked with `tsc`. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. `UserProfileResponseDTO` with `RoleSummaryDTO`, no entity in any DTO, ArchUnit | ✅ `id, firstname, lastname, email, role(name, permissions)`; permissions sorted and unmodifiable. ArchUnit `dtosDoNotDependOnEntities`: no `..dto..` class depends on `..entity..` |
> | 2. One mapper for both methods | ✅ `user/mapper/UserMapper` (hand-written, like `RoleMapper`; MapStruct not worth it for two small mappers). `getUserProfileById` deleted: it had no caller (see the correction) |
> | 3. Map inside a read-only transaction, with the BUG-04 query | ✅ `getProfileByUsername` maps inside `@Transactional(readOnly = true)`, on `findByEmail` (role and permissions in one query) |
> | 4. Angular `AuthUserProfileDto` | ✅ `id: number`, `firstname`/`lastname` nullable, `role.permissions: AppPermission[]`. ➖ Generated TS types: left to [FE-05](#fe-05) |
> | 5. JSON shape test | ✅ `UserProfileTest` (full context, not `@WebMvcTest`): bootstrap admin logs in, then `GET /users/me` is compared **strictly** with the expected JSON; no leaked fields; 401 when anonymous. This is also BUG-04's step 5. Run against the old code: 200, but `role` had **no `permissions`**, the field the Angular guard reads |
>
> **Note from [BUG-04](#bug-04) (`f62446b`), corrected:** the old `/users/me` still answered 200 with `open-in-view` off (the role and grants were loaded by the entity graph), but the body never had `role.permissions`, so every front-end permission check would fail.

**Correction:** step 1's `getUserProfileById` has no caller today, because its controller method is commented out. Step 4's `id` should stay a `number` on the frontend. The commented method also uses `hasAuthority('user:read')`, which matches no real permission.

**Where:** `user/dto/response/UserProfileResponseDTO.java` (`Role role`), `UserService.getProfileByUsername`.
**Problem:** Serializing a Hibernate proxy causes `ByteBuddyInterceptor` / lazy serialization errors or infinite recursion. It exposes internal structure (`rolePermissions`, audit fields), and the frontend expects `role.permissions: string[]`, which never exists. Mapping is duplicated in two service methods.

**Prompt:**
```
Fix the user profile API contract:
1. Change UserProfileResponseDTO to: Long id, String email, String firstname, String lastname,
   RoleSummaryDTO role (String name, Set<String> permissions). No entity types in any DTO.
   Add an ArchUnit test: classes in "..dto.." must not depend on classes in "..entity..".
2. Create UserMapper (or use MapStruct across the project, including RoleMapper) and use it in both
   getProfileByUsername and getUserProfileById to remove the duplication.
3. Run the mapping inside a read-only transaction, with the entity-graph query from BUG-04.
4. Update the Angular AuthUserProfileDto to match exactly (id: number). Consider generating TS types
   from the OpenAPI spec (openapi-typescript or ng-openapi-gen) so contracts can't drift again.
5. Add a @WebMvcTest/JSON test asserting the exact JSON shape of GET /users/me.
```

---

<a id="bug-06"></a>
### BUG-06 🟠 `@Async` is a no-op; registration and email are not consistent

> **⏸️ DEFERRED** · No mail is sent today. Applies only when mail returns. **Also received from [CFG-04](#cfg-04):** `application.name` and subjects as properties, the email copy, a plain-text part, the multipart mode, and `FRONTEND_BASE_URL` for links. The sender is already configurable (`MAIL_FROM`).

**Correction:** `@Async` is still on `MailService` without `@EnableAsync`, but nothing calls it. Steps 2 and 4 (registration, resend activation) no longer apply. When invitation mail arrives, keep the idea: publish an event and send with `@TransactionalEventListener(AFTER_COMMIT)` + `@Async`.


> ℹ️ **Reduced by [Phase 1](#phase-1).** Registration no longer sends mail. Apply this prompt only when an email feature (invitation, password reset) is added.
**Where:** `mail/MailService.java:29`, `AuthenticationService.register`.
**Problem:** Without `@EnableAsync`, mail is sent synchronously inside the HTTP request. If SMTP fails, the user is already saved, so they can't re-register ("Email already exists") and can't get a new link. The `RuntimeException(e)` wrap loses meaning, and the `throws MessagingException` on the controller is dead.

**Prompt:**
```
Make email sending reliable and asynchronous:
1. Add @EnableAsync with a dedicated ThreadPoolTaskExecutor bean ("mailExecutor": bounded queue,
   named threads, an AsyncUncaughtExceptionHandler that logs). Use @Async("mailExecutor").
2. Decouple registration from SMTP: in AuthenticationService.register (@Transactional) save the user,
   create the token, and publish a UserRegisteredEvent. Handle it with
   @TransactionalEventListener(phase = AFTER_COMMIT) + @Async to send the email, so mail is only
   sent if the user row committed and SMTP failures don't roll back or block the request.
   (Optional: transactional outbox table for guaranteed delivery with retries.)
3. Add spring-retry (or Resilience4j) retry with backoff around the actual send.
4. Add POST /auth/resend-activation {email} (rate-limited, always returns 202 to avoid enumeration),
   which invalidates the previous token and issues a new one.
5. Make sender address, subject and app name configurable (application.mail.from, application.name),
   remove the hard-coded "contacts@avaodessey.com" and "Avalon Odyssey" strings, and externalize
   subjects to messages.properties for i18n.
6. Rename sendAccountActivationEmail params to match their use, remove the unused CONFIRM_EMAIL
   template reference (that template doesn't exist), and remove unused imports.
```

---

<a id="bug-07"></a>
### BUG-07 🟠 Activation flow: non-atomic, side effects on GET

> **🗑️ OBSOLETE** · The activation flow was removed in Phase 1.

**Correction:** the lesson stays useful: refresh-token rotation in [AUTH-01](#auth-01) must be atomic, for the same reason as step 1 here.


> 🗑️ **Obsolete after [Phase 1](#phase-1), step [1.4](#phase-1-4).** The activation flow is removed. Re-read this only if email activation comes back.
**Where:** `AuthenticationService.activateAccount`, `ActivationTokenService.validateToken/consumeToken`, `AuthenticationController:105`.
**Problem:** Validate → enable → consume is three Redis/DB steps, so two concurrent clicks can both succeed. `@Transactional` here is `jakarta.transaction.Transactional` and doesn't cover Redis. A GET that mutates state gets triggered by email link scanners and prefetchers, which consume the token before the user clicks. The return type is `AuthenticationResponseDTO` but the body is empty. An already-active user isn't handled. Invalid tokens throw `IllegalArgumentException`, which becomes 500.

**Prompt:**
```
Rework account activation:
1. Make token consumption atomic: in RedisActivationTokenStore add consume(tokenHash) using
   redisTemplate.opsForValue().getAndDelete(key) (Redis GETDEL). Call it first, then enable the user.
   Remove the validate-then-consume sequence and the unused invalidateToken if not needed.
2. Change the endpoint to POST /auth/activate with body {token}. The email link points to the Angular
   page /auth/activate?token=..., which calls the POST, so link scanners can't burn tokens.
3. Throw a dedicated InvalidActivationTokenException → 400 with business code, and handle
   "already enabled" idempotently (return 200/204).
4. Use org.springframework.transaction.annotation.Transactional.
5. Make the TTL configurable (application.security.activation.ttl=15m) instead of a constant.
6. Tests: valid token activates once; second use → 400; expired token → 400; concurrent activation
   (two threads) → exactly one success.
```

---

<a id="bug-08"></a>
### BUG-08 🟠 Wrong `@Param` import

> **✅ DONE** · Fixed in `8092269`. The ArchUnit rule moves to ARC-02.

**Where:** `role/repository/RoleRepository.java:4` (`io.lettuce.core.dynamic.annotation.Param`).
**Problem:** It only works by accident, because Boot compiles with `-parameters`. It couples the JPA repository to the Redis client library.

**Prompt:**
```
In RoleRepository replace `import io.lettuce.core.dynamic.annotation.Param;` with
`import org.springframework.data.repository.query.Param;`. Remove unused imports (Page, Pageable).
Search the whole backend for any other io.lettuce imports outside infrastructure/redis and fix them.
Add an ArchUnit rule: only ..infrastructure.redis.. may depend on io.lettuce.. and org.springframework.data.redis..
```

---

<a id="bug-09"></a>
### BUG-09 🟠 Role pagination validation is wrong

> **✅ DONE** (2026-12-24) · `065ac4d` (back end only; no front-end caller of `/roles` yet). Full build: 210 tests pass (200 before + 10 new), then the formatting check. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. `Pageable`, or the record with `Integer` fields and defaults | ✅ The record: `Integer` fields defaulted in a compact constructor (page 0, size 20), then `@Min(0)` page and `@Min(1) @Max(100)` size. `@ParameterObject` replaces the odd `@NotNull`; Swagger shows four optional query parameters. The record was preferred to `Pageable`, which sorts on any property and documents less clearly |
> | 2. Whitelisted sort fields | ✅ `sort` = `id`, `name` or `createdAt`, `direction` = `asc` or `desc` (`@Pattern`); `id` is added as a tie-breaker so the order is stable across pages |
> | 3. Shared generic `PageResponse<T>` | ✅ `shared/web/PageResponse<T>` with `totalPages` and `from(page, mapper)`. `RolePageResponseDTO` and `RoleMapper.toPageDto` deleted |
> | 4. N+1 | ➖ Left to [PER-03](#per-03), the last step of stage A5. **Done in `10a1468`** |
> | 5. MockMvc tests | ✅ `RolePagingTest`: no parameters → 200 with size 20; size and page applied; sort by name desc and the default id order; 400 naming the parameter for `size=500` (refused, not capped), `size=0`, `page=-1`, `sort=password`, `direction=sideways`, `page=abc`. `ApiDocsExposedTest` checks the documented parameters. The `page=0&size=20` workaround is removed from three test classes |
>
> Extra: a query value that can't be converted (`page=abc`) now answers "invalid value"; it used to return Spring's conversion message, which names Java types (same rule as [ERR-01](#err-01)).

**Correction (historical):** `GET /role` without parameters still returns 400. Tests currently work around it with `page=0&size=20`, so update those calls when this is fixed.

**Where:** `role/dto/request/RolePageRequestDTO.java:10-12`, `RoleController.getRoles`.
**Problem:** `@Min(20)` on `size` (meant to be a default, or `@Min(1)`). Primitive `int` defaults to 0, so `GET /role` without params → 400. `@Valid @NotNull` on a query-bound record is unusual. Sorting is fixed.

**Prompt:**
```
Fix role listing pagination:
1. Use Spring Data's Pageable directly with @PageableDefault(size = 20, sort = "id") and set
   spring.data.web.pageable.max-page-size=100. Or keep the record with Integer fields, defaults
   (page=0, size=20) applied in a compact constructor, and constraints @Min(0) page, @Min(1) @Max(100) size.
2. Allow whitelisted sort fields only (id, name, createdAt) to prevent sorting on arbitrary properties.
3. Create a reusable generic PageResponse<T>(List<T> content, int page, int size, long totalElements,
   int totalPages) in a shared package and use it instead of RolePageResponseDTO.
4. Fix the N+1 (see PER-03).
5. MockMvc tests: no params → 200 with size 20; size=500 → capped/400; page=-1 → 400.
```

---

<a id="bug-10"></a>
### BUG-10 🟠 PATCH requires all fields

> **✅ DONE** (2026-12-24) · `4b16225` (back end only). Full build: 240 tests pass (210 before + 30 new), then the formatting check. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | Added from BUG-03: role-name rules | ✅ `RoleNameRules`, shared by create and update: `^(?!ROLE_)[A-Z][A-Z0-9_]*$`, at most 50 characters. No spaces allowed, so the `trim()` calls (and their NPE) are gone |
> | 1. PATCH: no `@NotNull`, validate when present | ✅ Null = unchanged; a present `name` is `@Size(min = 1, max = 50)` plus the pattern; `permissions` replaces the whole set. Kept PATCH (not PUT) |
> | 2. Create: `@NotBlank @Size @Pattern`, `permissions` `@NotNull`, `Set<@NotBlank String>` | ✅ As asked; `permissions` may be empty |
> | 3. `DELETE /roles/{id}`, 409 when users hold it | ✅ `role:delete`, 204. 409 `RESOURCE_IN_USE` with the number of holders, counted in JPQL in `RoleRepository` (a `UserRepository` call would create a `role` ↔ `user` cycle). `fk_users_role` stays as the safety net. Grants go with the role |
> | 4. Protect system roles (priority) | ✅ `system` column (`V3__role_system_flag.sql`, which also marks existing ADMIN and USER rows); `RoleInitializer` creates them with `Role.system(…)`. Rename or delete of a system role, and any change to ADMIN's permissions, is 409 `PROTECTED_RESOURCE`. Sending the current values back is allowed. USER's permissions stay editable. `RoleResponseDTO` exposes `system`. The ADMIN rename that stopped the application at startup is no longer possible |
> | 5. Plural paths | ✅ Already `/roles` and `/users`; the front end doesn't call them yet |
> | 6. 404 via `ResourceNotFoundException`, each branch tested | ✅ `RoleManagementTest` (29 cases: create and PATCH validation, PATCH semantics, delete branches, system roles) and `MigrationTest` (V3 on an existing database) |
>
> New in the catalog: `PROTECTED_RESOURCE` and `RESOURCE_IN_USE` (both 409), thrown with the reusable `BusinessRuleException`.

**Added from [BUG-03](#bug-03):** validate role names here too: `@NotBlank`, `@Size(max = 50)`, `@Pattern("^[A-Z][A-Z0-9_]*$")`, and reject names starting with `ROLE_`.

**Correction:** the ADMIN role can still be renamed or emptied through `PATCH`. `RoleInitializer` restores missing grants, so an emptied ADMIN recovers at the next restart. A **renamed** ADMIN is much worse: no user holds `ADMIN` any more, so `AdminUserInitializer` tries to recreate the admin, finds the email taken, and **stops the application at startup**. Treat step 4 as the priority.

**Where:** `role/dto/request/UpdateRoleRequestDTO.java`, `RoleService.updateRole`.
**Problem:** `@NotNull` on `name` and `permissions` contradicts the null checks in the service and PATCH semantics. `CreateRoleRequestDTO` allows a blank name, and `name().trim()` can NPE before validation in other callers. There's no DELETE endpoint although `role::delete` exists. System roles (ADMIN) can be renamed or stripped of permissions, which locks everyone out.

**Prompt:**
```
Clean up the Role API:
1. UpdateRoleRequestDTO: remove @NotNull; validate when present (@Size(min=1,max=50) + pattern on
   name). Keep PATCH semantics (null = unchanged). Or switch to PUT with full replacement, but be consistent.
2. CreateRoleRequestDTO: name @NotBlank @Size @Pattern, permissions @NotNull (may be empty), element
   constraints Set<@NotBlank String>.
3. Add DELETE /role/{id} guarded by role::delete. Refuse (409) when users are still assigned to it.
4. Protect system roles: add a `system` boolean column; system roles can't be deleted or renamed, and
   ADMIN can't lose role::* permissions.
5. Use plural, consistent resource paths: /roles, /users (update the frontend accordingly).
6. Return 404 via a ResourceNotFoundException (see ERR-01) and test each branch.
```

---

<a id="bug-11"></a>
### BUG-11 🟡 `IllegalArgumentException` for business rules

> **✅ DONE** (2026-12-23) · `157a6d5`. Full build: 181 tests pass, then the formatting check. Details in `realized tasks explanation.md`.
>
> | Prompt item | Result |
> |---|---|
> | Domain exception hierarchy | ✅ `shared/error/BusinessException` (abstract, carries a `BusinessErrorCodes` entry and a client-safe message), `ResourceNotFoundException` (404 `ENTITY_NOT_FOUND`) and `ResourceAlreadyExistsException` (409 `ENTITY_ALREADY_EXISTS`). One `@ExceptionHandler(BusinessException.class)` takes the status from the code. This is the hierarchy of [ERR-01](#err-01) step 2, without the format change |
> | `EmailAlreadyUsedException` (409 or silent 202) | ✅ As `ResourceAlreadyExistsException`, **409**: only an admin creates users, so it reveals nothing to an outsider (documented in `UserService`). The silent 202 was for self-registration, which no longer exists |
> | `InvalidActivationTokenException` | ➖ Not needed: activation was removed in Phase 1 |
> | Convert every `new IllegalArgumentException` / `new RuntimeException` | ✅ `UserService` (duplicate email, unknown id: 500 → 409/404), `MailService` (`RuntimeException` → Spring's `MailPreparationException`, now 503 via a `MailException` handler). `RoleService` and `UserService` no longer throw JPA's `EntityNotFoundException`/`EntityExistsException`; those handlers stay for Hibernate's own throws but return only the catalog text (their message names internal classes). Startup checks (`*Properties`, initializers) keep `IllegalArgumentException`/`IllegalStateException`, as the correction says |
> | Tests for each mapped status | ✅ `RoleErrorsTest` (409, 404, 404 over HTTP), `UserServiceTest` (3), `GlobalExceptionHandlerTest` (+3). ArchUnit rule `servicesAndControllersThrowBusinessExceptions`, broken once on purpose to check it fails |
>
> The response format is unchanged; RFC 9457 and string codes come with [ERR-01](#err-01).

**Correction (historical):** the remaining cases are `UserService.java:25` and `:48`. `MailService` also wraps in `RuntimeException`. The startup checks in `AuthCookieProperties` are correct uses of `IllegalArgumentException` and must stay.

**Where:** `UserService.java:27,51`, `ActivationTokenService.java:42,53`.
**Problem:** These fall into the catch-all handler and become 500 with the raw message ("Email already exists"). They should be 409/400/404.

**Prompt:**
```
Replace IllegalArgumentException used for business conditions with the domain exception hierarchy
from ERR-01: EmailAlreadyUsedException (409, or return 202 silently on register to avoid enumeration,
document the choice), ResourceNotFoundException (404), InvalidActivationTokenException (400).
Grep the backend for "new IllegalArgumentException" and "new RuntimeException" and convert each one.
Add tests for each mapped status.
```

---

<a id="err-01"></a>
### ERR-01 🟠 Error contract and exception design

> **✅ DONE** (2026-12-23) · `ae36534` (back end and front end in one commit). Full build: 185 tests pass, then the formatting check. Front end type-checked with `tsc`; its specs run once [FE-09](#fe-09) is fixed. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. RFC 9457 with `code`, trace id, `timestamp`, `errors` | ✅ Every error is `application/problem+json`: `type` (`about:blank`), `title` (catalog), `status`, `detail`, `instance` (request path), `code` (the catalog constant name, e.g. `ENTITY_NOT_FOUND`), `timestamp`, `errorId` (5xx only) and `errors` (`[{field, message}]`, validation only). Built in one place, `shared/error/ProblemDetails`. No `spring.mvc.problemdetails.enabled` (see the correction): `handleExceptionInternal` now enriches Spring's own `ProblemDetail` instead of converting it. A per-request trace id waits for [LOG-01](#log-01) |
> | 2. `BusinessException` + `ErrorCode` enum, one handler | ✅ Done in [BUG-11](#bug-11). `BusinessErrorCodes` lost its numeric codes (they looked like HTTP statuses); the constant name is now the code. Six unused entries removed. The class keeps its name to avoid a rename across the code |
> | 3. `MessageSource` (en/fr/ar) | ➖ Not done: the front end has no i18n yet. The stable `code` lets the client translate; server-side messages can follow when the front end gets languages |
> | 4. Same body from the security handlers | ✅ `ProblemDetailWriter`, shared by `RestAuthenticationEntryPoint` (401) and `RestAccessDeniedHandler` (403) |
> | 5. Rename `handler`, delete `ExceptionResponse` | ✅ The package was already `shared/error` ([ARC-02](#arc-02)). `ExceptionResponse` deleted, with the `exceptionDec` typo |
> | 6. OpenAPI + tests for 400/401/403/404/409/500 | ✅ `ProblemDetailsOpenApi`: a `ProblemDetail` schema listing every `code`, `4XX`/`5XX` responses on every operation (springdoc didn't infer them). Tests cover every status and the full shape (`GlobalExceptionHandlerTest`, `RoleErrorsTest`, `PublicEndpointsSecurityTest`, `ApiDocsExposedTest`) |
> | 7. Angular interceptor | ✅ `core/models/api-problem.ts` (`ApiProblem`, `isApiProblem`, `toApiProblem`, with a spec). The interceptor shows `detail` on 400 and the `errorId` on 500/503. The login page branches on `BAD_CREDENTIALS` and shows a "Login failed" toast (the interceptor shows none for 401) |
>
> Not done: errors raised before Spring MVC (e.g. the firewall rejecting `;`) still get Spring Boot's `/error` body. Follow-up for stage B: `login-page.html` never displays `errorMessage` (see [FE-09](#fe-09)). **Update (2026-12-27):** done: the login page shows its error since FE-08 (`52c543b`, in a live region), with texts by `code` since FE-03 (`da60ed9`) and translated since FE-07 (`05ccb50`). The first point (errors before Spring MVC) was not rechecked.

**Correction (historical): done by SEC-03:** `httpStatus` is used, the security handlers use catalog codes, the `errors` map is filled, and there is an `errorId` for 5xx.

**Still open:** `ProblemDetail` (RFC 9457), ~~the `BusinessException` hierarchy~~ (done in [BUG-11](#bug-11), `157a6d5`), stable string codes, the `exceptionDec` typo, `timestamp`, `MessageSource`, and the `handler` package rename.

**Correction to the prompt:** step 1 says `spring.mvc.problemdetails.enabled=true`. Don't set it: `GlobalExceptionHandler` already extends `ResponseEntityExceptionHandler`, so remove the `handleExceptionInternal` conversion instead. In step 4, the frontend isn't reading any of this yet, so migrate both sides in one change.

**Where:** `handler/*`.
**Problem:**
- `BusinessErrorCodes.httpStatus` is declared but never used. Handlers hard-code statuses that contradict it (ACCOUNT_LOCKED is FORBIDDEN in the enum but UNAUTHORIZED in the handler).
- Business codes are arbitrary (304/404/409/410/500 look like HTTP codes but aren't).
- The field is named `exceptionDec` (a typo). Validation errors are a `Set<String>` with no field names, while the `errors` map is never filled.
- The security handlers build their own format with `businessCode = 401/403`.
- No timestamp, path, or trace id. No standard (RFC 9457).

**Prompt:**
```
Design a single, standard error contract for the API:
1. Adopt RFC 9457 Problem Details (Spring's ProblemDetail, spring.mvc.problemdetails.enabled=true)
   with extension properties: code (stable string such as "AUTH_BAD_CREDENTIALS", "ROLE_NOT_FOUND"),
   traceId, timestamp, and errors (list of {field, message} for validation).
2. Create an abstract BusinessException(ErrorCode code, Object... args) extends RuntimeException, plus
   subclasses (ResourceNotFoundException, ConflictException, ...). ErrorCode is an enum carrying
   HttpStatus + a message key. A single @ExceptionHandler(BusinessException.class) uses
   code.getHttpStatus(), so statuses can't diverge again.
3. Resolve messages through MessageSource (messages_en/fr/ar.properties) using Accept-Language,
   matching the frontend's i18n languages.
4. Make RestAuthenticationEntryPoint and RestAccessDeniedHandler produce the SAME ProblemDetail body
   (share a ProblemDetailWriter component).
5. Rename package "handler" to "common.error" (or "shared.web.error"). Delete ExceptionResponse.
6. Document the error format in the OpenAPI spec (@ApiResponse with a ProblemDetail schema) and add
   tests asserting the JSON for 400/401/403/404/409/500.
7. Update the Angular error interceptor to read `detail`/`code`/`errors` from this format.
```

---

<a id="per-01"></a>
### PER-01 🟠 Schema managed by Hibernate in production

> **✅ DONE** (2026-12-15) · `f79c327`. Full build: 165 tests pass, then the formatting check. Details in `realized tasks explanation.md`.
>
> | Prompt step (as corrected below) | Result |
> |---|---|
> | 1. Dependencies and `V1__init_schema.sql` | ✅ `spring-boot-starter-flyway` + `flyway-database-postgresql` (Flyway 12.4.0 from the Boot 4.1.2 BOM). `V1` was written by hand, using Hibernate's exported DDL as a reference. It has the per-table sequences (`increment by 50`), the `version` and audit columns, named primary/unique/foreign keys, indexes `idx_users_role_id` and `idx_role_permission_permission_id`, `on delete cascade` from a role to its grants (deleting a role or permission still in use is refused), and `ck_users_email_normalized`. No `lower(email)` index: the check keeps emails lower-case, so `uk_users_email` is enough |
> | 2. Seed in SQL | ❌ Not done, on purpose (see the correction): permissions, roles and the admin stay in `bootstrap/` |
> | 3. `validate` everywhere, no `show-sql` in prod | ✅ `ddl-auto: validate` once in `application.yml` for every profile. Prod has no `show-sql`/`format_sql`. Dev logs SQL through `logging.level.org.hibernate.SQL: debug` |
> | 4. Test against a fresh Postgres | ✅ The test profile no longer uses `create-drop`, so every Spring test runs the migrations and Hibernate validates them. `MigrationTest` (4 tests) checks the history table, the email check and both delete rules |
>
> **Also:** the entities now name the same constraints, foreign keys and indexes as the SQL, and `users.role_id` is `NOT NULL`. README has a "Database migrations" section. Not done: `open-in-view: false` (belongs to [BUG-04](#bug-04)), `baselineOnMigrate` (no environment has data, and it could hide a wrong database). ⚠️ A local database created by `ddl-auto` makes startup stop ("non-empty schema without schema history table"): recreate it once with `docker compose down -v`.

**Correction:**
- Step 1: in Spring Boot 4, `flyway-core` alone doesn't auto-configure anything. Use **`spring-boot-starter-flyway`** + `flyway-database-postgresql` (both verified in the 4.1.1 BOM).
- Step 2: don't seed through SQL. Permissions come from the code enums and the admin from env vars, and the Phase 1 initializers already do this idempotently and are tested. Flyway owns the **schema**, the initializers own the **seed**.
- Table names are `users`, `role`, `permission`, `role_permission`. ~~`User`/`Permission`/`RolePermission` use sequences and `Role` uses IDENTITY, so the baseline must match, or do [PER-02](#per-02) first.~~ Since [PER-02](#per-02) (`166271b`), every table uses its own sequence (`users_seq`, `role_seq`, `permission_seq`, `role_permission_seq`, increment 50), `role` and `users` have a `version` column, and `role_permission` has the unique constraint `uk_role_permission_role_permission`. Since the [BUG-01](#bug-01) improvements (`bbbeda6`), all four tables also have `created_at` (`timestamptz NOT NULL`), `created_by`, `updated_at` (`timestamptz`) and `updated_by`. Since [ARC-04](#arc-04) (`bed3daf`), `users` has no `username`, `domain_name` or `birth_date`, and `email` is `NOT NULL` with the unique constraint `uk_users_email` (stored lower-case). The baseline must create exactly these.
- Write the baseline **last** in stage A3, after the [BUG-01](#bug-01) improvements and [ARC-04](#arc-04), which also change the schema. Then `V1` describes the final schema instead of needing `V2`/`V3` right away.
- The test profile uses `ddl-auto: create-drop`. Change it to `validate` so tests run the real migrations.

**Where:** `application-prod.yml` (`ddl-auto: update`, `show-sql: true`, `format_sql`).
**Problem:** `ddl-auto: update` never drops or renames columns, can't do data migrations, can't be reviewed, and can corrupt prod. `show-sql` in prod floods logs and may leak data.

**Prompt:**
```
Introduce Flyway for schema management:
1. Add org.flywaydb:flyway-core and flyway-database-postgresql. Create
   src/main/resources/db/migration/V1__init_schema.sql generated from the current entities
   (users, role, permission, role_permission) with proper PKs, FKs (ON DELETE rules),
   UNIQUE constraints (users.email lower-case unique index, role.name, permission.name,
   (role_id, permission_id) unique), NOT NULL and indexes on FK columns.
2. V2__seed_roles_permissions.sql for base roles/permissions (see BUG-02).
3. Set spring.jpa.hibernate.ddl-auto=validate in all profiles (dev included, to catch drift early)
   and spring.jpa.show-sql=false in prod. Use logging.level.org.hibernate.SQL=DEBUG in dev only.
4. Add a Testcontainers-based test that boots the app against a fresh Postgres and runs migrations.
```

---

<a id="per-02"></a>
### PER-02 🟡 Entity modelling issues

> **✅ DONE** (2026-12-15) · `166271b`. Full build: 131 tests pass, then the formatting check. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. One ID strategy | ✅ `SEQUENCE` everywhere, one named sequence per table, `allocationSize = 50`. `Role` no longer uses IDENTITY. No UUIDs: ids aren't exposed publicly as identifiers that need to be unguessable (access is checked by permissions) |
> | 2. `equals`/`hashCode` | ✅ `Permission` by its immutable `name`. `Role`, `RolePermission`, `User` by id with a constant `hashCode`, using `instanceof` and getters so Hibernate proxies compare correctly. `Role` isn't compared by name, because a role can be renamed |
> | 3. `Permission.rolePermissions` | ✅ Already removed in [ARC-02](#arc-02) (`47b3f2e`) |
> | 4. Unique grant + `@Version` | ✅ `uk_role_permission_role_permission` on `(role_id, permission_id)`; `@Version` on `Role` and `User`. A stale update returns **409** `CONCURRENT_MODIFICATION` (code 411), with no entity details |
> | 5. `LocalDate` → `Instant` | ✅ Done with the [BUG-01](#bug-01) improvements (`AuditableEntity`, `bbbeda6`) |
> | 6. Restricted construction | ✅ Protected no-arg constructors; `Permission.named`, `Role.named`, `role.rename`; `RolePermission` is created only by `Role`; grants are read-only from outside; `User`'s builder takes only creation fields (no id, version or dates) |
> | 7. Unit test `replacePermissions` | ✅ `RoleTest` (13 tests, transient and saved permissions), plus `RolePersistenceTest` (3 tests on Postgres) |
>
> ⚠️ Existing dev databases must be recreated (`docker compose down -v`): with `ddl-auto: update`, the new sequences would start at ids that already exist. Out of scope: the LDAP fields on `User` ([ARC-04](#arc-04)).

**Where:** `User.java:30` (`@GeneratedValue` AUTO → SEQUENCE), `Role.java:26` (IDENTITY), `Permission.java:20,31-40`, `RolePermission`.
**Problem:**
- Inconsistent ID strategies (one shared `*_seq`, the other IDENTITY, which disables JDBC batching).
- `Permission.equals/hashCode` uses a mutable `id` plus `name`, so the hash changes after persist and breaks `HashSet` membership (it's used in `replacePermissions`). `Role` and `RolePermission` have no equals/hashCode.
- `Permission.rolePermissions` has `cascade = ALL, orphanRemoval = true` from the permission side, so deleting a permission silently deletes grants. The bidirectional collection is unnecessary.
- `LocalDate` for audit fields loses time and timezone.
- There's no unique constraint on `(role_id, permission_id)`, and no `@Version` for optimistic locking.
- `@Builder` + `@AllArgsConstructor` + `@Setter` on entities allows building invalid state. Lombok `@Data` and `@ToString` risks on lazy relations.

**Prompt:**
```
Harden the JPA entity model:
1. Use one ID strategy everywhere: GenerationType.SEQUENCE with a per-table sequence and
   allocationSize=50 (supports batching), or UUIDv7 if IDs are exposed publicly. Reflect this in Flyway.
2. Implement equals/hashCode following the Hibernate-recommended pattern: based on a natural/business
   key that never changes (Permission.name, Role.name), or id-based with getClass/proxy-safe checks and
   a constant hashCode. Apply to Permission, Role, RolePermission, User.
3. Remove Permission.rolePermissions (unidirectional from RolePermission is enough), or at least
   remove cascade/orphanRemoval there.
4. Add @Table(uniqueConstraints = @UniqueConstraint(columnNames={"role_id","permission_id"})) and
   @Version Long version on aggregate roots (Role, User).
5. Replace LocalDate audit fields with Instant (done via AuditableEntity in BUG-01).
6. Restrict entity construction: protected no-args constructor for JPA, static factory methods or
   builders that enforce invariants, no public setters for ids/collections.
7. Unit test Role.replacePermissions with transient and persisted Permission instances.
```

---

<a id="per-03"></a>
### PER-03 🟡 N+1 queries and a per-request DB hit

> **✅ DONE** (2026-12-24) · `10a1468` (back end only). Full build: 244 tests pass (240 before + 4 new), then the formatting check; no Hibernate "paging in memory" warning in the log. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. Two-step fetch, or a global batch size | ✅ Both. `RoleRepository.findPageOfIds(pageable)` pages the ids (sorted), then `findAllWithPermissionsByIdIn(ids)` loads those roles with grants and permissions in one query (entity graph), put back in page order; an empty page skips the second query. `hibernate.default_batch_fetch_size: 50` is the global safety net |
> | 2. Assert a constant query count | ✅ `RoleQueryCountTest`, with Hibernate statistics on for that class only (no extra library): a page of 2 and of 20 cost the same, at most 3 statements; sorting adds none; a page past the end costs at most 2. Checked against the old code, put back temporarily: 12 statements for a page of 2, **30** for a page of 20; 4 with only the batch size. The test fails on both |
> | 3. JWT filter: trust the token or cache | ➖ Kept as the correction asked: the user is loaded on every request, so disabling a user is immediate (true only since [BUG-04](#bug-04), `f62446b`: before, the filter didn't check the account status). `UserRepository.findByEmail` already loads user, role and permissions in one query (entity graph); a new test proves an authenticated request costs exactly one statement more. No cache until a measurement justifies one |

**Correction:** step 3: keep loading the user per request. It's what makes "disable a user" immediate, and a primary-key style lookup is cheap. Cache later, only if measurements justify it.

**Where:** `RoleService.findRolesPage` → `RoleMapper.toDto` (lazy `rolePermissions`, then lazy `permission`), `JwtAuthenticationFilter` loading the user on every request.

**Prompt:**
```
Remove N+1 queries in role listing and auth:
1. For paging roles, do a two-step fetch: page the ids (SELECT r.id FROM Role r ...) and then load
   them with @EntityGraph(attributePaths={"rolePermissions","rolePermissions.permission"}) using
   WHERE r.id IN :ids. Or set hibernate.default_batch_fetch_size=50 as a global safety net.
2. Enable Hibernate statistics in tests and assert the query count for GET /roles stays constant
   (e.g. with datasource-proxy or io.hypersistence QueryCountHolder).
3. For the JWT filter, either trust the token's authorities (short-lived tokens, see SEC-09) or cache
   the AuthenticatedUser per email in Redis/Caffeine with a short TTL, evicted when a user's role or
   that role's permissions change.
```

---

<a id="per-04"></a>
### PER-04 🟡 Transaction boundaries

> **✅ DONE** (2026-12-23) · `c4abc23`. Full build: 171 tests pass, then the formatting check. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. Spring `@Transactional` only, enforced | ✅ No `jakarta.transaction` import was left; ArchUnit rule `onlySpringTransactionalIsUsed` now keeps it that way. A second rule, `controllersAreNotTransactional`, forbids `@Transactional` on a controller class or method. Both were broken on purpose once and failed |
> | 2. `@Transactional` on writes, `readOnly` on reads | ✅ `UserService.saveUser` (duplicate check and insert in one transaction), `findById` read-only, `PermissionService` read-only at class level. `RoleService` already had them. The unused `saveUser(User)`, which bypassed the service's checks, was deleted. `register`/`activateAccount` no longer exist |
> | 3. Batched permission sync | ✅ `PermissionRepository.findAllNames()` (names only, one query), then one `saveAll` for the missing ones. Plus JDBC batching in `application.yml` (`hibernate.jdbc.batch_size: 50`, `order_inserts`, `order_updates`), so `saveAll` really reaches the database in batches |
> | 4. `AuthenticationService` without `UserRepository` | ✅ Already done before |
>
> Tests: `PermissionInitializerTest` (one read, one batch write, no other repository call), `JdbcBatchingTest`. Not done: `open-in-view: false` ([BUG-04](#bug-04)).

**Correction (historical):** done: no `jakarta.transaction` import remains, and `AuthenticationService` no longer touches `UserRepository`. Open: `UserService.saveUser`/`findById` have no transaction, step 3's batch query, and the ArchUnit rule. "Register" and "activateAccount" no longer exist.

**Where:** `AuthenticationService` uses `jakarta.transaction.Transactional`; others use Spring's. `UserService.saveUser`, `findById` and `register` have no transaction. `PermissionInitializer` is `@Transactional` on `ApplicationRunner.run`, which works but is mixed with per-row `existsByName` checks (N queries).

**Prompt:**
```
Standardize transactions:
1. Use only org.springframework.transaction.annotation.Transactional across the backend
   (add an ArchUnit rule forbidding jakarta.transaction.Transactional).
2. Put @Transactional on application-service methods that write (register, activateAccount, role
   save/update) and @Transactional(readOnly = true) on read methods. Keep controllers transaction-free.
3. PermissionInitializer: load all existing names in one query (findAllNames()), compute the missing
   set and saveAll in a single batch.
4. Remove AuthenticationService's direct UserRepository dependency: go through UserService so each
   aggregate has a single owner.
```

---

<a id="arc-01"></a>
### ARC-01 🟠 Permission registry violates Open/Closed; test code in `main`

> **✅ DONE** (2026-12-24) · `327c94b` (back end and front end in one commit, 29 files). Full build: 200 tests pass (185 before + 15 new), then the formatting check. Front end type-checked with `tsc`. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. Move `PermissionDefinition` to a shared package | ✅ `shared/security/permission`, with the new `PermissionProvider` and `RequiresPermission`. It also documents the format (`FORMAT`) |
> | 2. One `PermissionProvider` bean per feature | ✅ `RolePermissionProvider`, `UserPermissionProvider`. `PermissionRegistry` injects `List<PermissionProvider>` and imports no feature. It also stops the startup on a value outside `<domain>:<action>` or declared twice. ArchUnit: the cycle exception is removed, and a new rule forbids `permission` from importing `role`, `user` or `auth` |
> | 3. Delete `ProductPermissions` from `src/main` | ✅ Deleted with the `products` package. Test-only `ExampleInvoicePermissions` shows the pattern. The log now says 8 permissions, not 12 |
> | 4. One format everywhere | ✅ `role:read` (single colon, as in the front end). `V2__permission_names_single_colon.sql` renames the rows in place, so grants (by id) are kept; V1 untouched (checksum). Angular `AppPermission` now lists exactly `role:*` and `user:*`; the fictional `invoice:*` is gone. ➖ Generating the TS union from an endpoint: not done, no `GET /permissions` yet (see [FE-05](#fe-05)) |
> | 5. Replace `PermissionExpressions` | ✅ `@RequiresPermission(RolePermissions.Names.READ)`, a `@PreAuthorize("hasAuthority('{value}')")` meta-annotation resolved by the `AnnotationTemplateExpressionDefaults` bean in `SecurityConfig`. `Names` constants in each enum make a typo a compile error. `PermissionExpressions` deleted |
> | 6. Prune permissions no longer in code | ✅ Logged as a WARN by `PermissionInitializer`, never deleted (a grant may point to them) |
>
> Tests: `PermissionRegistryTest` (union, 7 malformed values, duplicates), `RequiresPermissionTest` (every permission an endpoint requires is registered), `MigrationTest` (V2 on a separate schema keeps the grant), `PermissionInitializerTest` (a stale row is kept). Note for existing databases: the old `product::*` rows become `product:*` and are listed by the WARN; `docker compose down -v` removes them in dev.

**Correction (historical):** `ProductPermissions` still ships in `src/main` and seeds real rows. Also note that the frontend uses `user:read` while the backend uses `role::read`.

**Where:** `infrastructure/permission/PermissionRegistry.java`, `products/ProductPermissions.java` ("only for test"), `role/permissions/PermissionExpressions.java`.
**Problem:** Every new domain requires editing infrastructure code. A fake `product` domain ships to production and seeds DB permissions. `PermissionExpressions` needs one method per permission (it won't scale). There are three naming formats (`role::read` in the backend, `user:read` in the frontend, `PermissionDefinition` in the `entity` package although it isn't an entity).

**Prompt:**
```
Make permissions self-registering and consistent:
1. Move PermissionDefinition to a shared package (e.g. com.association.assofin.shared.security).
2. Let each domain contribute its permissions as a Spring bean:
   @Bean PermissionProvider rolePermissions() { return () -> List.of(RolePermissions.values()); }
   PermissionRegistry injects List<PermissionProvider> and flattens them. Infrastructure no longer
   imports domain enums.
3. Delete products/ProductPermissions from src/main (move an example to src/test or to docs).
4. Choose ONE permission string format, e.g. "<domain>:<action>" ("role:read"), and apply it in the
   backend enums, the Flyway seed, and the Angular AppPermission type (ideally generate the TS union
   from an endpoint such as GET /permissions or from the OpenAPI spec).
5. Replace the per-permission PermissionExpressions methods with direct constants in @PreAuthorize:
   @PreAuthorize("hasAuthority('" + RolePermissions.Names.READ + "')") using compile-time String
   constants nested in the enum, or a custom meta-annotation @RequiresPermission(RolePermissions.READ)
   backed by an AuthorizationManager.
6. Optionally prune permissions in the DB that no longer exist in code (log them, don't auto-delete grants).
```

---

<a id="arc-02"></a>
### ARC-02 🟡 Package and naming inconsistencies

> **✅ DONE** · Commit `47b3f2e` (2026-12-13), explained in `realized tasks explanation.md`. `./mvnw clean verify`: 114 tests pass (105 + 9 architecture rules).
> - **Layout:** `handler` → `shared/error`, `security` → `shared/security`, `mail` → `shared/mail`, `infrastructure/persistence` → `shared/persistence`, `infrastructure/bootstrap` → `bootstrap`, the permission registry and expressions → `permission`, `role/dto/mapper` → `role/mapper`. The `infrastructure` catch-all is gone.
> - **Routes:** `/role` → `/roles`, like `/users`. The front end doesn't call it yet; stage B4 aligns it. **Update (2026-12-27):** stage B4 is done: the front end's API types are generated from the contract (FE-05 `225d4fe`), so they know `/roles`. No screen calls it yet; the role screens come with their feature.
> - **Cycle removed:** the unused `Permission.rolePermissions` back-reference (inverse side only, no schema change) made `permission` depend on `role`.
> - **`ArchitectureTest` (ArchUnit 1.5.1):** controllers, entities and repositories in their own packages; controllers don't use repositories; entities and repositories don't depend on upper layers; `shared` never depends on a feature; nothing depends on `bootstrap`; feature packages are free of cycles; only a `..redis..` package may use the Redis client (from BUG-08).
> - **Differs from the prompt on purpose:** the feature-internal layout keeps `controller/service/repository/entity/dto` instead of `api/application/domain`. It was already the same in every feature, and renaming would touch every file for little gain.
> - **Handed over to [ARC-01](#arc-01):** the cycle rule ignores `PermissionRegistry` and `PermissionExpressions`, which still list every feature's permission enum. ARC-01 is done when that exception can be deleted. **Done in `327c94b`: the exception is deleted.**

**Correction:** in the target layout, `RedisActivationTokenStore` and `ActivationTokenStore` no longer exist. Use `RefreshTokenStore` as the port example. `RegistrationResponseDTO` is already deleted. Also move the BUG-08 ArchUnit idea here: only `..infrastructure.redis..` may use the Redis client. `security/cookie` fits under `shared/security`.

**Where:** backend root packages.
**Problem:** `handler` (actually error handling), `infrastructure` (mixes Redis, permission bootstrap, app properties), `security` (top-level, but `auth` is a feature). DTO mappers live under `dto/mapper`. Routes are `/role` (singular) vs `/users` (plural). DTO suffix conventions vary (`RegistrationResponseDTO` is unused).

**Prompt:**
```
Propose and apply a consistent package convention (as a refactor-only change, no behavior change):

com.association.assofin
 ├─ shared/            (cross-cutting: error/, config/, security/ (JWT, filters, handlers), persistence/ (AuditableEntity), web/ (PageResponse))
 ├─ auth/              (api/ controllers + DTOs, application/ services, domain/ ports like ActivationTokenStore, infrastructure/ RedisActivationTokenStore)
 ├─ user/              (api/, application/, domain/ entity+repository, mapper/)
 ├─ role/              (same layout)
 └─ permission/        (same layout)

- Rename "handler" → shared/error, move app properties to shared/config, move Redis adapters into the
  feature that owns the port (auth/infrastructure).
- Pluralize REST resources (/roles, /users), keep /auth for actions.
- Delete unused classes (RegistrationResponseDTO, the ldap leftovers).
- Add ArchUnit tests enforcing: controllers → services only; domain doesn't depend on api or
  infrastructure; no cycles between feature packages (slices().matching("..assofin.(*)..").should().beFreeOfCycles()).
Use IDE-safe moves; run the full build and tests after.
```

---

<a id="arc-03"></a>
### ARC-03 🟡 Custom Redis config shadows Boot auto-config

> **🗑️ OBSOLETE** · Redis was removed. **Keep the lesson when it returns.**

**Correction:** when [AUTH-01](#auth-01) brings Redis back, do **not** restore `RedisConfig` or the custom `RedisProperties`. Use `spring-boot-starter-data-redis` auto-configuration and `StringRedisTemplate`.


> 🗑️ **Obsolete after [Phase 1](#phase-1), step [1.4](#phase-1-4).** Redis is removed.
**Where:** `infrastructure/redis/RedisConfig.java`, `RedisProperties.java` (a record bound to `spring.data.redis`, which has the same simple name as Boot's own `RedisProperties`).
**Problem:** The manual `LettuceConnectionFactory` ignores `timeout`, `username`, SSL, pool and sentinel/cluster settings that are configured in YAML. The `username: default` and `client-type` lines are dead config. Name clashes are confusing.

**Prompt:**
```
Remove infrastructure/redis/RedisConfig.java and the custom RedisProperties record. Rely on Spring
Boot's Redis auto-configuration (spring.data.redis.* incl. host, port, username, password, timeout,
ssl.enabled, lettuce.pool.*). Use the auto-configured StringRedisTemplate in RedisActivationTokenStore.
Verify with a Testcontainers Redis test that timeout and password settings are honored.
```

---

<a id="arc-04"></a>
### ARC-04 🟡 `User` entity design

> **✅ DONE** (2026-12-15) · `bed3daf`. Full build: 161 tests pass, then the formatting check. Details in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. Normalize the email in one place, unique | ✅ `User.normalizeEmail` (trim + lower-case). The `User` constructor stores it normalized; login, the duplicate check, the profile lookup and `BootstrapAdminProperties` normalize before looking up. `email` is `NOT NULL` with the named constraint `uk_users_email`. No `lower(email)` index: the stored value is always lower-case, so a plain unique constraint is enough (PER-01 can add `CHECK (email = lower(email))`) |
> | 2. Remove `username`, `domainName`, `birthDate`, LDAP leftovers | ✅ Removed from the entity, the builder and the callers. No `displayName` (nothing would use it, feature freeze). No ADR: there's no LDAP plan to record, and the commented LDAP code was already deleted in [HYG-01](#hyg-01) |
> | 3. Password policy, no `@Size` on login | ✅ `@ValidPassword`: at least 12 characters, at most 72 bytes in UTF-8. Used for new users (was min 8) and the bootstrap admin (was max 128). Login checks only `@NotBlank`; an overlong password there is a plain 401. No strength check (zxcvbn/Passay): a new dependency and a policy decision for later |
> | 4. `DelegatingPasswordEncoder` | ✅ New hashes are `{bcrypt}$2…`; hashes without a prefix still match as BCrypt |
> | 5. No `@NotNull` next to `@NotEmpty`/`@NotBlank` | ✅ Both request DTOs use `@NotBlank` only |
>
> The **Correction** below (two policies, `@Size` on login) is resolved by step 3. ⚠️ Existing dev databases must be recreated (`docker compose down -v`).

**Correction:** `AuthenticationRequestDTO` still has `@Size(min = 8)` on the login password (step 3), which reveals the policy and can reject old passwords. `CreateUserRequestDTO` uses min 8 while the bootstrap admin uses min 12. Choose one policy, see [step 1.6](#phase-1-6). **Update:** one policy since ARC-04 (`bed3daf`, `@ValidPassword`), kept by step 1.6 (`a98f89e`).

**Where:** `user/entity/User.java`.
**Problem:** `getUsername()` returns the email, while a separate `username` field holds `"first last"`, which isn't unique and isn't used for login. `domainName`, `birthDate` and the LDAP comments are unused. `findByUsernameIgnoreCase` is unused. Email isn't normalized (case and whitespace), so `John@x.com` and `john@x.com` can both register. There's no length limit on password (BCrypt truncates at 72 bytes).

**Prompt:**
```
Clean up the User aggregate:
1. Email is the login identifier: normalize it (trim + lower-case) in one place (a value object Email
   or a @PrePersist/@PreUpdate hook plus normalization before lookup), with a unique index on
   lower(email).
2. Rename/clarify fields: displayName (optional) instead of "username"; remove domainName, birthDate
   and LDAP leftovers unless a concrete feature needs them (document the LDAP plan in an ADR instead
   of commented code).
3. Password policy: @Size(min=12, max=72) (or check UTF-8 byte length ≤ 72), optionally a
   strength check (zxcvbn / Passay). Don't validate @Size on the LOGIN DTO, only @NotBlank.
4. Use DelegatingPasswordEncoder (PasswordEncoderFactories.createDelegatingPasswordEncoder()) so the
   hashing algorithm can evolve (e.g. to Argon2) without breaking existing hashes.
5. Remove @NotNull where @NotEmpty/@NotBlank already implies it (DTOs).
```

---

<a id="cfg-01"></a>
### CFG-01 🟠 Profile configurations drift

> **✅ DONE** · Commit `104930f`, implemented with the corrected prompt in "Decision" below (the simple approach). `spring.profiles.active: ${SPRING_PROFILES_ACTIVE}` has no fallback. `application.yml` holds every shared setting and the production cookie (`__Host-access_token`, `secure: true`). The dev and prod files hold only real differences. `JwtProperties` and `CorsProperties` are validated records, and the CORS `maxAge` is applied. The README has the workflow, profiles, troubleshooting and the production variable table. 94 tests, including `ProductionProfileStartupTest` and two new contract tests. **Left on purpose:** `ddl-auto` and `show-sql` in prod go to [PER-01](#per-01), the context-path trailing slash and `MAIL_FROM` to [CFG-04](#cfg-04), JWT key strength to [SEC-09](#sec-09).

**Correction: missing from this issue.** `application.yml:8` has `${SPRING_PROFILES_ACTIVE:dev}`. If production starts without that variable, it silently runs as **dev**, so `Secure` is off and, after [SEC-05](#sec-05), the API docs are on. Add this step to the prompt:
```
8. Remove the ":dev" fallback (spring.profiles.active: ${SPRING_PROFILES_ACTIVE}) so a missing
   variable stops the application at startup. Local runs get it from the .env handling in CFG-02.
```
**Also:** remove the Redis names from step 1 until Redis returns. Step 2's `cookie secure=false` is already done (`3417d4b`). In `application-prod.yml`, `ddl-auto: update` and `show-sql: true` are handled by [PER-01](#per-01).

**Correction to the correction above:** "Local runs get it from the `.env` handling" is only true through **IntelliJ**. Spring can't read the profile from `.env` itself, because the dev profile is what reads `.env`. So the profile must already be set as a real environment variable:

| How you start it | Where `SPRING_PROFILES_ACTIVE` comes from |
|---|---|
| IntelliJ, with the repository `.env` as the run configuration's env file | `.env` (IntelliJ passes every line as an environment variable) |
| Terminal | `SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run` |
| Tests and CI (`./mvnw verify`) | `@ActiveProfiles("test")`, so CI needs no variable. **Checked:** without `:dev` and with the variable unset, all 90 tests pass |
| Production | The deployment platform |

**Decision (2026-11-07): keep it simple.** A first implementation added a custom startup profile check (`EnvironmentPostProcessor`, `FailureAnalyzer`, `spring.factories`), a dev profile in the Maven plugin, and "secure by default" cookie settings. It worked, but it was more machinery than the risk needs, so it was dropped. That work is kept in `git stash` ("CFG-01 work (reverted on request)") and is reused below.

What we accept with this simpler approach:
- A missing profile stops startup with Spring's own, less readable message (`Profile '${SPRING_PROFILES_ACTIVE}' must contain a letter…`). It is loud and immediate, and the README explains it.
- A misspelled profile (`production`) is not rejected, so the deployment configuration must be right. The README table is the reference.

**Added (2026-11-07): the production cookie lives in `application.yml`.** Tested: an **empty** `SPRING_PROFILES_ACTIVE=` does not stop startup like a missing one does. Spring silently runs with no profile, exactly like a misspelled one. To make every such case safe, `application.yml` holds the production cookie, `name: __Host-access_token` and `secure: true`, written out explicitly rather than left to the Java default. `application-dev.yml` overrides both (`access_token`, `secure: false`) for local HTTP, and `application-prod.yml` has no cookie settings. If the dev override is forgotten, `AuthCookieProperties` stops startup (`__Host-` requires `secure=true`). **Condition:** every server other than a developer machine uses HTTPS. A remote server on plain HTTP must run the `dev` profile instead.

✏️ **Corrected prompt (replaces the original prompt below):**
```
Restructure the Spring configuration, keeping it simple:
1. application.yml holds every shared setting, one environment variable each. Keep the names
   Docker Compose already uses, so .env never holds the same value twice:
   POSTGRES_HOST, POSTGRES_PORT (default 5432), POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD,
   MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD,
   MAIL_SMTP_AUTH and MAIL_SMTP_STARTTLS (both default true; only .env turns them off for MailDev),
   JWT_SECRET_KEY, JWT_EXPIRATION (a Duration such as 24h), CORS_ALLOWED_ORIGINS.
   No Redis names until Redis returns (AUTH-01). MAIL_FROM and FRONTEND_BASE_URL belong to CFG-04.
2. spring.profiles.active: ${SPRING_PROFILES_ACTIVE}, with no fallback.
3. application-dev.yml keeps only what differs locally: the .env import, SQL logging, cookie
   name access_token with secure=false, API docs on. application.yml holds the production cookie
   (name __Host-access_token, secure: true). application-prod.yml: correct header, the hard-coded
   postgres-db host removed, API docs off. Leave ddl-auto and show-sql to PER-01.
4. JwtProperties and CorsProperties become @Validated records: required secret, positive Duration
   lifetime, required exact CORS origins without wildcards, a toString that hides the secret.
   Actually apply the configured CORS maxAge (SecurityConfig never called setMaxAge).
5. Update .env.example (JWT_EXPIRATION, CORS_ALLOWED_ORIGINS, unused keys removed) and the root
   README (how to run, profiles, production variable table).
6. Tests: a contract test that no configuration file gives SPRING_PROFILES_ACTIVE a fallback, and
   ProductionProfileStartupTest, which starts the prod profile with exactly the README variables.
Out of scope: a custom profile check, a default profile in the Maven plugin, JWT key strength (SEC-09).
After merging, every developer renames JWT_EXPIRATION_MS to JWT_EXPIRATION=24h and adds
CORS_ALLOWED_ORIGINS=http://localhost:4200 in their own .env.
```

**Where:** `application-dev.yml`, `application-prod.yml`, `application.yml`.
**Problem:**
- The prod file's header says "DEVELOPMENT".
- Prod datasource host is hard-coded `postgres-db`, which matches no compose service (it's `postgres`).
- Dev hard-codes port `5432`, ignoring `POSTGRES_PORT`.
- Env names differ per profile (`MAIL_HOST`/`MAIL_PORT` vs `MAIL_PROVIDER`/`SMTP_PORT`, `REDIS_TIMEOUT_MS` vs `REDIS_TIMEOUT`).
- SMTP `auth: true` and `starttls: true` are forced in dev although MailDev needs neither (`MAIL_SMTP_AUTH`/`MAIL_SMTP_STARTTLS` exist but are unused).
- `REDIS_TIMEOUT_MS=2000` is bound to a Duration, so it parses as 2000 **ms** only by luck of the default unit.
- Shared settings are duplicated instead of living in `application.yml`.

**Prompt:**
```
Restructure Spring configuration:
1. application.yml holds ALL shared settings with env placeholders and safe defaults, using one
   consistent env var name per setting:
   DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD, REDIS_HOST, REDIS_PORT, REDIS_PASSWORD,
   REDIS_TIMEOUT (Duration, e.g. 2s), MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD,
   MAIL_SMTP_AUTH, MAIL_SMTP_STARTTLS, MAIL_FROM, JWT_SECRET_KEY, JWT_EXPIRATION (Duration), FRONTEND_BASE_URL.
2. application-dev.yml only overrides dev specifics (show SQL logging, cookie secure=false, api docs
   on, mail auth false). application-prod.yml only overrides prod specifics (no defaults for secrets,
   so startup fails fast if they're missing; cookie secure=true; api docs off).
3. Fix the prod datasource host (use ${DB_HOST}) and correct the file headers.
4. Validate all custom @ConfigurationProperties with @Validated + constraints.
5. Use Duration types for timeouts/expirations (JwtProperties.expiration → Duration).
6. Update .env.example to the new names and remove unused ones.
7. Add a test per profile that the context starts with only the documented env vars set.
```

---

<a id="cfg-02"></a>
### CFG-02 🟠 `.env` handling problems

> **✅ DONE** · Commit `687e7c1`. The dev profile imports the root `.env` (step 1), `.env.example` follows the format rules with a correct header and units (steps 2 and 3), `.gitignore` uses the real paths and ignores `.env.*` at any depth (step 4), and `LocalEnvironmentContractTest` guards the format. **Handed over:** step 5 (secret scanning such as gitleaks) goes to the CI work in [OPS-01](#ops-01). **Note:** this commit also disabled `spring-boot-docker-compose` in dev. That was reverted in `f22721d`, where the dependency was removed instead, see [CFG-03](#cfg-03).

**Correction:** the comment `15 minutes = 86400000 ms` is still there. `REDIS_CONTAINER_NAME` is gone from `.env.example`.

**Where:** root `.env.example`, `.gitignore`.
**Problem:**
- Spring Boot doesn't read `.env`. It currently depends on the IDE injecting env vars, which isn't reproducible.
- Inline comments (`SPRING_PROFILES_ACTIVE=dev #changed…`, `POSTGRES_PASSWORD=change_me #forget…`) and spaces (`REDIS_CONTAINER_NAME = redis.assofin`) get parsed into values by many loaders.
- The comment "15 minutes = 86400000 ms" is wrong (that's 24 h).
- The header says the root `.env` must never contain app secrets, yet it holds the JWT secret.
- `.gitignore` lists `backend/.env` and `frontend/.env`, but the folders are `assofin/` and `assofin-frontend/` (still covered by the bare `.env` pattern, but misleading). The frontend `.gitignore` doesn't ignore `.env`.

**Prompt:**
```
Make environment configuration reproducible and safe:
1. Load env for local runs explicitly: either `spring.config.import: optional:file:../.env[.properties]`
   in application-dev.yml, or the spring-dotenv library, or a Makefile/`./run-dev.sh` that does
   `set -a; source .env; set +a; ./mvnw spring-boot:run`. Document it in the README.
2. Rewrite .env.example: one KEY=value per line, no inline comments, no spaces around "=", comments
   on their own lines, correct units (JWT_EXPIRATION=15m), placeholders like
   JWT_SECRET_KEY=<generate with: openssl rand -base64 64>.
3. Split concerns, or fix the header to match reality: infra/compose vars vs application secrets.
4. Fix .gitignore paths (assofin/.env, assofin-frontend/.env), add .env to assofin-frontend/.gitignore,
   keep `!.env.example`.
5. Add a startup check (or Maven enforcer / pre-commit hook such as gitleaks) that prevents committing secrets.
```

---

<a id="cfg-03"></a>
### CFG-03 🟡 Compose duplication and overlap

> **✅ DONE** · Commits `f22721d` (step 4) and `a97068c` (steps 2, 3 and 5). `compose.example.yaml` and Redis are gone, images are pinned, every service has a healthcheck, and ports are bound to `127.0.0.1`. **Handed over:** the backend and frontend services and `depends_on` go to step 1 of [OPS-01](#ops-01), because they need its Dockerfiles. See "Decisions" below.

**Decisions (2026-11-08).** Two choices differ from the prompt below.
- **Debian, not `-alpine`:** `postgres:17.11-trixie` is the build already in use. Alpine has a different C library, which can change text sort order and affect indexes in an existing database.
- **`maildev/maildev:2.2.1`, the version in use:** moving to 3.0.0 is a separate upgrade. The image defines its own healthcheck, so Compose doesn't repeat it.

The commented backend and frontend services were removed, because they pointed to folders that don't exist. The Postgres healthcheck runs over TCP, because during first-start initialization a check over the socket reports ready before the real server is up. `LocalEnvironmentContractTest` fails if Compose and the tests use different Postgres images, or if a port loses `127.0.0.1`.

**Correction:** step 1's deletion is done. Still open: `maildev/maildev` has no tag, ports aren't bound to `127.0.0.1`, commented services point to `./backend` and `./frontend`, and the `spring-boot-docker-compose` decision. Redis returns with [AUTH-01](#auth-01).

**Decision (2026-11-07): `spring-boot-docker-compose` is removed** (step 4, first option dropped). The containers are started explicitly from a terminal with `docker compose up -d`, and the backend runs from IntelliJ. Reasons: one source of truth for the connection (the `POSTGRES_*` variables), containers that keep running across backend restarts, the same behavior in IntelliJ, a terminal and CI, and no conflict with the next step, where Compose builds and runs the backend itself. Tests are unaffected: they use Testcontainers.

**Where:** `compose.yaml`, `compose.example.yaml`, `pom.xml` (`spring-boot-docker-compose`).
**Problem:** `compose.yaml` has no secrets (it's all `${VAR}`), so the "example" copy isn't needed, and it has already drifted (Redis without ports or healthcheck, maildev commented out, frontend port 4200 vs 80). `spring-boot-docker-compose` auto-starts `compose.yaml` and creates connection details that override the manual YAML, so two sources of truth. `maildev/maildev` has no version tag. Commented-out backend/frontend services reference non-existent `./backend`, `./frontend`.

**Prompt:**
```
Consolidate Docker Compose:
1. Delete compose.example.yaml; keep a single compose.yaml for infra (postgres, redis, maildev) and a
   compose.prod.yaml (or profiles: ["app"]) that adds backend + frontend services built from
   ./assofin and ./assofin-frontend Dockerfiles (see OPS-01).
2. Pin image versions (postgres:17.x-alpine, redis:8.x-alpine, maildev/maildev:2.x).
3. Add healthchecks to all services and depends_on: condition: service_healthy for the backend.
4. Decide on spring-boot-docker-compose: either use it (then remove manual datasource/redis URLs from
   application-dev.yml and set spring.docker.compose.file=../compose.yaml) or remove the dependency.
   Document the choice.
5. Bind dev ports to 127.0.0.1 only.
```

---

<a id="cfg-04"></a>
### CFG-04 🟡 Hard-coded values from another project and placeholders

> **✅ DONE** · Commit `10a38c5`. Sender from the validated `MAIL_FROM` (`MailProperties`), context path `/api/v1` without the trailing slash, and no `Authorization` header allowed or exposed by CORS. Already done earlier: "Avalon Odyssey" with registration ([Phase 1](#phase-1)) and the CORS placeholder in [CFG-01](#cfg-01). **Handed over:** subjects, `application.name`, email copy, plain-text part and `FRONTEND_BASE_URL` go to [BUG-06](#bug-06). See "State and decisions" below.

**Correction:** still open: `MailService.FROM`, the CORS placeholder domain, and the `/api/v1/` trailing slash. `exposed-headers: Authorization` is stale because the app uses cookies; replace it with `X-Request-Id` in [LOG-01](#log-01). **Update:** done, see the sticker above (`10a38c5`); `X-Request-Id` exposed by LOG-01 (`1687c1b`) and allowed as a request header by LOG-01 front end (`5d44610`).

> **Out of date (2026-12-13):** the correction above was written before `10a38c5`. All three items it lists are fixed, and `exposed-headers: Authorization` is gone. Re-checked against the code at `e36c0a2`: no `avaodessey`, "Avalon Odyssey", `your-production-domain` or `/api/v1/` outside the `.md` files. **CFG-04 is closed.** Its mail leftovers stay in [BUG-06](#bug-06), whose step 6 already covers the missing `confirm-email` template. The dead activation-mail code (`TODO` and commented `activationCode` in `MailService`, `activate_account.html`) is cleaned up by [HYG-01](#hyg-01).

**State and decisions (2026-11-08).** Checked against the code at `9207672`. Key fact: **nothing calls `MailService` any more**, because registration was removed, so the activation email, its template and `EmailTemplateName` are unused today.

| Item | State |
|---|---|
| "Avalon Odyssey" subject in `AuthenticationService` | ✅ Already done: removed with registration ([Phase 1](#phase-1)) |
| CORS placeholder domain `https://your-production-domain.com` (step 2) | ✅ Already done in [CFG-01](#cfg-01) (`104930f`): origins come only from `CORS_ALLOWED_ORIGINS`, required, no wildcards |
| Hard-coded sender `contacts@avaodessey.com` (part of step 1) | Implemented: validated `MailProperties` (`application.mail.from`, env `MAIL_FROM`, required, `@Email`), used by `MailService`. A foreign domain must never be the sender: receiving servers reject it (SPF, DKIM) or it looks like phishing |
| Context path `/api/v1/` (step 3) | Implemented: `/api/v1`. Spring Boot already dropped the slash at runtime (log: `context path '/api/v1'`), so URLs don't change. **Decision:** the version stays in the context path while there is one API version. Moving it to the controllers (`/api` + `/v1/...`, or Spring Framework 7 API versioning) keeps every URL unchanged, so it is done when a second version is needed |
| `exposed-headers: Authorization` | Implemented: removed from both CORS defaults (allowed and exposed). The JWT travels only in the HttpOnly cookie; nothing reads an `Authorization` header. Exposed headers are empty until [LOG-01](#log-01) adds `X-Request-Id` |
| Rest of step 1: `application.name`, subjects as properties, `appName` in the template | ⏸️ Moved to [BUG-06](#bug-06): no email is sent, and the next one (invitation, password reset) needs its own template and subject |
| Step 4: email wording ("activation code" while it sends a link), plain-text part, multipart mode | ⏸️ Moved to [BUG-06](#bug-06), same reason. Escaping is already safe: Thymeleaf's `th:text` escapes HTML |
| `FRONTEND_BASE_URL` (links in emails) | ⏸️ Moved to [BUG-06](#bug-06): an unused required variable would be configuration debt |

Tests: `MailPropertiesTest` (missing or malformed sender stops startup), `MailServiceTest` (every email uses the configured sender), `CorsPolicyTest` (a preflight for `Content-Type` is allowed, one for `Authorization` is refused, no headers are exposed), `ProductionProfileStartupTest` with `MAIL_FROM`.

**Where:** `MailService.java:26` (`contacts@avaodessey.com`), `AuthenticationService.java:86` ("Avalon Odyssey account activation"), `application.yml` CORS `https://your-production-domain.com`, `server.servlet.context-path: /api/v1/` (trailing slash), the email template text "use the following activation code" while it sends a link.

**Prompt:**
```
Remove project-specific and placeholder values:
1. Introduce application.name / application.mail.from / application.mail.subjects.* properties and use
   them in MailService/AuthenticationService and in the Thymeleaf template (th:text="${appName}").
2. CORS allowed-origins must come from env (CORS_ALLOWED_ORIGINS, comma-separated); no placeholder
   domain in the repo; prod has no default.
3. Change context-path to "/api" and version via @RequestMapping("/v1/...") on controllers, or keep
   "/api/v1" without the trailing slash. Make the frontend ApiService match (see FE-06).
4. Fix the activation email copy (it sends a link, not a code), add a plain-text alternative part,
   escape user-controlled values (firstname) and use MULTIPART_MODE_MIXED_RELATED only if inline images exist.
```

---

<a id="cfg-05"></a>
### CFG-05 🟡 `pom.xml` issues

> **✅ DONE** · Commit `60afa07`. WebFlux springdoc starter removed (step 1), `jjwt-api` with runtime `jjwt-impl`/`jjwt-jackson` (step 2), real name and description, empty metadata removed (step 3), Maven Enforcer, JaCoCo report, CycloneDX SBOM and Spotless added (step 4). Also: Spring Boot 4.1.2 and documented security overrides for Jackson, Logback and json-smart. **Handed over:** the JaCoCo minimum threshold goes to [TST-01](#tst-01), binding Spotless to the build goes to [HYG-01](#hyg-01), and ArchUnit comes with [ARC-02](#arc-02). Testcontainers for PostgreSQL was already in place; Redis waits for [AUTH-01](#auth-01).

**Where:** `assofin/pom.xml`.
**Problem:** Both `springdoc-openapi-starter-webmvc-ui` **and** `-webflux-ui`, which pulls WebFlux into a servlet app (classpath conflicts, bigger image). The `jjwt` aggregate artifact is used instead of `jjwt-api` + runtime `jjwt-impl`/`jjwt-jackson`. There are empty `<name/>`, `<licenses>`, `<developers>`, `<scm>` placeholders, and no quality or security plugins.

**Prompt:**
```
Clean up assofin/pom.xml:
1. Remove springdoc-openapi-starter-webflux-ui. Keep only the webmvc-ui starter, with its version in a
   <properties> entry.
2. Replace io.jsonwebtoken:jjwt with jjwt-api (compile) + jjwt-impl and jjwt-jackson (runtime), version
   via property.
3. Fill or delete the empty metadata elements.
4. Add build quality gates: spotless-maven-plugin (palantir/google-java-format), maven-enforcer-plugin
   (Java 21, dependency convergence, ban duplicate classes), jacoco with a minimum coverage rule,
   OWASP dependency-check or the CycloneDX SBOM plugin, and optionally error-prone / SpotBugs.
5. Add test deps: testcontainers (postgresql, redis), archunit-junit5, spring-boot-testcontainers.
6. Run ./mvnw verify and make sure it passes.
```

---

<a id="ops-01"></a>
### OPS-01 🟠 No delivery or operations foundation

> **✅ DONE** · Back end (2026-12-26) · Step 5 in `89b6016`; steps 1, 2, 4, 6 and 7 in `fb3174a` (11 files, +412). Step 3 was [LOG-01](#log-01). Full build: **382 tests** pass (376 before + 6), then Checkstyle and formatting. Explained in `realized tasks explanation.md`. **Left for later:** the front-end image (stage B7), front-end CI ([OPS-02](#ops-02)), publishing and deploying ([OPS-03](#ops-03), [OPS-04](#ops-04)). **Update (2026-12-27):** the front-end image is done (`fd0681c`, 13 files, +282 / −20, stage B7, see the row and paragraphs below); front-end CI was [OPS-02](#ops-02) (`943be88`). Publishing and deploying stay with OPS-03 and OPS-04.
>
> | Prompt step | Result |
> |---|---|
> | 1. Back-end Dockerfile | ✅ `assofin/Dockerfile`: build stage `eclipse-temurin:21-jdk-alpine` with the Maven wrapper (not a Maven image: same Maven as everyone; dependency cache mount; tests skipped, CI runs them), runtime `eclipse-temurin:21-jre-alpine`; both **pinned by digest** (Java 21.0.13.1+2), as in CI. Spring Boot layers (`jarmode=tools extract --layers --launcher`), uid/gid 10001, `HEALTHCHECK` on readiness (port from `MANAGEMENT_PORT`), exec-form `ENTRYPOINT` (Java gets SIGTERM), `MaxRAMPercentage=75`, `ExitOnOutOfMemoryError`. No configuration or profile baked in. `.dockerignore` keeps `target/`, IDE files and `.env` out. CI job "Build the Docker image" (after the build job, not published) also fails if the image would run as root. Front-end image: stage B7 (done, next row) |
> | 1. Front-end Dockerfile (2026-12-27) | ✅ `fd0681c`, `assofin-frontend/Dockerfile`: build stage `node:22.22.3-alpine` (the `.nvmrc` version), runtime `nginxinc/nginx-unprivileged:1.30.6-alpine` (stable), both **pinned by digest**; uid 101, port 8080, 62 MB. `NG_APP_*` are build arguments (written into the JavaScript); `.dockerignore` keeps `.env`, `node_modules` and build output out; Docker's `SecretsUsedInArgOrEnv` check skipped with its reason (the PrimeNG key is public). **nginx** (`nginx/default.conf.template`): `/api/` to `API_UPSTREAM`, read at start (`nginx/05-check-api-upstream.sh` refuses it missing or with a path); SPA fallback, a missing hashed file is a 404; hashed `js`/`css` cached a year (`immutable`), everything else `no-cache`; gzip; `/healthz` for the `HEALTHCHECK`, independent of the back end. **Headers** (`nginx/security-headers.conf`, included per location): CSP with `script-src 'self'` and `style-src 'self' 'unsafe-inline'` (Angular and PrimeNG insert `<style>`), `nosniff`, `X-Frame-Options: DENY` + `frame-ancestors 'none'`, `Referrer-Policy: same-origin`, Permissions-Policy, COOP; **no HSTS**, left to the HTTPS proxy. Critical-CSS inlining turned off in `angular.json` (its inline script would be blocked): the build has no inline script or style. Prompt's `nginx:alpine` replaced by the unprivileged variant (non-root without changing ports) |
> | 2. Actuator | ✅ `spring-boot-starter-actuator` + `micrometer-registry-prometheus`, on **port 8081 only** (`MANAGEMENT_PORT`). Exposed: `health` (liveness, readiness), `info` (build via `build-info`, java), `metrics`, `prometheus`. **Readiness = `readinessState` + `db`**: Redis and mail appear in `/actuator/health` but don't take the instance out of service (logins work without Redis, AUTH-01). Components shown, details only in `dev`. **Found by the test:** the API's deny-by-default chain also covers the management port (every probe got 401). Added `managementSecurityFilterChain` (`@Order(1)`, `EndpointRequest`): the four endpoints open, any other Actuator endpoint denied even if exposed later; an unexposed one gets the API chain's 401 |
> | 4. Shutdown and pool | ✅ `server.shutdown: graceful` (Boot's default, pinned), `spring.lifecycle.timeout-per-shutdown-phase: 20s`. Hikari: `maximum-pool-size: ${DB_POOL_SIZE:10}`, `connection-timeout: 5000` (a plain number of milliseconds: `5s` failed at startup) |
> | 6. README | ✅ New sections: Architecture (diagram, sign-in, authorization, errors, layout), Deploy the back end (build, run, ports, probes table, stopping with `docker stop -t 30`, pool vs `max_connections`), Add a feature (seven steps, `role/` as the model). `MANAGEMENT_PORT` and `DB_POOL_SIZE` in the variables table; the image job in the CI table |
> | 7. OpenAPI | ✅ `OpenApiDocumentation`: title, version from the build, `apiKey` security scheme `in: cookie` under the active profile's cookie name (`AuthCookieProperties`), applied to the whole document; `PublicEndpoints` marked with an empty requirement |
>
> **Verified:** `ActuatorTest` (5, real server on random ports: probes without a login, the API port has no Actuator, unexposed endpoints reveal nothing, and with no SMTP server in tests, health 503 while readiness stays 200). `ApiDocsExposedTest` (+1). **Smoke test of the real image** under `prod` with throwaway Postgres and Redis on a private network (all removed afterwards): container `healthy`, readiness 200, health 503 (mail host unreachable, by design), Actuator on the API port 401, login 200, process uid 10001, JSON logs, `docker stop` → "Graceful shutdown complete" in 1 s (exit code 143 = normal SIGTERM). The CI file parsed (jobs `build`, `dependency-scan`, `docker-image`, `secret-scan`).
>
> **Front end verified (2026-12-27):** the container refuses to start without `API_UPSTREAM` or with a path; runs as `nginx` (uid 101); headers on the app's files; hashed files cached and gzipped, the rest revalidated; deep link → `index.html`, missing hashed file → 404, `/api` with the back end down → 502; `healthy` after the start period. **The six e2e tests pass against the image** in front of a real back end (throwaway containers, all stopped). A new fixture (`e2e/fixtures.ts`) fails any test whose page reports a CSP violation or an uncaught error. **Mutations:** styles without `'unsafe-inline'` → 6 fail with the CSP message; `$host` instead of `$http_host` → the 4 sign-in tests fail. CI: the e2e job ("Docker image and end-to-end tests") builds the image, fails if it runs as root (checked on a root and a non-root image), starts it, and runs Playwright against it (`E2E_BASE_URL`; `npm start` only without it). Its first GitHub run (`fd0681c`) was not checked here: `gh` was logged out.
>
> **Found by the e2e tests:** every sign-in through nginx got 403. `proxy_set_header Host $host` drops the port, so the back end compared `Origin: http://localhost:18090` with `localhost` and refused every POST as cross-origin. Fixed with `$http_host` (and `X-Forwarded-Host`), and `X-Forwarded-Proto` passes an outer HTTPS proxy's scheme on (a `map`). Behind HTTPS the back end needs `SERVER_FORWARD_HEADERS_STRATEGY=native` too, as SEC-06 already documented; both READMEs say so (new "Deploy the front end" and "Docker image" sections).
>
> **Also fixed:** `correlation-interceptor.spec.ts` (LOG-01) failed once in a full run: its retry waited for the real 150 ms refresh delay and `vi.waitFor` gave up after 1 s on a busy machine. The spec sets `SESSION_REFRESH_SETTLE_MS` to 0; three full runs then passed (209 tests).
>

**Correction:** step 2: remove `redis` from health until Redis returns. Step 3 is owned by [LOG-01](#log-01). Do step 5 (CI) **early**, not late: a CI build would have caught [FE-09](#fe-09) the day it happened.

**State of step 5 (2026-11-08).**

| Part of step 5 | State |
|---|---|
| Back end: `mvn verify` with Testcontainers | Implemented: `.github/workflows/backend-ci.yml`, job "Build and test" |
| Dependency scanning | Implemented for the back end: OSV-Scanner on the SBOM, exceptions in `assofin/osv-scanner.toml` with a reason and an expiry date, and `.github/dependabot.yml`. **Dependabot only starts once the file reaches `main`** ([step 1.7](#phase-1-7)) |
| gitleaks | Implemented: whole history, `.gitleaks.toml` allows only the test-only JWT key, by exact value. Handed over from [CFG-02](#cfg-02). 79 commits scanned, no real secret found |
| Front end: `npm ci`, lint, test, build | Moved to [OPS-02](#ops-02) |
| Docker build | Stays with step 1 here, then [OPS-03](#ops-03) and [OPS-04](#ops-04) publish the images |

Steps 1, 2, 4, 6 and 7 stay open in stage A7. **Update:** all done since: the back end in stage A7 (2026-12-26), the front-end image in stage B7 (2026-12-27, `fd0681c`). Delivery to a server is not part of this issue: see [OPS-03](#ops-03) and [OPS-04](#ops-04).

> ℹ️ Item 3 (logging and correlation id) is covered in detail by [LOG-01](#log-01). Do it there, not here.
**Problem:** No Dockerfiles, no CI, no Actuator (health/readiness/metrics), no structured logging or correlation id, no root README explaining setup, no OpenAPI metadata (title, security scheme for the cookie), no graceful shutdown settings.

**Prompt:**
```
Add the operational baseline expected from an enterprise boilerplate:
1. Backend Dockerfile (multi-stage: maven:3-eclipse-temurin-21 build → eclipse-temurin:21-jre-alpine
   runtime, non-root user, layered jar, HEALTHCHECK on /actuator/health/readiness). Frontend Dockerfile
   (node build → nginx:alpine serving dist with SPA fallback, security headers, gzip, and /api proxied
   to the backend so the app is same-origin).
2. spring-boot-starter-actuator: expose health (liveness/readiness, db, redis, mail), info, metrics,
   prometheus. Restrict actuator to a management port or to authenticated users in prod.
3. Logging: logback-spring.xml with JSON (logstash-logback-encoder or Boot 3.4+ structured logging)
   in prod, human-readable in dev. A servlet filter (or Micrometer Tracing) adds a traceId to MDC and
   to the X-Request-Id response header, and it's included in error bodies (ERR-01).
4. server.shutdown=graceful, sensible Hikari pool and timeouts.
5. GitHub Actions workflow: backend (mvn verify with Testcontainers), frontend (npm ci, lint, test,
   build), docker build, dependency scanning (Dependabot/Renovate config), gitleaks.
6. Root README.md: architecture overview, prerequisites, how to run dev (compose + backend + frontend),
   env var reference, how to add a new domain (permissions, routes), testing, deployment.
7. OpenAPI: an @OpenAPIDefinition with title/version and a cookie-based security scheme.
```

---

<a id="log-01"></a>
### LOG-01 🟠 No logging strategy: backend logging, frontend logging, audit trail and regression guardrails

> **✅ DONE** · Back end (2026-12-26) · `1687c1b` (36 files, +1044 / −37; the two planned commits made as one). Stage A7. Full build: **376 tests** pass (349 before + 27), then Checkstyle and formatting. Explained in `realized tasks explanation.md`. Front end (2026-12-27): `5d44610`, see the second table below. Completes stage B6.
>
> | Prompt step | Result |
> |---|---|
> | 1. Logging API and configuration | ✅ SLF4J via `@Slf4j` (already everywhere). `application.yml`: levels, and `logging.pattern.correlation` puts `[requestId] [user=id]` on every text line. `dev`: the application at DEBUG. `prod`: `logging.structured.format.console: ecs`, SQL logging off. No `logback-spring.xml` needed. `lombok.config` skipped: Lombok's defaults are already `log` and `private static final` |
> | 2. Correlation id | ✅ `shared/logging/RequestCorrelationFilter` (highest precedence, before Spring Security): keeps a valid incoming `X-Request-Id` (`[A-Za-z0-9-]{8,64}`), else a UUID; MDC `requestId`, response header, kept on the error dispatch, cleared in `finally`. The JWT filter adds MDC `userId` (the id, never the email). `X-Request-Id` exposed through CORS. Every error body has `requestId`; the 5xx `errorId` is now the same value (field kept: part of the API, ERR-01) |
> | 3. Sanitization | ✅ `LogSanitizer`: `maskEmail` (`j***@domain.com`, `***` otherwise), `sanitize` (CR/LF removed, CWE-117; 200 characters). `AuthenticationRequestDTO` and `CreateUserRequestDTO` override `toString()` (password hidden, email masked, names left out). `BootstrapAdminProperties`, `AuthenticatedUser`, `JwtProperties` already did |
> | 4. Exception logging | ✅ Already in place since ERR-01 (one ERROR with stack trace at the handler, 4xx at DEBUG without one); the local UUIDs replaced by the request id, the TODO removed. Access denied is now an audit WARN |
> | 5. Audit trail | ✅ `AuditLogger` (logger `AUDIT`, SLF4J 2 key/value pairs) and `AuthenticationAuditListener`. Events: `LOGIN_SUCCESS`, `LOGIN_FAILURE` (reason `BAD_CREDENTIALS`, `LOCKED`, `DISABLED`, `SERVICE_ERROR`...), `AUTH_THROTTLED`, `LOGOUT`, `ACCESS_DENIED`, `REFRESH_TOKEN_REUSE_DETECTED`, `BOOTSTRAP_ADMIN_CREATED`, `USER_CREATED`, `ROLE_CREATED/UPDATED/DELETED`. The SEC-06 blocker is fixed: the `ProviderManager` now has an `AuthenticationEventPublisher` (unknown exceptions give a failure event too). Actor taken from the security context, client address from the request. Inside a transaction, written **after the commit** (a rolled-back change is never reported). `server.forward-headers-strategy` left to the deployment, as decided in SEC-06 (README) |
> | 6. Cleanup | ✅ Nothing left in `src/main` (the LDAP block was already gone). The one print in `src/test` (an AUTH-02 measurement) replaced by its assertions |
> | 7. Guardrails | ✅ `ArchitectureTest`: `NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS` (covers `printStackTrace`), `NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING`, loggers `private static final`. Checkstyle 3.6.0 at `validate`, main and test sources, two `RegexpSingleline` rules (reads comments; no Java parsing, so no Checkstyle-version issue with Java 21 syntax). Proved: a commented-out print fails Checkstyle, a real one fails ArchUnit (then reverted) |
> | 8. Tests | ✅ `LoggingFlowTest` (9), `AuditLoggerTest` (3), `LogSanitizerTest` (12): request id generated, kept, replaced, in the error body, MDC empty afterwards; one ERROR line with its stack trace per 5xx; audit lines for login failure and success, user created, access denied with the member's id, token reuse, rollback; never the password, the full email or the JWT in the output |
>
> **Two bugs found by checking the real JSON (a temporary `prod`-profile test, deleted):**
> 1. **Every audit line written during a request was dropped in production.** The request id was both an MDC entry and an audit field; Spring Boot's JSON writer refuses a name written twice and Logback discarded the line silently. The text-format tests couldn't show it. Fixed (the id comes from the MDC only); `AuditLoggerTest.noFieldRepeatsALoggingContextEntry` guards it.
> 2. **ECS conflict:** `event` is an object in ECS, so a plain-text `event` field would be rejected by an ECS index. The audit fields are now `audit.event`, `audit.outcome`, ...
>
> **Not covered by a test:** the whole suite under the JSON format (a test JVM keeps the logging set up by its first context); checked by the temporary test instead.
>
> **Corrections below are now history:** the review's "Where" facts (no logger, prints in the controller, `infrastructure/` packages) were already outdated; the code lives under `shared/logging`.
>
> **Front end** (2026-12-27) · `5d44610` (32 files, +855 / −52, one small back-end change included). Explained in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 9. ESLint | ✅ Already there since [FE-08](#fe-08) (`ng lint`, `no-console: error`) |
> | 10. LoggerService | ✅ Moved to `core/logging/`, the empty placeholder in `core/services/` deleted. `debug < info < warn < error`, plus `off`. The minimum from `NG_APP_LOG_LEVEL`, checked by `buildAppConfig` like the other variables (empty: `debug` in development, `warn` in a production build). Entry: level, message, context, ISO timestamp, `requestId`, data. `LOG_SINKS` multi token, `ConsoleLogSink` provided by `provideLogging()`; a sink that throws is caught. Specs without sinks log nothing, so test output stays clean. `sanitizeLogData`: keys matching `/password\|token\|secret\|authorization\|cookie/i` replaced by `[removed]` at any depth (not mutated), strings cut at 1,000 characters (stacks 4,000), cycles and depth over 5 stopped, an `Error` keeps name, message and stack, an `HttpErrorResponse` only status and path |
> | 11. Global error handling | ✅ `GlobalErrorHandler` replaces Angular's `ErrorHandler`; `provideBrowserGlobalErrorListeners()` kept, so window errors and unhandled rejections reach it too. `correlationInterceptor`, first in the chain: `X-Request-Id` on API calls only, kept if already set and on the retry after a refresh; `crypto.randomUUID()` with a `getRandomValues` fallback (insecure contexts). The error interceptor logs each failure once, `SKIP_GLOBAL_ERROR` or not: method, path without query, status, code, request id (body, else response header, else the one sent). 5xx and 0 → error, **401 → info** (deviation: every signed-out first visit gets one), other 4xx → warn |
> | 12. Replace console usage | ✅ The calls in `api.service.ts` and `login-page.ts` were already gone (SEC-02, FE-03). `main.ts` keeps its one `console.error`, reason on the disable comment |
> | 13. ESLint guardrail | ✅ Inline disables instead of an override: the whole sink file (with its reason), the one line in `main.ts`, so another `console` in `main.ts` still fails lint (tried) |
> | 14. Tests | ✅ 40 new: levels, entries, sinks, cleaning, the console sink, the error handler (a click handler that throws), request ids, the interceptor through the real HTTP setup, the log lines |
>
> **Found while doing it:** the back end's CORS didn't allow `X-Request-Id` as a request header, so with the API on another origin the browser would have blocked every API call. Added to `CorsProperties`' default allowed headers; `CorsPolicyTest`'s preflight sends it (fails without it, tried).
>
> **Verified:** lint, format check, `check:api`, **197 front-end tests** (157 before), coverage about 96 %, the build; only the sink and `main.ts` use `console`. Back end `clean verify`, **401 tests**. **Mutations,** each reverted: no correlation interceptor → 6 fail; sensitive keys kept → 2; error text and query logged → 2; level ignored → 5; a throwing sink not caught → 1; no error handler installed → 3; `console.log` in a component → lint fails. **Not checked:** in a real browser, the request id reaching the back end's log lines (each side tested on its own).

**Correction:**
- "`GlobalExceptionHandler`... leave no trace at all" is **out of date**: it logs `ERROR` with an `errorId` since `a997a15`. Step 4 becomes smaller: replace the local `errorId` with `MDC.get("requestId")`.
- The `token` cookie is now `access_token`.
- `AuthenticationController:86-87` moved: the LDAP block is now around lines 53-84.
- Step 5 needs `ProviderManager.setAuthenticationEventPublisher(...)`, see [SEC-06](#sec-06). Without it the login events never fire.
- "There is no ... Redis any more" stops being true with [AUTH-01](#auth-01). Add `REFRESH_TOKEN_REUSE_DETECTED` as an audit event.

**Origin:** the remaining scope of [SEC-02](#sec-02). SEC-02 is about *removing* credential prints; LOG-01 is about *replacing* them with a real logging design and making sure they can't come back. It also takes over the logging and correlation-id part of [OPS-01](#ops-01) (item 3).
**Where (current state):**
- Backend: only the three bootstrap initializers use `@Slf4j`. Everything else has no logger.
- `GlobalExceptionHandler`: the `printStackTrace()` calls are gone (SEC-02), but nothing replaced them. Unexpected 500s now **leave no trace at all**, which is worse for operations than before. The `//todo implement logging mechanism needed` comments are still there.
- `AuthenticationController:86-87`: `System.out.println(...getPassword())` still sits inside the commented-out LDAP block. A single uncomment brings the leak back, and neither the compiler nor ArchUnit can see it.
- Java `record` DTOs (`AuthenticationRequestDTO`, `CreateUserRequestDTO`) generate a `toString()` that prints **every** field, password included. One `log.debug("{}", request)` leaks the credential.
- Frontend: `console.error` in `core/services/api.service.ts:59` and `main.ts:6`, `console.log(data.message)` in `login-page.ts:31`. `LoggerService` is an empty class. There is no ESLint at all (see [FE-08](#fe-08)), so `no-console` can't be enforced yet.
- No log format per profile, no correlation id, no audit trail for authentication or administrative actions, no rule that stops `System.out` / `console.log` from coming back.

**Problem:** logging is either missing (no diagnostics for 5xx, no audit trail) or unsafe (raw stdout, browser console, DTOs that print secrets). In an enterprise setting logs are shipped to an aggregator (ELK, Loki, Datadog), kept for months and read by many people, so they have to be **useful, structured, correlated and free of secrets**. Without automated guardrails, the next feature will bring `System.out` back.

**Target design (what "done" looks like):**

| Concern | Backend | Frontend |
|---|---|---|
| API | SLF4J 2 + Logback (Boot default) through Lombok `@Slf4j`. No `System.out`/`err`, no `printStackTrace`, no `java.util.logging`. | A single `LoggerService` with `debug/info/warn/error`. No direct `console.*` outside the console sink. |
| Format | `dev`: human-readable console pattern. `prod`: JSON through Spring Boot native structured logging (`logging.structured.format.console=ecs`), no extra dependency. | `dev`: browser console. `prod`: `debug`/`info` disabled, `warn`/`error` go to pluggable sinks (console by default; a remote sink such as Sentry or a `/client-logs` endpoint can be added later without touching call sites). |
| Correlation | A filter assigns an `X-Request-Id` (it accepts a valid incoming one, otherwise generates a UUID), puts it in MDC as `requestId`, returns it as a response header and includes it in error bodies ([ERR-01](#err-01)). After authentication the MDC also gets `userId` (the id, never the email). The MDC is cleared in `finally`. | An interceptor sends an `X-Request-Id` on every call and logs it with every HTTP error, so a support ticket can be matched to the backend log line. |
| Levels | `ERROR`: unexpected failure, stack trace logged **once**, at the global handler. `WARN`: handled security-relevant events (403, login failure, locked account). `INFO`: lifecycle and business events. `DEBUG`: diagnostics, off in prod. Expected 4xx business exceptions: `DEBUG`/`INFO`, **no** stack trace. Never log-and-rethrow. | `error`: uncaught errors (global `ErrorHandler`) and 5xx/0 HTTP failures. `warn`: handled 4xx. `debug`: dev diagnostics. |
| Secrets | Never log passwords, JWTs, the `token` cookie, `Authorization`/`Cookie` headers, the bootstrap admin password (`ADMIN_PASSWORD`), or request bodies of `/auth/**` and `POST /users`. Sensitive record DTOs override `toString()` to redact secrets. Emails are masked (`j***@domain.com`) through one `LogSanitizer` utility that also strips CR/LF from user-controlled values (log injection, CWE-117). | Never log form values, credentials, auth responses or full `HttpErrorResponse` bodies. Log status, method, URL path (no query string) and `requestId`. |
| Audit | A dedicated `AUDIT` logger (`LoggerFactory.getLogger("AUDIT")`) with SLF4J 2 key/value pairs (`event`, `outcome`, `actorId`, `targetId`, `maskedEmail`, `clientIp`, `requestId`). Login events come from Spring Security `AuthenticationSuccessEvent` / `AbstractAuthenticationFailureEvent` `@EventListener`s, not from code in the controller. | — |
| Guardrails | An ArchUnit test (no standard streams, no `java.util.logging`, no `printStackTrace`) **and** a Checkstyle regex rule that also scans comments, so commented-out prints fail the build too. | ESLint `"no-console": "error"`, turned off only for the console sink file and `main.ts`. |

**Events to audit:**
- `LOGIN_SUCCESS` / `LOGIN_FAILURE` (with the reason category: `BAD_CREDENTIALS`, `LOCKED`, `DISABLED`), `LOGOUT`, `ACCESS_DENIED`.
- Admin-provisioning approach: `BOOTSTRAP_ADMIN_CREATED` (replace the current `Bootstrap admin created: <email>` line with a masked email), `USER_CREATED` (actor id, new user id, role name), and later `USER_UPDATED`, `USER_DELETED`, `ROLE_PERMISSIONS_CHANGED` as those endpoints arrive.


**Prompt:**
```
Context: Spring Boot 4 / Java 21 backend in assofin/ (base package com.association.assofin, Lombok
available), Angular 22 frontend in assofin-frontend/. SEC-02 already removed the credential prints
from AuthenticationController.authenticate, login-form.ts and login-page.ts, and removed
printStackTrace from GlobalExceptionHandler. Now introduce an enterprise-grade logging design and
guardrails. Delete leftovers rather than commenting them out. Do not change business behavior.
Account approach: closed registration. The admin is bootstrapped at startup and accounts are created
through POST /users (Phase 1). There is no self-registration, activation or Redis any more.

BACKEND
1. Logging API and configuration
   - Use SLF4J through Lombok @Slf4j everywhere. Add lombok.config at assofin/ with
     `lombok.log.fieldName = log` and `config.stopBubbling = true`.
   - application.yml: logging.level.root=INFO, logging.level.com.association.assofin=INFO.
     application-dev.yml: com.association.assofin=DEBUG and a readable console pattern that includes
     %X{requestId}. application-prod.yml: logging.structured.format.console=ecs (Spring Boot native
     structured logging; do not add logstash-logback-encoder), and Hibernate SQL / show-sql off.
   - Add a logback-spring.xml only if the yml settings above cannot do the job; say why if you do.

2. Correlation id
   - Create infrastructure/logging/RequestCorrelationFilter (OncePerRequestFilter, ordered before
     the Spring Security filter chain). It reads X-Request-Id; if the value is missing or isn't a
     UUID/[A-Za-z0-9-]{8,64}, it generates a UUID. It puts the value into MDC "requestId", sets the
     X-Request-Id response header, and clears the MDC in finally.
   - After authentication succeeds in the JWT filter, put the user's id (never the email) into MDC
     "userId"; it is cleared in the same finally block.
   - Expose X-Request-Id in the CORS exposedHeaders so the frontend can read it.
   - Add the requestId to every error body produced by GlobalExceptionHandler, so users can quote it.

3. Sanitization (infrastructure/logging/LogSanitizer, final utility class + unit tests)
   - maskEmail("john.doe@domain.com") -> "j***@domain.com"; null/blank/invalid -> "***".
   - sanitize(String) strips \r and \n (log injection, CWE-117) and truncates to 200 chars.
   - Override toString() in every record DTO that carries a secret (AuthenticationRequestDTO, CreateUserRequestDTO, and any later password-change DTO)
     to print "***" instead of the secret. Add a unit test per DTO asserting the raw password never
     appears in toString().

4. Exception logging (GlobalExceptionHandler; add @Slf4j and remove the "todo logging" comments)
   - Exception.class (unexpected): log.error("Unhandled exception [requestId={}]", ..., exp) with
     the stack trace, exactly once. Never log-and-rethrow anywhere else.
   - Business / 4xx exceptions (EntityNotFound, EntityExists, validation, BadCredentials, Locked,
     Disabled): log at DEBUG (INFO for security-relevant ones) with no stack trace. Never log the
     rejected values of validation errors on password fields.
   - AccessDeniedException / the custom AccessDeniedHandler and AuthenticationEntryPoint: WARN
     with method, path, userId (if any). No stack trace.

5. Audit trail (infrastructure/logging/audit)
   - AuditLogger component wrapping LoggerFactory.getLogger("AUDIT"), using the SLF4J 2 fluent API:
     log.atInfo().addKeyValue("event", ...).addKeyValue("outcome", ...)...log("...").
     Fields: event, outcome (SUCCESS/FAILURE), actorId, targetId, maskedEmail, clientIp, requestId,
     reason (failure category only).
   - AuthenticationAuditListener with @EventListener for AuthenticationSuccessEvent and
     AbstractAuthenticationFailureEvent (make sure an AuthenticationEventPublisher bean is
     registered so the events fire). Log LOGIN_SUCCESS (INFO) and LOGIN_FAILURE (WARN) with the
     masked email and the client IP. The failure reason is a category (BAD_CREDENTIALS, LOCKED,
     DISABLED), never the submitted password, and the HTTP response stays generic.
   - Client IP: HttpServletRequest.getRemoteAddr(). Set server.forward-headers-strategy=framework
     (prod) so a trusted proxy's X-Forwarded-For is honored; never parse X-Forwarded-For by hand.
   - Also audit: LOGOUT, ACCESS_DENIED, BOOTSTRAP_ADMIN_CREATED (AdminUserInitializer: replace the
     "Bootstrap admin created: <email>" log with an audit event using the masked email),
     USER_CREATED (UserService.createUser: actorId, new user id, role name; never the request DTO),
     and ROLE create/update/delete in RoleService (actorId, role id, permission names).

6. Cleanup
   - Delete the commented-out LDAP block in AuthenticationController (it still contains
     System.out.println(...getPassword())), and any other commented code containing System.out,
     printStackTrace or credentials.
   - Replace every remaining System.out / System.err / printStackTrace in src/main and src/test
     with the logger (tests may use assertions instead of prints).

7. Guardrails (so this can't regress)
   - Add com.tngtech.archunit:archunit-junit5 (test scope) and an ArchitectureTest with:
       GeneralCodingRules.NO_CLASSES_SHOULD_ACCESS_STANDARD_STREAMS,
       GeneralCodingRules.NO_CLASSES_SHOULD_USE_JAVA_UTIL_LOGGING,
       a custom rule: no classes should call method Throwable.printStackTrace(),
       a custom rule: Logger fields are private static final (what Lombok @Slf4j generates).
   - Add maven-checkstyle-plugin bound to the validate phase (failOnViolation=true,
     includeTestSourceDirectory=true) with config/checkstyle/checkstyle.xml holding ONLY these rules
     for now (no full Google style, to avoid noise):
       RegexpSinglelineJava format "System\.(out|err)\." ignoreComments=false
       RegexpSinglelineJava format "\.printStackTrace\(" ignoreComments=false
     ignoreComments=false is intentional: ArchUnit checks bytecode and can't see commented-out
     prints; Checkstyle can.

8. Backend tests
   - Using @ExtendWith(OutputCaptureExtension.class) + @SpringBootTest (Testcontainers Postgres):
     a failed and a successful POST /auth/login and a POST /users produce LOGIN_FAILURE/LOGIN_SUCCESS
     audit lines, and the captured output never contains the submitted password, the JWT value or
     the full email.
   - The response of any request carries X-Request-Id; a valid incoming X-Request-Id is echoed back;
     an error body contains the same requestId.
   - A forced unexpected exception produces exactly one ERROR line with a stack trace.

FRONTEND
9. Tooling prerequisite (part of FE-08): run `ng add angular-eslint`, add "lint": "ng lint" to
   package.json.
10. LoggerService (src/app/core/services/logger.service.ts, providedIn root)
   - Levels debug < info < warn < error. The minimum level comes from the environment
     (NG_APP_LOG_LEVEL via @ngx-env, default "debug" in dev, "warn" in prod) and isDevMode().
   - Output goes through an InjectionToken<LogSink[]> LOG_SINKS (multi). Ship ConsoleLogSink
     (the ONLY file allowed to use console.*). Keep the token so a remote sink (Sentry, or a future
     POST /client-logs endpoint) can be plugged in later; don't build the remote sink now.
   - Every entry has: level, message, context (string), timestamp, requestId (if known), and an
     optional sanitized data object. A sanitize step drops keys matching
     /password|token|secret|authorization|cookie/i, recursively.
11. Global error handling
   - Provide a custom ErrorHandler (GlobalErrorHandler) that logs uncaught errors through
     LoggerService.error. Keep provideBrowserGlobalErrorListeners().
   - Add a correlation interceptor that sets X-Request-Id (crypto.randomUUID()) on every API call.
     The error interceptor / ApiService logs HTTP errors as: method, URL path without query string,
     status, requestId (from the response header, or the one sent). Never the request body.
     5xx/0 -> error, 4xx -> warn.
12. Replace console usage
   - core/services/api.service.ts:59 -> logger.error(...) with the safe fields above.
   - features/auth/pages/login-page/login-page.ts:31 -> remove (use the notification service for
     user-facing messages, not logs).
   - main.ts:6 runs before Angular DI exists: keep console.error there, with an
     `// eslint-disable-next-line no-console -- bootstrap failure, DI not available` comment.
13. ESLint guardrail (eslint.config.js)
   - "no-console": "error" for src/**/*.ts.
   - An override that turns it off only for src/app/core/logging/console-log.sink.ts (or wherever
     ConsoleLogSink lives) and src/main.ts.
14. Frontend tests (Vitest/Karma, whichever the project uses)
   - LoggerService: debug/info are dropped at level "warn"; sensitive keys are removed from data;
     sinks receive the entry.
   - GlobalErrorHandler forwards to LoggerService.error.
   - Correlation interceptor sets X-Request-Id.

VERIFICATION
   - grep -rnE "System\.(out|err)|printStackTrace" assofin/src -> no results (comments included).
   - grep -rnE "console\.(log|debug|info|warn|error)" assofin-frontend/src -> only the console sink
     and main.ts.
   - cd assofin && ./mvnw -q verify passes, including ArchitectureTest and Checkstyle.
     Temporarily adding System.out.println("x") anywhere fails the build (try it, then revert).
   - cd assofin-frontend && npm run lint && npm test && npm run build pass. Temporarily adding
     console.log("x") to a component fails lint (try it, then revert).
   - Run the app with the prod profile: logs are JSON, each line has requestId, a login produces one
     AUDIT line with a masked email, and no password/JWT appears anywhere.
Split into commits: "add backend logging, correlation id and audit trail",
"forbid System.out and printStackTrace with ArchUnit and Checkstyle",
"add frontend LoggerService, global error handler and no-console lint rule".
```

---

<a id="tst-01"></a>
### TST-01 🟠 No real tests

> **✅ DONE** · Back end (2026-12-26) · Commit `cb61425` (3 files, +189 / −2). Full build: **383 tests** pass (382 before + 1), then Checkstyle, the new coverage check and formatting. Explained in `realized tasks explanation.md`. **This completes stage A7 and the back-end plan.** Front end (2026-12-27): `ccbb637`, steps 6 and 7 below. **Left for later:** "an admin creates a user who then signs in", in both journeys, until an endpoint creates users.
>
> | Prompt step | Result |
> |---|---|
> | 1. Testcontainers, mail | ✅ Already in place: `TestcontainersConfiguration` (`@ServiceConnection` PostgreSQL and Redis), GreenMail in `MailServiceTest`. Tests need Docker, not `.env` |
> | 2. Unit tests | ✅ Already in place: `JwtServiceTest`, `RoleTest`, `UserTest`, `UserServiceTest`, the cookie, refresh, throttle, logging and bootstrap tests. `ActivationTokenService` no longer exists |
> | 3. Endpoint and persistence tests | ✅ Already in place, as MockMvc tests on the full context with the real security chain and real PostgreSQL/Redis (status codes and Problem Details bodies), plus `RolePersistenceTest`, `UserPersistenceTest`, `MigrationTest`, `RoleQueryCountTest`. **Kept instead of `@WebMvcTest` slices**, which would replace the security chain with mocks and test less |
> | 4. End-to-end journey | ✅ `journey/UserJourneyTest`: real server on a random port and `java.net.http.HttpClient` with a `CookieManager`, so the cookie jar alone decides what is sent where (MockMvc has no context path and hands cookies back by hand). Anonymous 401 → login (two HttpOnly cookies, no JWT in the body) → refresh cookie sent only to `/api/v1/auth` → profile → create a role and list it → refresh (204, both cookies replaced, the new access works) → logout (both cookies removed, profile 401) → a refresh cookie copied before logout is refused (401). Uses the dev cookie settings: over plain HTTP no client sends `Secure`/`__Host-` cookies. **Mutation check:** refresh cookie path widened to `/` → fails (`expected "/api/v1/auth" but was "/"`). The prompt's `POST /users` step can't exist yet (no such endpoint). **Update (C1, `a98f89e`):** a second journey, the admin creates a member who signs in and is refused administration (403) |
> | 5. ArchUnit, JaCoCo minimum | ✅ ArchUnit already in `ArchitectureTest`. New `jacoco:check` (`coverage-minimum`, phase `verify`): bundle ≥ 90 % lines and ≥ 75 % branches (`jacoco.minimum.lines`/`.branches` in `pom.xml`), below the measured 95.9 % / 80.8 % to leave room for new features. A 99 % minimum fails it (checked) |
> | 6. Front-end specs | ✅ `ccbb637` (18 files, +612 / −59). Most were already written by FE-01 to LOG-01 (197 tests, about 96 %, every area the prompt names). The last five CLI stubs replaced: `LoginForm` (labels and autocomplete, valid input emitted as typed, three invalid cases not emitted and marked touched, no page reload on submit, the eye toggle with its label and `aria-pressed`), `AuthLayout`, `AuthRepository` (URL, method, body and `SKIP_GLOBAL_ERROR` of each call), `NotificationService`, and `App` (focus moves after a navigation, not on the first load). Coverage gate in `angular.json` (`coverageThresholds`): **90 %** statements, functions, lines, **85 %** branches; measured 98.4 / 96.4 / 98.1 / 98.7 %. A 99.5 % line minimum fails the run with a message naming it (checked) |
> | 7. Playwright e2e | ✅ `@playwright/test` 1.66.1, Chromium, `e2e/*.e2e.ts`, `npm run e2e`. Playwright starts `npm start`; the back end runs already, and `global-setup.ts` says what is missing (credentials, or the back end's readiness). Credentials only from `E2E_ADMIN_EMAIL` / `E2E_ADMIN_PASSWORD`. Six tests: a wrong password shows the error and sets no cookie; the admin signs in (shell, title, `HttpOnly` + `SameSite=Strict` cookies unreadable by JavaScript, nothing in storage); a direct link comes back after sign-in; a reload keeps the session, sign-out ends it on the server too; `X-Request-Id` sent and echoed (and the back end's log lines carry it, the browser check LOG-01 had left); Arabic right to left, kept after a reload. **Against the "compose stack":** a new CI job `e2e` starts PostgreSQL and Redis (digests of the compose/Testcontainers tags), builds and starts the back end outside the repository (no `.env`), generates every secret for the run and masks it; run `52046184997`: **6 passed** in 12 s, job under 2 minutes, passwords shown as `***`. One worker, no retries |
>
> **Found by the front-end e2e tests (fixed in `ccbb637`):** the sign-in button could not be clicked in its middle. The eye icon never rendered (`LoginForm` didn't import PrimeNG's `EyeIcon`/`EyeSlashIcon`, and the template had `eye-slash` where PrimeNG's name is `eyeslash`); an empty `<svg>` takes the default 300×150 size, invisible, and covered the button, so a click toggled the password instead of signing in. Icons imported, the user icon that could never show removed (PrimeNG has none), and a unit test checks every icon draws a path (fails without the imports). The empty icons date from the first UI commit; whether they already covered the button before FE-07 made the toggle a real button was not checked.
>
> **Front end verified:** lint (now including `e2e/` and `playwright.config.ts`), format and contract checks, **209 unit tests** with the gate, the build, `npm ci` with npm 10, the OSV scan; e2e locally against throwaway containers and a back end started outside the repository (all stopped, scratch secrets deleted), then on CI. **Mutations:** the login page ignoring `returnUrl` → the direct-link e2e test fails; the icon imports removed → the icon unit test fails.
>
> **Found:** logout answers 200 with an empty body, refresh 204. The test pins today's behaviour; aligning logout on 204 would change the API, so it waits for the front-end auth review in stage B. **Update (2026-12-27):** stage B's auth work is done (FE-01, AUTH-01, FE-04) and logout still answers 200 with an empty body (`void` in `AuthenticationController`). The front end accepts both (`post<void>`), so nothing forces the change. **Decision pending**; if taken, the follow-up prompt:
>
> ```
> Make POST /auth/logout answer 204 No Content, like /auth/refresh. Keep its behaviour: cookies
> cleared first, 503 SESSION_REVOCATION_UNAVAILABLE when the revocation can't be confirmed.
> Update the OpenAPI contract (docs/api/openapi.json, OpenApiContractTest), the controller tests and
> UserJourneyTest, regenerate the front-end types (npm run generate:api), and check the e2e
> sign-out test still passes.
> ```
>
> README: the Tests section describes the test layers, the journey test and the coverage gate.
>

**Correction:** done: `TestcontainersConfiguration`, `GlobalExceptionHandlerTest`, the cookie tests, and the bootstrap tests. `AssofinApplicationTests` no longer needs live infrastructure.

**Remove from the prompt:** `RedisContainer` until Redis returns, `ActivationTokenService`, and "register → read the token from GreenMail → activate". Use bootstrap admin → login → `POST /users` → new user logs in.

**Add:** ArchUnit, the JaCoCo threshold, and all the frontend work. `ng test` should be checked as soon as [FE-09](#fe-09) is fixed.

**Where:** `AssofinApplicationTests` (needs a running Postgres and Redis), Angular `*.spec.ts` (CLI stubs, about 268 lines total, and some likely fail without providers, e.g. `TestBed.configureTestingModule({})` for services that inject `HttpClient`).

**Prompt:**
```
Create a testing foundation for the boilerplate:
Backend:
1. Testcontainers via @ServiceConnection (PostgreSQLContainer, RedisContainer) in a shared
   @TestConfiguration so @SpringBootTest no longer needs local infra. MailHog/GreenMail for mail.
2. Unit tests (JUnit 5 + Mockito + AssertJ): JwtService, ActivationTokenService, Role.replacePermissions,
   RoleService (conflicts, missing permissions), UserService.
3. Slice tests: @WebMvcTest for AuthenticationController, RoleController, UserController with
   spring-security-test (@WithMockUser(authorities = "role:read")), asserting status codes and error
   JSON. @DataJpaTest for repositories/entity graphs.
4. One end-to-end integration test: register → read the token from GreenMail → activate → login
   (cookie) → GET /users/me → logout.
5. ArchUnit rules (see ARC-02) and a JaCoCo threshold (e.g. 70% line coverage on application/domain).
Frontend:
6. Fix the existing specs with the correct providers (provideHttpClient(), provideHttpClientTesting(),
   provideRouter([]), MessageService). Write meaningful tests for AuthService (session caching,
   login refresh, clearSession), authGuard/permissionGuard (redirects), errorInterceptor (per status),
   ApiService (URL building), LoginForm (validation, emits on valid submit).
7. Add Playwright e2e for the login flow against the compose stack.
Make `./mvnw verify` and `npm test -- --watch=false` both pass in CI.
```

---

<a id="hyg-01"></a>
### HYG-01 🔵 Code hygiene

> **✅ DONE** (2026-12-27; partial until then) · **Back end done (2026-12-13).** Commented-out LDAP login (with its password print), old token-in-body login and `GET /users/{id}` deleted; `assert user != null` replaced by an explicit principal check; login returns **200** without the redundant `@ResponseStatus` (tests updated); unused `findByUsernameIgnoreCase` removed; commented-out code in `SecurityConfig` / `SecurityBeansConfig` removed, including `setHideUserNotFoundExceptions(false)` (account enumeration); stale comments fixed; `MailService` tagged `TODO(BUG-06)`. `./mvnw clean verify`: 105 tests pass. **Kept on purpose:** `exceptionDec` (renaming it changes the API, [ERR-01](#err-01)), LDAP fields on `User` ([ARC-04](#arc-04)), `UserService.saveUser` ([step 1.6](#phase-1-6)), `activate_account.html` ([BUG-06](#bug-06): removing it leaves `templates/` empty and Thymeleaf warns at startup). ~~**Still open:** the front-end items (stage B6) and binding Spotless to the build (own commit, it reformats every file).~~
>
> **Spotless done (2026-12-15).** `6d4f8de`: one-time `spotless:apply` (72 Java files, formatting only, 114 tests pass), `spotless:check` bound to the `verify` phase so CI fails on unformatted code, `.gitattributes` (LF everywhere, CRLF only for `*.cmd`/`*.bat`/`*.ps1`, binaries marked; every file was already stored as LF), README section "Code formatting". `b61269c`: `.git-blame-ignore-revs` so blame skips the reformat. Explained in `realized tasks explanation.md`. **Still open:** the front-end items only (stage B6: Prettier with `format` / `format:check` scripts, `.editorconfig`, the `title` signal, unused imports in `auth.service.ts`, `console.*` calls).
>
> **Front end done by later issues (checked against the code and history, 2026-12-27):**
>
> | Front-end item | Done in |
> |---|---|
> | Prettier, `format` / `format:check` | [FE-08](#fe-08) `52c543b`, with a one-time format and the pre-commit hook |
> | `.editorconfig` | Already there since `548f6d3`, the first front-end commit |
> | The `title` signal | Removed in [FE-07](#fe-07) `05ccb50`: page titles come from the routes |
> | Unused imports in `auth.service.ts` | The file was rewritten in [FE-01](#fe-01) `929696b`; ESLint's `no-unused-vars` (FE-08) refuses unused imports, and lint passes |
> | `console.*` calls | [LOG-01](#log-01) front end `5d44610` |

**Correction:** gone: unused `userService` in the controller, `RegistrationResponseDTO`. Still there: the LDAP block, `assert user != null`, `@ResponseStatus` + `ResponseEntity`, login returning 202, `findByUsernameIgnoreCase`, `TempTokenResponse`, the `title` signal. Step 3's "register 202" no longer applies. Changing login to 200 means updating the tests that expect 202.

**Examples:** a large commented-out LDAP login block in `AuthenticationController:73-104` (it contains a nested `/*`, which is fragile); unused `userService` in `AuthenticationController`; `@ResponseStatus(ACCEPTED)` together with `ResponseEntity` (redundant), and login returning **202** instead of 200; `ResponseEntity<?>`; unused imports (`Value`, `HashMap`, `Map`, `UTF_8`, `MULTIPART_MODE_MIXED`, `Page`, `Pageable`, `List`, `Set`, `Role`); unused `RegistrationResponseDTO`, `findByUsernameIgnoreCase`, `invalidateToken`, `TempTokenResponse`, `HttpResourceRequest`, `HttpClient`, `Service` import in `auth.service.ts`, `title` signal in `App`; `assert user != null` (disabled at runtime); typos (`exceptionDec`, "bellow", "environement", "avaodessey"); comments that are out of date (`// might use the cors properties class to refactor…` when it already does; "Endpoint 2/1" ordering); inconsistent formatting (tabs vs spaces, `=userDetailsService`, `RoleResponseDTO  save`).

**Prompt:**
```
Perform a hygiene-only pass across backend and frontend (no behavior change):
1. Delete commented-out code blocks (LDAP login, old token-in-body implementation, commented compose
   services, the commented users route). Capture any still-relevant intent as GitHub issues or ADRs.
2. Remove unused imports, fields, methods, classes and DTOs (list each removal in the PR description).
3. Controllers: return ResponseEntity without redundant @ResponseStatus; login returns 200 OK
   (or 204), register 202, logout 204; replace ResponseEntity<?> with concrete types.
4. Replace `assert` with explicit checks.
5. Fix typos and outdated comments; keep comments explaining "why", not "what".
6. Apply automatic formatting: Spotless (Java) and Prettier (frontend, add "format" and "format:check"
   npm scripts); add .editorconfig at the repo root.
7. Ensure ./mvnw verify, npm run lint and npm test still pass.
```

---

<a id="fe-01"></a>
### FE-01 🔴 Login loop after successful login

> **✅ DONE** (2026-12-27) · Commit `929696b` (12 files, +362 / −183). Explained in `realized tasks explanation.md`. First step of stage B5. ⚠️ `src/testing/auth-fixtures.ts` was left out of that commit while five of its specs import it, so front-end CI fails on `929696b` until a follow-up commit adds it. **Update:** that follow-up is `92e6c17` (same subject, FE-01), which adds the file.
>
> | Prompt step | Result |
> |---|---|
> | 1. `login()` | ✅ `login → switchMap(getSession) → tap(setUser)`: emits the profile only once it is stored, so the guard lets `navigateByUrl('/')` through. Returns `Observable<AuthUserProfileDto>`; the login page's `console.log(data.message)` went with the old response |
> | 2. `checkSession()` | ✅ In-flight request shared (`shareReplay`, reset in `finalize`). Never errors: **401** → `clearSession()`, `null`, remembered; **any other failure** (5xx, network) → `null` but **not** remembered (`isInitialized` stays false), so the next navigation asks again instead of treating an outage as a sign-out (errorInterceptor has shown the toast). The guards' `catchError` removed; `reverseAuthGuard`'s inverted comments rewritten (its `/dashboard` target and missing route stay for [FE-04](#fe-04)) |
> | 3. `logout()` | ✅ `finalize(() => clearSession())`: cleared on success and on failure, the error still reaches the caller. Nothing calls `logout()` yet, so navigation is "a dedicated effect": `MainLayout` goes to `/auth` as soon as `isInitialized && !isAuthenticated`, which also covers a 401 on any call (FE-03 clears the session) |
> | 4. `signup()` | ➖ Obsolete: signup removed |
> | 5. App initializer | ➖ Optional, not done: the guards resolve the session on the first navigation, and the shared request avoids duplicates |
> | 6. Tests | ✅ `sign-in-flow.spec.ts`: the bug through the real router, `authGuard`, `AuthService` and interceptors (anonymous `/` → 401 → `/auth` → login → `/` opens, no extra request). `auth.service.spec.ts` (8): login order, refused login, shared request, 401 remembered, 5xx retried, logout on success and failure. Both guards, `MainLayout` (leaves on session end), login page (profile loaded before navigating). Shared data in `src/testing/auth-fixtures.ts` |
>
> **Verified:** front end lint, format check, `check:api`, **85 tests** (75 before), build. **Mutations,** each reverted: login without loading the profile (the original loop) → 3 tests fail, the flow test among them; every error remembered as signed out → 1; no shared request → 1; logout clearing only on success → 1; `MainLayout` not leaving → 1. Not checked in a browser against the running back end.
>
> **Also:** one `console.*` call left (`main.ts`, B6); front-end README updated.

**Correction:** step 4 no longer applies (signup removed). Also add: `logout()` doesn't clear `isInitialized` or handle failure. Step 2's "map errors to `of(null)`" also lets you delete the `catchError` from `authGuard` and `reverseAuthGuard`.

**Where:** `auth.service.ts:56-90, 98-101`, `auth-guard.ts`, `login-page.ts:51`.
**Problem:** When an unauthenticated user hits `/`, `authGuard` → `checkSession()` → 401 → `clearSession()` sets `isInitialized = true, user = null`. After a successful login, `login()` doesn't refresh state, so `navigateByUrl('/')` → `checkSession()` returns the cached `null` → redirect back to `/auth`. The user can't get in without a full page reload. `logout()` also doesn't navigate or reset in-flight state. `signup()` sets the current user from a response that is empty (202).

**Prompt:**
```
Fix the Angular auth state machine in src/app/core/auth/services/auth.service.ts:
1. login(): after a successful POST /auth/login, call the session endpoint (GET /users/me), set
   currentUser and isInitialized, and only then emit. Use switchMap: login → getSession → tap(set state).
2. checkSession(): cache the in-flight request (shareReplay(1) on a private session$) so parallel
   guards don't fire duplicate calls; map errors to of(null) instead of rethrowing, so guards don't
   need catchError.
3. logout(): call the backend, then clear state in finalize() (even if the call fails) and navigate
   to /auth in the caller or a dedicated effect.
4. signup(): don't set currentUser (the backend returns 202 with no body); return Observable<void>
   and show a "check your email" message.
5. Optionally use provideAppInitializer(() => inject(AuthService).checkSession()) to resolve the
   session once at boot.
6. Unit tests: guard → 401 → login → navigate('/') succeeds; logout clears state even on HTTP error.
```

---

<a id="fe-02"></a>
### FE-02 🟠 TypeScript strictness disabled

> **✅ DONE** (2026-12-26) · Commit `0e3452a` (3 files, +30 / −5). `tsc -p tsconfig.app.json` and `ng build` pass (only the bundle budget warning, 520 kB of 500 kB, as before). Explained in `realized tasks explanation.md`.
>
> | Prompt item | Result |
> |---|---|
> | `strict`, `noUncheckedIndexedAccess` | ✅ Both on; existing flags kept |
> | Aliases | ✅ `@features/*`, `@layouts/*`. `@shared/*` left out: no `shared` folder yet, add it with the folder |
> | `strictTemplates`, `strictInjectionParameters`, `strictInputAccessModifiers`, `strictStandalone` | ✅ The two missing ones (`strictTemplates`, `strictStandalone`) added; the other two were already on |
> | `extendedDiagnostics` as errors | ✅ `"defaultCategory": "error"` |
> | Fix the resulting errors, no `any` | ✅ **No errors resulted**: the code was already strict-clean. The only `any`, `ApiService.formatErrors(error: any)`, is now `unknown` narrowed with `instanceof HttpErrorResponse`, with the same behaviour (body rethrown, else the generic message; the error interceptor passes HTTP errors on intact). No non-null assertions in the app |
> | `ApiError` matching ProblemDetail | ✅ Already `ApiProblem` (ERR-01); added `requestId` (LOG-01, every error body), `errorId` documented as the same value |
>
> **Probes** (deliberate mistakes, each removed afterwards): a possibly-null value used as a string → TS18047; `names[0]` into a `string` → TS2322; `$event.email.length` passed to `onLogin` → TS2559 (`strictTemplates`); `{{ mask }}` without the call → NG8109 and NG8117 as errors. **Specs:** `tsc -p tsconfig.spec.json` shows only the two errors already in the `permission-guard.spec.ts` stub (FE-09, for TST-01 in B7); `api-problem.spec.ts` passes.
>
> **Found, left for later:** `ApiService.apiUrl` strips a trailing slash with `/\/\$/`, which matches a literal `/$`, so `http://host/` gives `http://host//api/v1` (fixed in [FE-06](#fe-06), `7e563b3`). Prettier: `api.service.ts` and line 4 of `api-problem.ts` already failed before; not reformatted.

**Where:** `assofin-frontend/tsconfig.json`.
**Problem:** The Angular CLI default `"strict": true`, `strictTemplates`, `strictStandalone` and similar were removed, and `any` is used (`formatErrors(error: any)`). For a boilerplate this lowers the bar for every derived project.

**Prompt:**
```
Re-enable strict type checking in assofin-frontend/tsconfig.json:
- compilerOptions: "strict": true, "noUncheckedIndexedAccess": true (optional), keep existing flags,
  and add "baseUrl"-free paths (already fine) plus "@features/*", "@layouts/*", "@shared/*" aliases.
- angularCompilerOptions: "strictTemplates": true, "strictInjectionParameters": true,
  "strictInputAccessModifiers": true, "strictStandalone": true, "extendedDiagnostics" with checks set to error.
Fix all resulting compile errors properly (no `any`, no non-null assertions unless justified); type
API errors with an ApiError interface matching the backend ProblemDetail (ERR-01).
```

---

<a id="fe-03"></a>
### FE-03 🟠 Error handling chain is broken

> **✅ DONE** (2026-12-27) · Commit `da60ed9` (15 files, +533 / −169). Explained in `realized tasks explanation.md`. First step of stage B4. The issue text below predates ERR-01, FE-02 and FE-06: the `errorMessage` field and the string passed to `show` were already gone; the status loss, the double toast and the session clear on any 401 were not.
>
> | Prompt step | Result |
> |---|---|
> | 1. Error type | ✅ The existing `ApiProblem` kept instead of a new `ApiError`: it already matches the back end's Problem Details (with `requestId`, not `traceId`). Added: `retryAfterSeconds` (from `Retry-After`), front-end codes `NETWORK_ERROR` (status 0) and `UNKNOWN_ERROR` (a body that isn't Problem Details), `problemFrom()`, `fieldErrors()` (field → first message, object-level rules apart) |
> | 2. One conversion | ✅ `errorInterceptor` rethrows `problemFrom(error)`: callers never see an `HttpErrorResponse`. `ApiService` lost `catchError`/`formatErrors` (and its `console.error`). Non-API requests pass through untouched |
> | 3. Global toasts and `SKIP_GLOBAL_ERROR` | ✅ Toast for 0, 403 (`CSRF_TOKEN_INVALID`: "reload the page"), 408, 429 and 5xx (with `Reference: <requestId>`). **401:** session cleared, "session expired" shown only if someone was signed in (the anonymous `checkSession` 401 stays silent). 400/404/409/422 left to the caller. `SKIP_GLOBAL_ERROR` in its own file `core/errors/skip-global-error.ts` (no import cycle interceptor → AuthService → repository); `AuthRepository.login` sets it |
> | 4. Login page | ✅ Every error, wrong password or server down, shown once in the `aria-live` message; the toast and `NotificationService` removed. **Fixes the double announcement noted in FE-08** |
> | 5. i18n keys | 🟡 Half: every user-facing error text in `core/errors/error-messages.ts`, keyed by `code` (`userMessage()`, `supportReference()`); the API's `title` is never shown. Translation itself is [FE-07](#fe-07) (B6) |
> | 6. Tests | ✅ `error-interceptor.spec.ts` (21): caller's shape, network, unknown body, Retry-After, each toast status, 5xx reference, title never shown, 400/404/409/422 silent, 401 signed-in vs anonymous, `SKIP_GLOBAL_ERROR` on 401 and 5xx, non-API requests. `error-messages.spec.ts`, `problemFrom`/`fieldErrors` in `api-problem.spec.ts`, `login-page.spec.ts` through the real interceptors (skip token sent, inline message, no toast) |
>
> **Also:** `assofin-frontend/README.md` failed `format:check` since SEC-07's table edit (already committed): reformatted, and an "API errors" convention added. Two `console.*` calls remain (`main.ts`, `login-page.ts`) for B6.
>
> **Verified:** front end lint, format check, **71 tests** (40 before), build (bundle 528 kB, budget warning as before). **Mutations,** each reverted: login without the skip token → 3 tests fail; a toast for every 4xx → 4 fail; "session expired" on an anonymous 401 → 1 fails.
>
> **Push note:** a first push (`f3d1a14`) lacked `core/errors/` and didn't build on GitHub; replaced by `da60ed9` with `--force-with-lease` (2026-12-27).

**Correction:** the backend field is still `errorMessage`, and `ApiService.formatErrors` still strips the status. `login-page.ts` still passes a string to `notificationService.show`. Step 1 depends on the contract from [ERR-01](#err-01).

**Where:** `api.service.ts:58-61`, `login-page.ts:53-57`, `error-interceptor.ts`.
**Problem:** `ApiService.formatErrors` rethrows `error.error` (the body), so components lose `status`. `login-page` then reads `err.error?.message` (undefined) while the backend sends `errorMessage`. `notificationService.show(err.message)` passes a **string** where `ToastMessageOptions` is expected. Errors are logged with `console.error` and toasts are shown twice (interceptor + component). The interceptor ignores 404/409/422 and uses hard-coded English strings although the app has ar/en/fr.

**Prompt:**
```
Rework frontend error handling:
1. Define `interface ApiError { status: number; code?: string; title: string; detail?: string;
   errors?: {field: string; message: string}[]; traceId?: string }` (matching the backend ProblemDetail).
2. Convert HttpErrorResponse → ApiError in ONE place (the errorInterceptor), rethrow the ApiError,
   and remove catchError/formatErrors from ApiService.
3. The interceptor shows global toasts only for 0/401(session expiry)/403/5xx. 400/404/409/422 are left to
   the caller (forms map `errors` to field errors). Add an HttpContextToken SKIP_GLOBAL_ERROR so callers
   (e.g. login, where 401 means wrong credentials) can opt out of the global toast and the session clear.
4. Fix login-page: show `apiError.detail` in errorMessage. Remove the wrong notificationService.show(string) call.
5. All user-facing strings go through i18n keys (see FE-07).
6. Unit-test the interceptor per status code and the SKIP_GLOBAL_ERROR token.
```

---

<a id="fe-04"></a>
### FE-04 🟠 Guards are broken or inverted

> **✅ DONE** (2026-12-27) · Commit `8266daa` (29 files, +669 / −95). Explained in `realized tasks explanation.md`. Completes stage B5.
>
> | Prompt step | Result |
> |---|---|
> | 1. Paths in one place | ✅ `core/routing/app-paths.ts`: `APP_PATHS` (`/auth`, `/`, `/403`; not `APP_ROUTES`, to avoid confusion with `routes`). `safeReturnUrl` accepts only the app's own paths: not `https://…`, `//…`, `/\…`, nor `/auth` itself (a loop) |
> | 2. `guestGuard` | ✅ Replaces `reverseAuthGuard` (deleted), a `CanMatchFn` on `auth`: signed in → home |
> | 3. `authGuard` + `returnUrl` | ✅ Visitors go to `/auth?returnUrl=…` (query and fragment kept, from the navigation in progress); the login page goes back there. `MainLayout` keeps the page too when the session ends |
> | 4. `permissionGuard` | ✅ Reads `requirePermissions(...)` / `requireAnyPermission(...)` from route data, typed against the API's `Permission` list. Waits for `checkSession()` (a direct link works). Signed out → `/auth`, missing → `/403`, no permissions declared → refused. `AuthService.hasAllPermissions` added |
> | 5. Pages | ✅ Home, 403 and 404, lazily loaded. The 404 replaces the `**` → `''` redirect, inside the signed-in shell: a signed-out visitor signs in first, so the list of pages isn't revealed |
> | 6. `*hasPermission` | ✅ `*appHasPermission` (ESLint's `app` prefix): one or several permissions, all or `match: 'any'`, follows the session |
> | 7. Tests | ✅ The app's real routes with the real login page (direct link → sign in → back to it; `/auth` signed in → home; 403; typo → 404), each guard, the directive, `safeReturnUrl` (10 refused cases), login with `returnUrl` (two open-redirect attempts). `signInAs()` fixture |
>
> **Verified:** lint, format check, `check:api`, **130 tests** (96 before), build. **Mutations,** each reverted: `returnUrl` accepting `//evil.example` → 2 fail; login ignoring `returnUrl` → 2; `guestGuard` off the route → 1; a route without permissions opening → 3; not waiting for the session (the old deep-link bug) → 2; directive "all" as "any" → 1; typos redirected home → 2. Not checked in a browser.

**Where:** `reverse-auth-guard.ts`, `permission-guard.ts`, `app.routes.ts`.
**Problem:** `reverseAuthGuard` redirects **unauthenticated** users to `/dashboard` in its `catchError` (inverted). It isn't applied to `/auth`, and `/dashboard` doesn't exist. `permissionGuard` redirects to `/login` (the route is `/auth`), skips `checkSession()` when not initialized (so on a deep link `currentUser` is still null → denied), and hard-codes the `:read` suffix. The wildcard redirect `**` → `''` turns every typo into an auth check.

**Prompt:**
```
Fix and standardize Angular route guards:
1. Centralize route paths in a constant (APP_ROUTES = { auth: '/auth', home: '/', forbidden: '/403' }).
2. guestGuard (rename reverseAuthGuard to a CanMatchFn): authenticated → redirect home; unauthenticated
   or error → allow. Apply it to the 'auth' route.
3. authGuard: uses checkSession() (which now never errors, see FE-01) and redirects to /auth with a
   returnUrl query param. After login, navigate to returnUrl.
4. permissionGuard(...required: AppPermission[]): await checkSession() first, then check
   hasAnyPermission/hasAllPermissions. Unauthenticated → /auth, missing permission → /403. Read
   required permissions from route data (data: { permissions: ['role:read'] }) instead of the
   string-concatenated ":read".
5. Add a simple HomePage (dashboard) child under MainLayout, a 403 page and a 404 page. Change the
   '**' route to the 404 page.
6. Add a *hasPermission structural directive for showing/hiding UI elements.
7. Unit tests for each guard.
```

---

<a id="fe-05"></a>
### FE-05 🟠 Frontend/backend contract mismatch

> **✅ DONE** (2026-12-27) · Commits `225d4fe` (33 files, +2179 / −74) and `d380204` (the pre-commit hook fix, same subject). (Update: the prompt's note "Generating it from the API is still open" is done here: `AppPermission` is `ApiSchemas['Permission']`, generated from the contract.) Explained in `realized tasks explanation.md`. **This completes stage B4.** Before: `AuthUserProfileDto` fixed by [BUG-05](#bug-05) (`14c65e1`), `AppPermission` by [ARC-01](#arc-01) (`327c94b`), the register DTO removed with signup.
>
> | Prompt step | Result |
> |---|---|
> | 1. Generated types | ✅ `openapi-typescript` 7.13.0 (pinned; an npm override resolves its `typescript ^5` peer to the project's 6.0) generates `src/app/core/api/generated/schema.ts`, committed, from the **committed contract** `docs/api/openapi.json`: no running back end needed. `npm run generate:api` / `npm run check:api` run `scripts/generate-api.mjs` (plain Node, works on Windows): first a strict validation with `@redocly/openapi-core` (`struct`, `no-unresolved-refs`), then generation and Prettier. CI runs `check:api` |
> | 2. DTOs | ✅ One-line aliases of the generated types: `LoginRequestDto = ApiSchemas['LoginRequest']` (both fields required), `AuthResponseDto = ApiSchemas['LoginResponse']` (`{ message }` only: no `token`, no `user`), `AuthUserProfileDto = ApiSchemas['UserProfile']` (`id: number`, `firstname?: string \| null`) |
> | 3. Permissions | ✅ `AppPermission = ApiSchemas['Permission']`, generated: a `Permission` schema whose enum is `PermissionRegistry.all()` (`PermissionOpenApi`), used by every field marked **`@PermissionValues`** (`PermissionValuesModelConverter`: explicit, no field-name matching; a marker on a non-collection stops startup) |
> | 4. Contract snapshot test | ✅ `OpenApiContractTest` (6): live `/v3/api-docs` = the committed file, normalized (keys sorted, no `servers`, `info.version` = `0.0.0` so the document stays valid); `-Dopenapi.update` rewrites it; path from the `openapi.contract` Maven property (surefire). Also: permission enum = registry, exactly one documented 2xx per operation, no `...DTO` schema name, required/nullable fields |
>
> **The contract made accurate first** (otherwise generation would have copied springdoc's gaps):
> - **Required and nullable:** `RecordNullabilityModelConverter`: a record component is required unless `@Nullable` (JSpecify), which also allows `null` (OpenAPI 3.1 `type: [x, "null"]`). Before, no response field was required. The PATCH body requires nothing.
> - **Public schema names:** `@Schema(name = ...)` on every DTO record (`UserProfile`, `RoleSummary`, `Role`, `LoginRequest`, `LoginResponse`, `CreateRoleRequest`, `UpdateRoleRequest`): a Java rename no longer changes the contract. Generic wrappers keep springdoc's name (`PageResponseRole`): a `@Schema` name on `PageResponse` dropped the type argument, so every page type would have collided (tried, reverted).
> - **Status codes** (external review): the contract said 200 everywhere, while `POST /roles` answers 201, `DELETE /roles/{id}` 204 and refresh 204. Handlers now return plain bodies with `@ResponseStatus` (one declaration for the real and the documented status); refresh, which builds its own response, has `@ApiResponse(204, content = @Content)`. New `ArchitectureTest` rule: a handler returning `ResponseEntity` must declare `@ApiResponse`.
>
> **Front-end boundaries:** paths written once in `api-contract.config.cjs` (read by the script and ESLint; the back end's side is the Maven property). ESLint `no-restricted-imports`: only `core/api/api-types.ts` imports `generated/`; only `*.model.ts` (and `core/auth/dto/*.dto.ts`) import `api-types`. A feature names its API types in its own model file; components and services import that. One generated file kept on purpose: `ProblemDetail`, `Permission` and the page type are shared, and the file is an artifact like a lock file.
>
> **Also:** `.husky/pre-commit` loads nvm's default Node when the git client has none on `PATH` (IntelliJ started from the desktop doesn't read `~/.bashrc`: `npx: not found`), else exits with a clear message; front-end README note. Both READMEs: "API contract" (update workflow), type ownership, generate/check scripts.
>
> **Verified:** `./mvnw clean verify`: **400 tests**, Checkstyle, Spotless, coverage gates; snapshot = live API, two runs identical. Front end: `check:api`, lint, format check, **75 tests**, build; `actionlint` clean; OSV clean (`npm audit`: only the 3 accepted `glob`/`minimatch` findings). **Mutations,** each reverted: `firstname` non-null → contract test fails; `info.version` removed → `check:api` fails ("The field `version` must be present"); `password` optional in the contract → `test:ci` fails (TS2344); refresh without `@ApiResponse` → `ArchitectureTest` fails; create without `@ResponseStatus` → `RoleManagementTest` gets 200 instead of 201; `Role.permissions` without `@PermissionValues` → contract test fails; ESLint probes: a component importing `api-types` or `generated/`, and a model importing `generated/`, all refused. Hook run with IntelliJ's exact `PATH`: finds nvm's `npx`; without nvm: the message, exit 1.
>
> **Follow-ups:** `scripts/generate-api.mjs` drops openapi-typescript's "auto-generated, do not edit" header (`astToString` without `COMMENT_HEADER`); restore it. The logout 200 vs refresh 204 inconsistency stays (a behaviour change). `permission-guard.ts` still casts `${feature}:read` to `AppPermission` ([FE-04](#fe-04)).

**Correction:** remove `RegisterRequestDto` from step 2. `AuthResponseDto.token` and `user` are still declared and never sent. Step 1 needs the API docs reachable in dev, which [SEC-05](#sec-05) keeps.


> ℹ️ **After [Phase 1](#phase-1)** the register DTO mismatch disappears (signup is removed).
**Where:** `auth-user-profile.dto.ts`, `register-request.dto.ts`, `auth-response.dto.ts`, `login-request.dto.ts`.
**Problem:** The permission format differs (`user:read` vs `role::read`), and the frontend permission list (`user:*`, `invoice:*`) doesn't exist on the backend. `role.permissions` isn't in the backend response. `id: string` vs a Java `long`. `RegisterRequestDto` lacks `firstname`/`lastname`, which the backend requires. `AuthResponseDto.user` and `token` are never returned. Login DTO fields are optional although required.

**Prompt:**
```
Align frontend DTOs with the backend API and prevent future drift:
1. Generate TypeScript models from the backend OpenAPI spec (/v3/api-docs) with openapi-typescript
   or ng-openapi-gen into src/app/core/api/generated (git-tracked or generated in CI). Add an npm
   script "generate:api".
2. If not generating, manually fix: AuthUserProfileDto { id: number; email; firstname; lastname;
   role: { name: string; permissions: AppPermission[] } }, RegisterRequestDto { firstname; lastname;
   email; password }, LoginRequestDto with required fields, AuthResponseDto { message: string }.
3. AppPermission must match the backend permission strings exactly (single format, see ARC-01).
   Remove the fictional invoice/user permissions or add them to the backend.
   [Done by ARC-01, 327c94b: AppPermission = role:* and user:*, the backend's exact strings.
   Generating it from the API is still open.]
4. Add a contract test (backend) that snapshots the OpenAPI JSON, so API changes are visible in PRs.
```

---

<a id="fe-06"></a>
### FE-06 🟡 `ApiService` defects

> **✅ DONE** (2026-12-26) · Commit `7e563b3` (16 files, +463 / −53). `ng lint`, `prettier --check .`, `tsc` and `ng build` pass; the 5 specs that compile pass (**24 tests**, 21 new). Explained in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. URL building | ✅ `joinApiUrl(base, path)` strips slashes on both sides (`'roles'`, `'/roles'`, `'roles/'` alike); the broken `/\/\$/` is gone |
> | 2. One source for the prefix | ✅ `API_PATH = '/api/v1'` in `core/config`, the only place it's spelled. `NG_APP_API_BASE_URL` is now an **origin or empty** (same origin, the default); `config.apiUrl` = origin + `API_PATH` |
> | 3. `patch<T>()` | ✅ Added (role update is a PATCH) |
> | 4. Interceptors | ✅ `credentialsInterceptor` (`withCredentials` on API requests only, never another site; `ApiOptions.withCredentials` removed, it was forced on every call) and `timeoutInterceptor` (`timeout(config.timeout)` on API requests; `TimeoutError` → `HttpErrorResponse` 408 with an `ApiProblem` body, code `REQUEST_TIMEOUT`, the one code made by the front end). One ordered list, `API_INTERCEPTORS`, used by `app.config.ts` and the tests. **Order changed from the prompt:** credentials → **error → timeout**, because errors travel back in reverse order and `errorInterceptor` must be outside `timeoutInterceptor` to see the 408. `errorInterceptor` gets a 408 case ("The server took too long to answer.") instead of falling into "network error" |
> | 5. Dev proxy | ✅ `proxy.conf.json` (`/api` → `http://localhost:8080`), `proxyConfig` on `ng serve`. **Unblocks [SEC-07](#sec-07)** |
> | 6. Config through the token, validated | ✅ `buildAppConfig` checks at load: base URL empty or an `http(s)` origin without path/query/hash; timeout a positive whole number of ms; messages name the variable. **Changed from the prompt:** an empty base URL is the normal case (proxy), not an error. The environment is read only in the root `app.config.ts`, so specs don't depend on a developer's `.env`; `providePrimeNG` takes the value directly (static configuration) |
> | 7. Licence key is public | ✅ In `.env.example`, the README and `app.config.ts` |
> | 8. Tests | ✅ `app.config.spec.ts` (rules, `isApiRequest`: `/api/v10` and another site's `/api/v1` are not the API), `api.service.spec.ts` (stub replaced: URL joining, every method, error body rethrown), `credentials-interceptor.spec.ts`, `timeout-interceptor.spec.ts` (through `API_INTERCEPTORS`: 408 reported, answer in time, non-API untouched) |
>
> **Mutation checks** (restored afterwards): timeout before error in `API_INTERCEPTORS` → the "error interceptor reports" test fails; `isApiRequest` as a bare prefix → the `/api/v10` test fails. **Proxy end to end:** a stand-in API on 8080 and `ng serve` on 4300: `GET /api/v1/users/me` arrived with its path, the `Set-Cookie` (`Path=/api/v1/auth`) came back unchanged, `/auth` served the app; both processes stopped afterwards (the dev server by its PID: killing `npx` had left it running).
>
> **Found:** the developer's local `.env` had `NG_APP_API_BASE_URL=localhost:8080/` (no scheme), which the old code turned into a path on the app itself; the new validation refuses it. The fix (`NG_APP_API_BASE_URL=` empty) is the developer's to make; Claude didn't edit `.env`. **Not done:** `test:ci` still fails on the `permission-guard.spec.ts` stub ([TST-01](#tst-01), B7); login through the proxy and the timeout toast not checked in a browser; bundle 525.6 kB (budget warning).

**Where:** `core/services/api.service.ts`.
**Problem:** The regex `/\/\$/` matches the literal string `"/$"`, not a trailing slash, so `http://host/` + `/api/v1` gives `//api/v1`. `API_VERSION` is hard-coded and duplicates the backend context path. There's no `patch` method (the backend role update is PATCH). `timeout` config is never applied. `withCredentials: true` is forced on every call (that's fine, but better handled by an interceptor). `APP_CONFIG_VALUE` is referenced directly in `app.config.ts`, which bypasses the DI token.

**Prompt:**
```
Fix src/app/core/services/api.service.ts:
1. Trailing slash regex: replace(/\/+$/, ''). Build URLs with a helper that also strips leading
   slashes from `path`.
2. Move the version prefix into config (NG_APP_API_BASE_URL already includes /api/v1, or a separate
   NG_APP_API_PREFIX). Keep one source of truth.
3. Add patch<T>().
4. Create interceptors: credentialsInterceptor (withCredentials: true for API URLs only) and
   timeoutInterceptor (rxjs timeout(config.timeout), mapping TimeoutError to an ApiError with status 0
   or 408). Register them in app.config.ts in a documented order (credentials → timeout → error).
5. Use a dev proxy (proxy.conf.json, "/api" → http://localhost:8080) so dev is same-origin like prod
   (simplifies CORS and CSRF, see SEC-07).
6. In app.config.ts read config through the APP_CONFIG token where possible; validate env values at
   startup (throw a readable error if NG_APP_API_BASE_URL is empty).
7. Note in docs that NG_APP_PRIMEUI_LICENSE_KEY ends up in the public bundle (it isn't a secret).
8. Unit tests for URL building and each interceptor.
```

---

<a id="fe-07"></a>
### FE-07 🟡 Incomplete or placeholder features

> **✅ DONE** (2026-12-27) · Commits `05ccb50` (54 files, +1049 / −115) and `61142d2` (10 files, +352: the files the first one missed; the CI run of `05ccb50` was cancelled by the second push, so no broken state reached CI). Explained in `realized tasks explanation.md`. First step of stage B6.
>
> | Prompt step | Result |
> |---|---|
> | 1-2. Signup, activation | ➖ Obsolete: signup removed |
> | 3. i18n | ✅ `@jsverse/transloco` 8.4. `public/i18n/{en,fr,ar}.json`: 43 keys each (errors and toasts, login form, pages, header, titles). Starting language: last choice (only the code, in `localStorage`), else the browser's, else English; loaded before the app is shown, with English as fallback. `LanguageService` sets `<html lang dir>`; Arabic is `rtl`, new CSS uses logical properties. Switcher on the sign-in page and in the header. Error texts are keys (`userMessage(problem, t)`); the login error is translated again on a language change. API `detail` texts stay in the API's language |
> | 4. LoggerService | ⏩ Left to [LOG-01](#log-01) (front end), next in B6, which has the detailed design. `LoggerService` now uses `@Injectable({ providedIn: 'root' })`; the misleading "Corrected from @Service()" comment removed. **Update:** done in LOG-01 front end (`5d44610`) |
> | 5. MainLayout | ✅ Header: app name, switcher, "Signed in as <name>" (email without a name), Sign out (`logout()`, the FE-01 effect navigates). Navigation from the `NAV_ITEMS` token, each entry with its permissions, filtered with `hasAllPermissions` and following the session |
> | 6. Image, title, favicon | ✅ The image existed already. `TranslatedTitleStrategy`: a route's `title` is a key, shown as "Home · Assofin", translated again on a language change. SVG favicon (`favicon.ico` was referenced but missing) |
>
> **Also:** the password show/hide icon is a real button (keyboard, screen readers); the dead "or forget password" link removed (no reset exists).
>
> **Tests:** 27 new: the three files keep the same keys, none empty, the same `{{placeholders}}`; every problem code has a text; the language rules; RTL; titles; the switcher; the shell; the real start through the app's interceptors. `provideTestI18n()` loads the real files, so the specs check the English texts users see. **Verified:** lint, format check, `check:api`, **157 tests** (130 before), build, `npm ci` with npm 10; a clean copy of `61142d2` passes all of it, and front-end CI passed on GitHub. **Mutations,** each reverted: Arabic left to right → 2 fail; a key missing in `fr.json` → 3; titles not updated → 1; navigation not filtered → 1. A fifth showed a wrong claim of mine: a "circular dependency" in `errorInterceptor` doesn't exist (the errors came from specs missing Transloco); the comment was corrected.
>
> **Not checked:** the screens in a browser (Arabic RTL in particular); the French and Arabic wording was written without a native review (Arabic plurals: "{{minutes}} دقائق" is right for 3 to 10 only). Initial bundle 548 → 571 kB (500 kB budget, a known follow-up).

**Correction:**
- Steps 1 and 2 no longer apply.
- `/img/auth-side-image2.png` **does exist now** in `public/img/`, so that part of the problem is resolved.
- `main-layout.html` still shows the placeholder `main-layout works!`.
- `LoggerService` uses `@Service()`, which exists in Angular 22, while other services use `@Injectable({ providedIn: 'root' })`. Choose one convention. The comment in `notification.service.ts` ("Corrected from @Service()") is misleading.


> ℹ️ **After [Phase 1](#phase-1)** the signup form and activation page are out of scope (removed, not completed).
**Where:** `signup-form.ts/html` (empty), no activation page although the backend emails `${FRONTEND_ACTIVATION_URL}` (`/activate`), `public/i18n/{ar,en,fr}.json` (0 bytes, no i18n library installed), `logger.service.ts` (empty), `login-page.html` references `/img/auth-side-image2.png` (it doesn't exist; only `bg-image.jpeg` does), `MainLayout` without a header, nav or logout.

**Prompt:**
```
Complete the auth boilerplate UI:
1. SignupForm: reactive form (firstname, lastname, email, password, confirmPassword with a
   cross-field validator), backend validation errors mapped to fields, success state
   "Check your inbox to activate your account".
2. ActivateAccountPage at /auth/activate: reads ?token, POSTs to /auth/activate (BUG-07), shows
   success/expired states, and offers "resend activation email".
3. i18n: install @jsverse/transloco (or ngx-translate), wire the existing public/i18n/{en,fr,ar}.json
   files, add a language switcher, and support RTL for Arabic (set dir="rtl" on <html> dynamically).
   Move every hard-coded string (interceptor messages, forms) to translation keys.
4. LoggerService: levels (debug/info/warn/error) that are no-ops in production (isDevMode()), with a
   hook to send errors to a remote collector later. Provide a global ErrorHandler using it.
5. MainLayout: header with user name, logout button (calls AuthService.logout then navigates),
   sidebar/nav driven by permissions.
6. Fix the missing image reference, set a proper <title> (with Title strategy per route) and favicon.
```

---

<a id="fe-08"></a>
### FE-08 🟡 Frontend tooling and markup

> **✅ DONE** (2026-12-26) · Commit `52c543b` (42 files, +2751 / −345, of which ~2580 in `package-lock.json` and most of the rest the one-time Prettier run). `ng lint`, `prettier --check .` and `ng build` pass. Explained in `realized tasks explanation.md`.
>
> | Prompt step | Result |
> |---|---|
> | 1. ESLint and scripts | ✅ `ng add angular-eslint@22` (22.9.0): `eslint.config.js` with `@eslint/js` recommended, typescript-eslint recommended + stylistic, Angular TS rules, `templateRecommended` + **`templateAccessibility`**; `no-console` and `@typescript-eslint/no-explicit-any` as errors; `lint` target in `angular.json`. The first run found **13 errors**, all fixed without behaviour change: unused imports and parameters (3 guards, interceptor), `<img>` without alt in `AuthLayout` (decorative → `alt=""`), empty interface in `env.d.ts` (kept with a justified one-line exception: declaration merging into `NodeJS.ProcessEnv`), and the 3 `console` calls, each with a targeted exception (two point at stage B6, which replaces them with the logger; `main.ts` is justified: nothing else can report a failed start). Scripts: `lint`, `format`, `format:check`, `test:ci` (`ng test --watch=false --coverage`, `@vitest/coverage-v8` 4.1.12 = the Vitest version) |
> | 2. Undeclared dependencies | ✅ No change needed: every imported package is declared; `@primeicons/angular` is no longer imported |
> | 3. Nested form | ✅ Already done in [FE-09](#fe-09) |
> | 4. husky + lint-staged | ✅ `.husky/pre-commit` → `lint-staged` (from `package.json`): `eslint --fix` + `prettier --write` on `*.{ts,html}`, `prettier --write` on `*.{css,json,md}`. `prepare: cd .. && husky assofin-frontend/.husky` (the git root is the parent folder). Dry run with `--diff` on the FE-02 commit: passes, index untouched. **Not activated by Claude:** it sets `core.hooksPath` in the repository's git config; `npm run prepare` (or `npm ci`) turns it on |
> | 5. README | ✅ `assofin-frontend/README.md` replaces the CLI text: run, environment variables (not secret: they reach the browser), scripts, the hook, structure, aliases, seven steps to add a feature, conventions |
> | 6. Accessibility basics | ✅ Labels already present. **Focus:** pages render in `<main id="main-content" tabindex="-1">`; `App` focuses it after every navigation but the first. **Live error:** `LoginPage.errorMessage` now shown under the form in an always-present `aria-live="polite"` region (the gap noted in FE-09). Decorative login image: alt "avatar-1" → `""`. `<title>`: "Assofin" |
>
> **Also:** Prettier run once over the front end (32 files; only whitespace, quotes and line breaks: no CSS rule or code removed, checked), so `format:check` and OPS-02's CI can pass from the start.
>
> **Not done, found:** `test:ci` still fails on the `permission-guard.spec.ts` stub ([TST-01](#tst-01), B7), so no coverage report yet. A wrong password now shows the toast and the inline message, announced twice by a screen reader; left for [FE-03](#fe-03)/[FE-05](#fe-05) (B4), since it changes ERR-01's design. Focus and the inline error not checked in a browser. npm skipped one optional install script (`msgpackr-extract`, which has a JavaScript fallback).

**Correction:** no file in `src/` imports `@primeicons/angular` any more, so step 2 applies only if it's imported again. It's still installed transitively. The nested `<form>` in `login-page.html` is still there.

**Where:** `package.json`, `login-page.html`, `index.html`.
**Problem:** No ESLint (`angular-eslint`). Prettier is installed but has no script or CI check. `@primeicons/angular` is imported but not declared in `package.json` (it's only present transitively, so it can break on any install). `login-page.html` wraps `<app-login-form>` (which has its own form) inside another `<form>`, which is invalid nested-form HTML that can cause double submits. `README.md` is the default CLI text. `version: 0.0.0`.

**Prompt:**
```
Harden frontend tooling:
1. `ng add angular-eslint`; enable recommended + template accessibility rules, plus no-console and
   @typescript-eslint/no-explicit-any as errors. Add npm scripts: lint, format, format:check, test:ci
   (vitest run --coverage).
2. Declare @primeicons/angular explicitly in dependencies with a pinned compatible version; run
   `npm ls` to check for other undeclared imports.
3. Remove the outer <form> in login-page.html (use a <div>/<section>).
4. Add husky + lint-staged pre-commit (prettier + eslint on staged files).
5. Replace the CLI README with project-specific docs (structure: core/features/layouts/shared,
   conventions for adding a feature module, env vars, scripts).
6. Add accessibility basics: labels for inputs, aria-live for form errors, focus management after
   navigation.
```

---

## 5. Suggested order of work

0. **Phase 1, closed registration** ([section 3](#phase-1)): [1.1](#phase-1-1) PR → [1.2](#phase-1-2) merge → [1.3](#phase-1-3) branch → [1.4](#phase-1-4) remove register/activation/Redis → [1.5](#phase-1-5) bootstrap ([BUG-01](#bug-01), [BUG-03](#bug-03) first) → [1.6](#phase-1-6) `POST /users` → [1.7](#phase-1-7) verify + PR. Closes [SEC-01](#sec-01) and [BUG-02](#bug-02).
1. **Make it safe:** [SEC-02](#sec-02), [SEC-03](#sec-03), [SEC-04](#sec-04), [SEC-05](#sec-05)
2. **Make it work end-to-end:** [BUG-04](#bug-04), [BUG-05](#bug-05), [FE-01](#fe-01), [FE-05](#fe-05)
3. **Make it trustworthy:** [TST-01](#tst-01) (Testcontainers + key flows), [PER-01](#per-01) (Flyway; port the Phase 1 seeding to migrations if you adopt it), [ERR-01](#err-01)
4. **Make it reusable:** [ARC-01](#arc-01), [ARC-02](#arc-02), [CFG-01](#cfg-01), [CFG-02](#cfg-02), [CFG-03](#cfg-03), [CFG-04](#cfg-04), [CFG-05](#cfg-05), [FE-02](#fe-02), [FE-03](#fe-03), [FE-04](#fe-04), [FE-06](#fe-06)
5. **Make it operable:** [OPS-01](#ops-01), [SEC-06](#sec-06) (login only), [SEC-07](#sec-07), [SEC-09](#sec-09), [PER-02](#per-02), [PER-03](#per-03), [PER-04](#per-04)
6. **Polish:** [HYG-01](#hyg-01), [FE-07](#fe-07), [FE-08](#fe-08), [ARC-04](#arc-04), [SEC-08](#sec-08)
7. **Only if email features return:** [BUG-06](#bug-06), [BUG-07](#bug-07), [ARC-03](#arc-03)
8. **Logging and audit (after Phase 1 and steps 1 to 6 are done):** [LOG-01](#log-01). It finishes [SEC-02](#sec-02) and replaces item 3 of [OPS-01](#ops-01). It comes last on purpose: by then the user-management endpoints, the error contract ([ERR-01](#err-01)) and ESLint ([FE-08](#fe-08)) exist, so the audit events, the `requestId` in error bodies and the `no-console` rule have stable code to attach to.

Once Phase 1 and steps 1 to 4 are done, this would reasonably score **7.5 to 8 / 10** as an enterprise starter. Step 5 is what moves it to "production-grade platform template".

---

## 6. New issues found during this review

<a id="fe-09"></a>
### FE-09 🔴 The frontend does not compile

> **✅ DONE** (2026-12-26) · Commit `4eb0b1b` (3 files, +13 / −3), no behaviour change. **`ng build` passes** (exit 0); the 6 errors below are gone. One warning: the initial bundle is 520 kB, 20 kB over the 500 kB budget. Explained in `realized tasks explanation.md`. **This completes stage B1.**
>
> | Prompt step | Result |
> |---|---|
> | 1. `LoginPage` imports `LoginForm` | ✅ Added to `imports` |
> | 2. `LoginForm` PrimeNG imports | ✅ `IconField`, `InputIcon`, `InputPassword`, `InputText`: exactly the four `97ed947` removed, all present in PrimeNG 22.1.1 (selectors `p-iconfield`, `p-inputicon`, `[pInputPassword]`, `[pInputText]`) |
> | 3. No nested form | ✅ `<form class="auth-form">` → `<div class="auth-form">` with a comment; the CSS targets `.auth-form`, so styling is unchanged |
> | 4. Build and tests | ✅ Build passes. ❌ **`ng test` still fails**, for reasons outside this fix: `permission-guard.spec.ts` (CLI stub) doesn't compile, because it calls `permissionGuard` as a guard while the real one is a factory (`permissionGuard('role:read')`), so no test runs at all. With that file set aside for one run (then restored): **10 tests pass, 7 fail** (8 files pass, 6 fail); all 7 are stubs with an empty `TestBed` missing `MessageService` (`App`, `NotificationService`) or the `app.config` token (via `ApiService`). Fixing the specs is [TST-01](#tst-01) front end, stage B7. **Update:** green since OPS-02 (`943be88`: the stub specs fixed minimally), and the last stubs replaced by real tests in TST-01 (`ccbb637`, with a coverage gate) |
>
> **The ERR-01 checks:** `api-problem.spec.ts` ✅ 3 tests pass. `errorMessage` is still never displayed in `login-page.html` (confirmed; left, "no behaviour change"). Toasts in a browser: ⏳ not checked, they need the running back end (`docker compose up -d --wait`, the API, then `npm start`).
>
> **Also found, left for later:** the input icons have probably never shown. The `<svg data-p-icon="…">` icon components were never imported (no commit in the history adds one), `eye-slash` should be `eyeslash`, and PrimeNG has no `user` icon, so the show-password toggle is invisible though still clickable. Prettier: `login-page.html` already failed `prettier --check` before this change; not reformatted here.
>
> **Update (2026-12-27):** the icons were fixed in TST-01 (`ccbb637`), after the end-to-end tests showed the cost: the empty eye `<svg>`, at its default 300×150 size, covered the Sign in button, so a click there toggled the password instead. `EyeIcon` and `EyeSlashIcon` imported, `eyeslash` spelt right, the user icon removed, and a unit test checks every icon draws something. The login error has been shown since FE-08 (`52c543b`), and `login-page.html` passes `prettier --check` since (`npm run format:check` in CI).

**Where:** `features/auth/pages/login-page/login-page.ts`, `features/auth/components/login-form/login-form.ts`.
**Problem:** `ng build` fails with 6 errors:
- `NG8001: 'app-login-form' is not a known element`, because `LoginPage` has `imports: []`. Introduced by `70fc7f8`, which removed the `LoginForm` import while removing signup.
- `TS2559: Type 'Event' has no properties in common with type 'LoginRequestDto'`, a consequence of the first error.
- `NG8001` for `p-iconfield` and `p-inputicon` (twice each), because `97ed947` removed the PrimeNG imports. `pInputText` and `pInputPassword` fail **silently**: Angular treats them as plain attributes, so there's no error but the inputs lose their behavior.

**Impact:** the UI can't be built or run, so no frontend issue can be verified. `ng test` can't be trusted either.

**✏️ Prompt:**
```
Fix the Angular build, with no behavior change:
1. login-page.ts: import LoginForm from '../../components/login-form/login-form' and add it to
   @Component.imports.
2. login-form.ts: restore IconField (primeng/iconfield), InputIcon (primeng/inputicon),
   InputPassword (primeng/inputpassword) and InputText (primeng/inputtext) in @Component.imports.
3. Remove the outer <form class="auth-form"> from login-page.html (use a <div>): LoginForm has its
   own <form>, and nested forms are invalid HTML. Keep the same CSS class.
4. Verify with `npm run build`, then run `npm test` and report the result honestly.
Commit message: "fix(frontend): restore component imports so the application compiles (FE-09)".
```

---

<a id="auth-01"></a>
### AUTH-01 🟠 Refresh tokens with rotation, stored in Redis

> **✅ DONE** (back end 2026-12-26, front end 2026-12-27) · Takes over step 4 of [SEC-09](#sec-09). Front end (step 10) in `70bb605` (10 files, +398 / −24), stage B5; see its table below. Two commits: `db3bf4e` (the mechanism, 33 files, +1513 / −28) and `6662806` (the corrections, 10 files, +104 / −35). Full build: 303 tests pass (271 before AUTH-01, +30, +2), then the formatting check. The design is explained in `refresh token explained.md`, the choices in [section 9](#decision-tokens), the commits in `realized tasks explanation.md`.
>
> | Step | Result |
> |---|---|
> | 1-2. Redis dependency and container | ✅ `db3bf4e`: Boot starters only, no custom config (ARC-03). `redis:8.10.2-alpine`, password, `appendonly yes`, `127.0.0.1`, healthcheck through `REDISCLI_AUTH`; same image in Testcontainers, checked by `LocalEnvironmentContractTest`. `testcontainers-redis` not needed: a `GenericContainer` with `@ServiceConnection(name = "redis")` is enough |
> | 3-6. Properties, store, service, cookies | ✅ `db3bf4e`: `RefreshTokenProperties` (8 h, 7 d, 10 s, validated), `RefreshTokenStore` port and `RedisRefreshTokenStore` adapter, four Lua scripts, only SHA-256 hashes in Redis, `RefreshTokenService`, three new `AuthCookieService` methods |
> | 7. Endpoints | ✅ Login sets both cookies; `POST /auth/refresh` (public) rotates; logout revokes the family. **Corrected in `6662806`:** the losing tab gets **204 without `Set-Cookie`** (was 401); logout answers **503 `SESSION_REVOCATION_UNAVAILABLE`** when Redis can't confirm, cookies still cleared (was 200) |
> | 8. Revoke sessions on password change or disabling | ⏸️ `revokeAllForUser` is ready and tested, but no feature changes a password or disables a user yet. Call it when one does. Disabled users are already refused on each request and at refresh |
> | 9. `JWT_EXPIRATION=15m` in `.env.example` | ✅ Done. Since `70bb605` your own `.env` can use 15 minutes too (section 8) |
> | 10. Angular silent refresh | ✅ `70bb605`, stage B5: see the front-end table below |
> | 11. Tests | ✅ Rotation, race, reuse, revocation, absolute limit, no raw token in Redis, 16 concurrent refreshes, HTTP flow, Redis outage (refresh 503, logout 503, access-only login). Mutation checks: disabling the "already rotated" check fails 3 tests, storing the raw token fails 8 |
>
> **Front end, step 10 (`70bb605`, 2026-12-27).** The client rules of `refresh token explained.md`, section 13:
>
> | Rule | Result |
> |---|---|
> | 1. On 401, refresh once, shared, then retry once | ✅ `sessionRefreshInterceptor`: any API 401 except login, refresh and logout (`NO_REFRESH_ON_401` in `core/auth/auth-endpoints.ts`, the same paths `AuthRepository` calls) → `AuthService.refreshSession()` (one in-flight `POST /auth/refresh`, `shareReplay`, reset in `finalize`) → the request replayed once. Every method is retried: a 401 means the filter refused it before any code ran. Timeouts and 5xx never are |
> | 2. Both 204s alike; wait if the winner's cookie isn't stored yet | ✅ Every retry waits `SESSION_REFRESH_SETTLE_MS` (150 ms, an injection token; 0 in tests): once per access-token lifetime, not per request |
> | 3. Refresh 401 = sign in again; 503 and 429 = not a logout | ✅ Refresh 401 → the call's own 401 goes on, `errorInterceptor` clears the session and says it expired, once. 503, 429, network → the call fails with **that** error (rebuilt as an `HttpErrorResponse`, `Retry-After` kept), shown by `errorInterceptor`, session kept |
> | 4. Never loop | ✅ The retry's errors go on as they are: a second 401 is not refreshed again. Refresh itself is excluded |
> | Interceptor order | credentials → error → **sessionRefresh** → timeout: `errorInterceptor` sees only the final outcome, and the retry gets its own time limit |
>
> **Bonus:** reopening the app after the access cookie expired keeps the user signed in (`GET /users/me` → 401 → refresh → retried).
> **Tests:** `session-refresh-interceptor.spec.ts` (11): renewed and retried, three parallel calls sharing one refresh, a POST retried with its body and CSRF header, refresh 401 / 503 / 429, no loop, login and logout never refreshed, a 500 not retried, reopening the app. Three older specs updated (a 401 now tries the refresh first). **Verified:** lint, format check, `check:api`, **96 tests** (85 before), build. **Mutations,** each reverted: no retry → 5 fail; one refresh per call → 1; 503/429 treated as sign-out → 2; refresh before `errorInterceptor` → 10; exclusions removed → 15. Not watched through a real 15-minute expiry in a browser. Also: the unused `TempTokenResponse { token }` type removed; front-end README updated.
>
> **Corrections (`6662806`), all four done:** losing tab 204; honest logout; `AuthenticationResponseDTO.token` removed (nothing read it, also removed from the Angular `AuthResponseDto` type, `tsc` clean); formatting of the two files an IDE had reformatted.
>
> **Left as is on purpose (documented in the `refresh()` Javadoc):** the user is reloaded *after* the rotation, so a database failure at that moment consumes the token and the user signs in again. Fixing it here would need an extra Redis read that [AUTH-02](#auth-02) makes unnecessary.
>
> **Decision changed:** "a random opaque string, not a JWT" below describes this issue only. [AUTH-02](#auth-02) replaces it.
>
> **Ready from SEC-09 (`01d61bd`):** every access token has a unique `jti` (for an optional denylist) and an `iss`/`aud` pair; `JwtService` takes the shared `Clock`, so expiry and rotation can be tested.

**Problem:** a stolen JWT stays valid for 24 hours and logout can't revoke it. Shortening the lifetime without a refresh mechanism would log users out every few minutes.

**Design decisions (the full reasoning is in `bioler plate issues back-end and front-end.md`):**
- **Access token:** a JWT, 15 minutes, stateless.
- **Refresh token:** a random opaque string, not a JWT. Only its SHA-256 hash is stored in Redis.
- **Refresh happens in `POST /auth/refresh`, not in `JwtAuthenticationFilter`.** The filter stays stateless, so requests with a valid access token keep working during a Redis outage.
- **Rotation:** each refresh issues a new access token **and** a new refresh token. Reusing an old one revokes the whole session family.
- **Cookie:** `Path=/api/v1/auth`, so it reaches both refresh and logout, and no other endpoint. `__Host-` requires `Path=/`, so production uses `__Secure-refresh_token`.

**✏️ Prompt:**
```
Prerequisites: BUG-04 (AuthenticatedUser), SEC-09 steps 1-3.

Infrastructure
1. pom.xml: spring-boot-starter-data-redis; test: spring-boot-starter-data-redis-test and
   testcontainers-redis. No custom RedisConfig (see ARC-03): use auto-configuration and
   StringRedisTemplate.
2. compose.yaml: redis pinned, password required, appendonly yes, port bound to 127.0.0.1,
   healthcheck through REDISCLI_AUTH.

Backend
3. RefreshTokenProperties: access lifetime stays in JwtProperties; refresh idle TTL (8h), absolute
   TTL (7d), reuse grace (10s), cookie name/path.
4. RefreshTokenStore (port) + RedisRefreshTokenStore (adapter). Keys hold the SHA-256 hash, never
   the raw token. Rotation must be atomic (a Lua script), see BUG-07.
5. RefreshTokenService: issue, rotate, revoke, revokeAllForUser. Reuse of a rotated token after the
   grace window revokes the whole family and raises an audit event.
6. AuthCookieService: add createRefreshTokenCookie, createClearingRefreshCookie, extractRefreshToken.
7. AuthenticationController: login issues both cookies; POST /auth/refresh rotates; logout revokes
   the family and clears both cookies. Permit /auth/refresh in SecurityConfig.
8. Revoke all sessions when a password changes or a user is disabled.
9. JwtProperties expiration: 15 minutes in .env.example.

Frontend
10. In the error interceptor: on 401 (except /auth/login, /auth/refresh, /auth/logout) call
    /auth/refresh once, with a single shared in-flight request, then retry the original request.
    If refresh fails, clear the session.

Tests
11. Rotation issues a new pair; the old token is rejected; reuse after the grace window revokes the
    family; logout revokes; Redis stores no raw token; concurrent refreshes give exactly one winner;
    with Redis down, a valid access token still works and /auth/refresh returns 503.
```

---

<a id="auth-02"></a>
### AUTH-02 🟡 Signed, versioned refresh token with one Redis record per session

> **✅ DONE** (2026-12-26) · `bd28e2b` (29 files, +1509 / −933). Design agreed in [section 9](#decision-tokens). Stage A6, back end only. Full build: **337 tests** pass (303 before), then the formatting check. Explained in `refresh token explained.md` (rewritten) and `realized tasks explanation.md`.
>
> **Before starting:** no real session existed (no target server; the only local Redis data is the container and volume of the Redis removed two months ago, left untouched), so no migration was needed.
>
> | Prompt step | Result |
> |---|---|
> | 1. `JwtProperties`: refresh secret and audience | ✅ `refreshSecretKey` (env `JWT_REFRESH_SECRET`, `@NotBlank`) and `refreshAudience` (default `assofin-refresh`, must differ from `audience`). Startup fails if the key is missing, not Base64, under 256 bits or equal to the access key. `toString()` hides both keys. `application.yml`, `.env.example`, README (table and quick start), test settings, `ProductionProfileStartupTest` updated |
> | 2. `JwtService`: generate and validate | ✅ Own key and parser, **no clock skew**, `typ: rt+jwt` and HS256 checked after the signature, every claim required, `version` an integer from 1 to 2^53 − 2, tokens over 4,096 characters refused before parsing. Returns an immutable `RefreshTokenClaims`. The two keys are never tried for each other |
> | 3. One hash per session | ✅ `assofin:refresh:v2:session:<sid>`: `userId`, `version`, `currentHash`, `previousHash`, `rotatedAt` (ms), `absoluteExpiresAt` (s). TTL = idle limit capped by the end. Rewritten in place |
> | 4. User list | ✅ Sorted set `assofin:refresh:v2:user:<id>`, score = absolute end. Login drops ended ids, adds the new one, keeps the key until the latest end. Rotation doesn't touch it; logout and reuse remove the id (an empty list is deleted); `revokeAllForUser` skips sessions already gone |
> | 5. One rotation script, one reason per case | ✅ `refresh-rotate.lua` checks owner, end, version and hash and applies the answer table. `RotationResult.Reason`: `UNKNOWN`, `EXPIRED`, `RACE`, `REUSE`, `MISMATCH` |
> | 6. Outage vs bug | ✅ Only connection failures and timeouts become `SessionStoreUnavailableException`; a script or type error surfaces as a 500 (tested). The timeout path was checked by a temporary experiment (Redis paused 3 s: 503 after 2002 ms), not by a permanent test |
> | 7. Refresh order | ✅ Verify → load the user by email → sign the new tokens → rotate → send only the committed successor. A database failure leaves the token usable (tested). A signing failure would happen before Redis, by the order of the code (not tested) |
> | 8. Login | ✅ End cut to whole seconds; the session is stored before the cookie is sent; never overwritten |
> | 9. Logout | ✅ Only a valid token's `sid` is used, any version of the session; an invalid one revokes nothing (200); 503 kept when Redis can't confirm |
> | 10. Cookie `Max-Age` | ✅ The time left in the session, rounded down (7 days minus 1 s after a login at `.700`) |
> | 11. Remove the opaque-token code | ✅ Old rotation logic replaced; `refresh-revoke-family.lua` deleted, `refresh-revoke-session.lua` added |
> | 12-22. Tests | ✅ `RefreshTokenRotationTest` (18), `JwtServiceTest` (+20), `RefreshTokenFlowTest` (+4), `RedisOutageTest` adapted: every row of the answer table, both sides of the 10 s limit, version 2 past the idle limit against version 5, 100 rotations, 16 concurrent refreshes, logout racing refresh, forged and swapped tokens, DB failure, legacy AUTH-01 set, no token or email in Redis. Mutation checks: old version as mismatch, grace boundary inclusive (each caught) |
> | Documentation | ✅ `refresh token explained.md` rewritten for AUTH-02 |
>
> **Follow-ups found by the evaluation (2026-12-26), none blocking:**
> 1. Comments: `JwtService` (line 26) still says the access `jti` is "for revocation in AUTH-01"; `RefreshTokenClaims` says "holding an instance means the values are genuine", but its constructor is public.
> 2. A `VerifiedRefreshToken` type, created only by `verify()`, holding the claims and the raw token, so `rotate` can't receive two that don't belong together.
> 3. A permanent timeout test (pause Redis longer than the 2 s timeout).
> 4. If the application ever runs on several servers: read the time inside the scripts (Redis `TIME`), so clock drift can't move the 10 s grace or the end.
> 5. Elsewhere: call `revokeAllForUser` with password change and user disabling; a listener for the reuse event (LOG-01); a cap on logins and sessions per user (SEC-06).
>
> **Configuration:** every environment needs `JWT_REFRESH_SECRET` (another `openssl rand -base64 32`). Changing it ends every session.
>
> **Notes from checking the prompt against the code (2026-12-26):**
> - Keep the repo's names: refresh cookie path `/api/v1/auth`, keys under `assofin:refresh:v2:`.
> - The access token is not only `sub`/`iat`/`exp`: since SEC-09 it also has `jti`, `iss` and `aud = assofin-web`. They stay. The refresh audience must be another value (e.g. `assofin-refresh`), which is what keeps the two tokens apart.
> - `JwtService` tolerates 30 s of clock skew. Give the refresh parser **no** skew: the same server signs and checks it, and `exp` is the session's hard end. (The Lua check `now >= abs` already refuses it; this keeps the JWT and Redis in agreement.)
> - AUTH-01's 10 s grace accepts any token rotated in the last 10 s, not only the immediate predecessor. AUTH-02 narrows it to `v = c - 1`, as the answer table says.

**Where:** `JwtService`, `JwtProperties`, `RefreshTokenService`, `RefreshTokenStore`, `RotationResult`, `RedisRefreshTokenStore`, the four Lua scripts, `AuthenticationService`, `AuthCookieService`, and the configuration.

**Problem:** AUTH-01 keeps every spent token until the end of its session, because that is how a reuse is recognized. The records expire, so it is not a leak, but storage grows with the number of refreshes: 10,000 sessions with 100 refreshes each make 1,010,000 token records. That is harmless for one small association, but this code is a reusable starter kit.

**Idea:** the refresh token becomes a signed JWT that carries its session id and a version number. If Redis says the session is at version 5 and a validly signed version 2 arrives, the signature proves that the server issued it: it is a reuse, and no old hash is needed. A forged or modified token fails the signature check, so it can't end anyone's session.

**Design decisions:**

| Topic | Decision | Why |
|---|---|---|
| Signature | HS256 in the same `JwtService`, with a separate `JWT_REFRESH_SECRET` | One application signs and verifies, so RS256 would add keys for no benefit. Reconsider if other services must verify tokens |
| Access token, JWT filter, permissions | Unchanged | A different key and audience already prevent swapping the two tokens. Permissions stay read from the database on each request |
| Cookies | Two, with the same names and attributes | One JWT in each |
| `sub` | The email, as in the access token | Users are loaded by email. The user's id is then compared with the one in Redis |
| `exp` | The fixed absolute end (7 days), copied at each rotation | With the 8 h idle limit, an older stolen token would look merely expired and its reuse would be missed. Redis enforces the idle limit |
| Precision | The absolute end is cut to whole seconds at login | JWT dates have no milliseconds, so the token and Redis would otherwise differ |
| Refresh cookie `Max-Age` | The time left in the session | Today every refresh sets a new 7 days |
| Order | The user is checked **before** the rotation | A database failure no longer consumes the token |
| User's session list | A sorted set scored by the absolute end, under a **new key name** | Expired ids can be removed. AUTH-01 uses a plain set: with the same name, old local data would cause a Redis type error that looks like an outage |
| Login with Redis down | Still works, with an access token only | Behavior kept from AUTH-01 |
| Mismatch (hash, owner, `exp`, future version) | Always 401, without ending the session | 503 means only "Redis is unavailable" |

**Redis record**, one per session: `userId`, `version`, `currentHash`, `previousHash`, `rotatedAt`, `absoluteExpiresAt`. No raw token and no email.

**Answers of `POST /auth/refresh`** (`v` = version presented, `c` = current version):

| Case | Session | Answer |
|---|---|---|
| Bad signature, wrong type, malformed or expired | Untouched, Redis is not read | 401 |
| `v = c`, current hash | Rotated to `c + 1` | 204 with two new cookies |
| `v = c - 1`, previous hash, within 10 s | Untouched | 204 **without** `Set-Cookie` |
| `v = c - 1`, previous hash, after 10 s | **Ended** (reuse) | 401 |
| `v < c - 1` | **Ended** (reuse) | 401 |
| Mismatch | Untouched | 401 |
| No session in Redis | Never recreated | 401 |
| Redis down, or result unknown | Unknown, no blind retry | 503, no new cookies |

**Accepted limits:**
- If the response to a refresh is lost, the user may have to sign in again. AUTH-01 has the same limit.
- An access token already issued keeps working until it expires, even after logout.
- A thief who refreshes before the user gets the new token. The theft is seen when the old one comes back.
- The cookie grows from 43 to roughly 400-500 characters.
- Changing `JWT_REFRESH_SECRET` ends every session, unless the old key is kept for verification.

**Prompt:**
```
Prerequisite: AUTH-01 and its corrections are committed. Check that no real session exists; if one does, stop and ask.
Back end only. Don't change the access token, JwtAuthenticationFilter, permissions, cookie names or
time limits. Don't commit.

Tokens
1. JwtProperties: add the refresh secret (env JWT_REFRESH_SECRET) and a refresh audience. Startup
   fails if the secret is missing, not Base64, under 256 bits, or equal to the access secret.
   toString() hides it. Update application.yml, .env.example (placeholder), README, test settings.
2. JwtService: generateRefreshToken and validateRefreshToken, with their own key and parser. Header
   typ rt+jwt (jjwt has no "require" for it: check it after the signature). Claims: sub (email), sid,
   version, jti, iss, aud, iat, exp. validateRefreshToken returns an immutable RefreshTokenClaims
   and accepts only HS256, all claims present, and a version from 1 to a safe maximum (Lua numbers
   are exact up to 2^53). The two keys are never tried for each other.

Redis
3. One hash per session: assofin:refresh:v2:session:<sid>, with the fields listed above. TTL = the
   smaller of the idle limit and the time left. Rotation overwrites the record; no key per rotation.
4. User list: sorted set assofin:refresh:v2:user:<id>, score = absolute end. Login removes expired
   ids and adds the new one; the key's TTL covers the latest session. Rotation doesn't touch it.
   Logout and reuse remove the id. revokeAllForUser ignores ids whose session is gone.
5. Rotation stays one Lua script that checks owner, exp, version and hash, then applies the answer
   table. RotationResult gets one reason per case, including MISMATCH.
6. Only a connection failure or a timeout becomes SessionStoreUnavailableException. A script or type
   error is a bug: it must surface as a 500, not trigger the access-only login.

Flow
7. Refresh: validate the JWT, load the user by email, check it, prepare the new tokens, rotate, and
   only then send the cookies. A user who is disabled, locked or deleted has the session ended, as
   today. If signing or the database fails, the presented token stays usable.
8. Login: absolute end cut to whole seconds; the session is stored before the cookie is sent.
9. Logout: validate the refresh token before using its sid. Any genuine token of the session is
   enough. Keep AUTH-01's 503 when Redis can't confirm.
10. Refresh cookie Max-Age = the time left.
11. Remove the opaque-token code and scripts that are no longer used.

Tests (real Redis through Testcontainers, movable clock)
12. Each row of the answer table, including both sides of the 10 s limit.
13. An access token can't refresh; a refresh token can't call the API; an expired access cookie
    doesn't block /auth/refresh.
14. A modified or forged token naming a real session leaves that session alive.
15. Version 2, older than 8 h, sent while the session is at version 5: only that session ends.
16. 100 rotations leave one session record and one entry in the user's list.
17. 16 concurrent refreshes: one winner, the others get 204 without cookies.
18. A logout during a refresh never brings the session back.
19. A login at a fraction of a second can still refresh; Max-Age shrinks; the 7 days never extend.
20. A database failure during a refresh leaves the token usable.
21. An old plain set under the AUTH-01 key doesn't disturb login.
22. The existing access-token, permission, cookie and Redis-outage tests still pass.

Documentation: rewrite the outdated parts of "refresh token explained.md". Finish with
./mvnw clean verify and report the real results.
Commit message: "feat(security): signed refresh tokens, one Redis record per session (AUTH-02)".
```

**For stage B5 (Angular):** the winner and the losing tab both get 204, and JavaScript can't see `Set-Cookie`, so the client treats them the same way. It shares one refresh between simultaneous requests, then retries the original request once. No loop, and a 503 is not a logout.

---

<a id="ops-02"></a>
### OPS-02 🟠 No CI for the front end

> **✅ DONE** (2026-12-26) · Commit `943be88` (19 files, +3157 / −2777, nearly all in `package-lock.json`). Explained in `realized tasks explanation.md`. **This completes stage B2.** Not yet run on GitHub: the first run comes with the push, and Dependabot reads its file only from `main`. **Update (2026-12-27):** it has run on every push since, green from the lock-file fix (`64cc2ca`) onwards in the runs checked. It gained jobs: end-to-end tests (TST-01 `ccbb637`), against the front end's Docker image since OPS-01 (`fd0681c`). Dependabot still waits for `main` ([step 1.7](#phase-1-7)).
>
> **Two blockers fixed first** (a CI that is red from day one teaches people to ignore it): **the test suite**, red since FE-09: the 8 broken stub specs fixed minimally (`permission-guard.spec.ts` calls the factory; the others get providers from a shared `src/testing/test-providers.ts`; `App`'s stub asserted an `<h1>` that never existed, it now checks the FE-08 `<main>`). Real tests stay with [TST-01](#tst-01) (B7). **19 known vulnerabilities** in `package-lock.json` (2 critical, 5 high): the `vite` override from "fix frontend audit" (8.3.3, itself vulnerable now) raised to 8.3.7, then `npm audit fix` without `--force` (build tools only: `@angular/build`/`cli` 22.2.4 → 22.3.2, `@ngx-env/builder` 22.0.0 → 22.1.0; the Angular runtime unchanged). Three moderate findings remain in `glob` 11 / `minimatch` 10, used only by `@ngx-env/builder` 22.1.0 (latest, requires `glob ^11`); unreachable (only `glob.sync` on its own patterns, no `AbortSignal`, no `minimatch.escape()`), so excepted in `assofin-frontend/osv-scanner.toml` with reasons and expiry 2027-03-31.
>
> | Prompt step | Result |
> |---|---|
> | 1. Node version | ✅ `.nvmrc` `22.22.3` (Angular 22's minimum, the developer's version); `engines` copies Angular's range; `setup-node` reads `.nvmrc` |
> | 2. Workflow | ✅ `.github/workflows/frontend-ci.yml`: push + PR to `main`, `contents: read`, concurrency per ref, timeouts, `ubuntu-24.04`, Actions by commit hash (`setup-node` v6.5.0 `2499707…`), `persist-credentials: false`, no secrets |
> | 3. Lint, test and build | ✅ `npm ci` → `lint` → `format:check` → `test:ci` (JUnit to `test-results/`) → `build`; `HUSKY=0` so `npm ci` doesn't install the hook |
> | 4. `NG_APP_API_BASE_URL` | ✅ Set explicitly to `""` (same origin, valid since FE-06) |
> | 5. Artifacts | ✅ `frontend-coverage-report` (unless cancelled), `frontend-test-results` on failure. **Coverage was empty** (0/0, the builder's experimental Vitest support): fixed with `coverageInclude` and reporters in `angular.json`. Now 57.4 % statements, 76.5 % branches, 52.9 % lines; no minimum yet (B7). `test-results/` added to `.gitignore` |
> | 6. Dependency scan | ✅ OSV-Scanner on `package-lock.json`, same image digest as the back end, exceptions in `assofin-frontend/osv-scanner.toml` under the same rule |
> | 7. Dependabot | ✅ npm for `/assofin-frontend`, weekly; group `angular`: `@angular/*`, `@angular-devkit/*`, `@schematics/angular`, `angular-eslint` |
> | 8. No second gitleaks | ✅ Noted in the workflow header |
> | 9. README | ✅ Root CI table: the two front-end jobs and their local commands, the front-end exceptions file; front-end README: Node version, what CI checks |
>
> **Verified:** `actionlint` v1.7.12 (by digest, with shellcheck) on both workflows: clean. **Fresh copy** of only the files git sees (no `node_modules`, no `.env`), empty npm cache: every step passes, coverage and JUnit written. **Mutations,** each reverted: type error → `build` fails (TS2322); `console.log` → `lint` fails (`no-console`); wrong expectation → `test:ci` fails (1 failed, 37 passed); `lodash@4.17.20` added → scan fails (4 vulnerabilities). Bundle: budget warning, 527 kB of 500 kB.

**Where:** `.github/workflows/frontend-ci.yml` (new), `.github/dependabot.yml`, `assofin-frontend/package.json`.
**Problem:** the back end is checked on every push, the front end is not. [FE-09](#fe-09) shows the cost: the front end stopped compiling and nobody noticed, because nothing builds it automatically. A CI job can't be added today, because a check that is always red teaches people to ignore CI. `package.json` has no `lint` script yet ([FE-08](#fe-08)), and the Node version is not declared anywhere (no `engines`, no `.nvmrc`), so a build can use a different Node than a developer does.

**Prompt:**
```
Prerequisites: FE-09 (the app compiles), FE-08 (ESLint and a lint script).
Follow the conventions of .github/workflows/backend-ci.yml.

1. Declare the Node version in assofin-frontend/.nvmrc and use it through setup-node's
   node-version-file, so CI and developers run the same version.
2. .github/workflows/frontend-ci.yml, triggered by push and by pull_request to main:
   permissions contents: read, concurrency per ref, timeout-minutes, ubuntu-24.04, Actions pinned
   to a full commit hash, checkout with persist-credentials: false. No secrets.
3. Job "Lint, test and build", in assofin-frontend: npm ci (never npm install, so package-lock.json
   is honored), npm run lint, npm test in headless single-run mode, npm run build.
4. Provide NG_APP_API_BASE_URL explicitly with a placeholder: .env is not in the repository.
5. Keep the coverage report as an artifact, and the test output of a failed run.
6. Job "Scan dependencies": OSV-Scanner on assofin-frontend/package-lock.json, with the same image
   digest and the same exception rule (reason and expiry date) as the back end.
7. .github/dependabot.yml: add the npm ecosystem for /assofin-frontend, weekly, and group the
   @angular/* updates, because they must move together.
8. gitleaks already scans the whole repository in backend-ci.yml. Don't add a second scan.
9. README: add the front-end job to the "Continuous integration" table.

Verify: actionlint; every command in a fresh clone with an empty npm cache and no .env; then prove
that a type error, a lint error, a failing test and a vulnerable package each fail the job.
```

---

<a id="ops-03"></a>
### OPS-03 🟠 No CD for the back end

> **⬜ OPEN** · New (2026-11-08). Stage D. It needs a target server, which doesn't exist yet.

**Where:** `.github/workflows/backend-cd.yml` (new), `docs/deployment.md` (new), GitHub Environments.
**Problem:** CI answers "is this change good?", but nothing answers "how does it reach a server?". Without a defined pipeline a release depends on one person's machine and memory: nothing records which version runs where, a failed release has no rehearsed way back, and production secrets end up on laptops. For a financial application, that is not acceptable. This is **Continuous Delivery**: every release is prepared automatically, and a person approves production.

**Prerequisites and why:**
- [OPS-01](#ops-01) steps 1, 2 and 4: an image to ship, a readiness probe to wait for, and graceful shutdown so a restart doesn't cut requests.
- [PER-01](#per-01): Flyway with `ddl-auto: validate`. Deploying with `ddl-auto: update` lets the application change a production schema with no review and no way back.
- [step 1.7](#phase-1-7): CD starts from `main`.
- **A decision:** the target platform (a VPS with Compose, Kubernetes, a managed container service). Record it in an ADR first, because step 6 depends on it.

**Prompt:**
```
Add continuous delivery for the back end. The target platform is recorded in docs/adr first.

Pipeline
1. .github/workflows/backend-cd.yml starts only when Backend CI succeeded on main (workflow_run),
   so code that failed CI can never be released. Follow the conventions of backend-ci.yml: Actions
   pinned to a commit hash, read-only by default, and extra permissions (packages: write) only on
   the job that needs them. Do not use cancel-in-progress: a deployment must not be cut halfway.
2. Build once. Build the image from the Dockerfile one time, tag it with the commit SHA (never
   latest as the deployed reference), push it to GitHub Container Registry, and deploy that same
   digest to every environment. Never rebuild for production.
3. Before publishing: scan the image with Trivy and fail on HIGH or CRITICAL, attach the SBOM, and
   generate a build provenance attestation.

Environments and secrets
4. GitHub Environments staging and production. Production requires a reviewer's approval, so a
   person decides what reaches it.
5. Secrets live only in the Environments or a secret manager, and reach the app as real environment
   variables: exactly the README table, with SPRING_PROFILES_ACTIVE=prod. Prefer OIDC to long-lived
   cloud credentials. No .env on any server.

Deployment
6. Deploy to staging automatically, wait for /actuator/health/readiness, and run a smoke test (the
   health endpoint and an anonymous request answered 401). Then wait for approval and do the same
   on production.
7. HTTPS is mandatory: TLS ends at the reverse proxy, and server.forward-headers-strategy is set.
   The __Host-access_token cookie is Secure, so login silently fails without it.
8. Database: take a backup before a production migration. Migrations are expand-then-contract, so
   the previous version still runs against the new schema and a rollback stays possible.
9. If readiness or the smoke test fails, redeploy the previous digest automatically and fail the
   run. Record which digest runs in each environment.

Documentation
10. docs/deployment.md: the pipeline, how to approve, how to roll back by hand, how to rotate a
    secret, and what to do after a failed migration.

Verify: actionlint; run the pipeline against staging; prove that failed CI starts no release, that
production waits for approval, that a broken image rolls back by itself, and that both environments
run the identical digest.
```

---

<a id="ops-04"></a>
### OPS-04 🟠 No CD for the front end

> **⬜ OPEN** · New (2026-11-08). Stage D, after [OPS-03](#ops-03).

**Where:** `.github/workflows/frontend-cd.yml` (new), `assofin-frontend/src/app/core/config/app.config.ts`, `docs/deployment.md`.
**Problem:** the front end has no delivery path either, and it adds one trap: `app.config.ts` reads `import.meta.env.NG_APP_API_BASE_URL`, so the API address is **fixed at build time**. One image can't be promoted from staging to production, which breaks "build once": production would run a build that was never tested. The order matters too: the back end comes first, because the front end calls its API.

**Prerequisites and why:**
- [OPS-02](#ops-02): nothing is released without passing front-end CI.
- [OPS-03](#ops-03): the same pipeline, environments and approvals, reused rather than designed twice.
- [OPS-01](#ops-01) step 1: the nginx image, with `/api` proxied to the back end so the app is same-origin.
- [FE-06](#fe-06): the API URL handling, and [SEC-07](#sec-07), so CSRF works in the same-origin setup.

**Prompt:**
```
Prerequisites: OPS-02, OPS-03, OPS-01 step 1 (frontend image), FE-06, SEC-07.
Add continuous delivery for the front end, reusing the structure of backend-cd.yml.

Build once
1. Remove the build-time API address: the app calls the relative path /api/v1, and nginx proxies it
   to the back end. The same image then runs in every environment, and CORS is not needed in
   production. Remove NG_APP_API_BASE_URL if nothing else needs it.
2. .github/workflows/frontend-cd.yml starts only when the front-end CI succeeded on main. Build the
   image once, tag it with the commit SHA, scan it with Trivy, attach the SBOM and the provenance
   attestation, push it to GitHub Container Registry, and promote the same digest.

Serving
3. nginx: SPA fallback to index.html; Cache-Control no-cache on index.html and immutable on the
   hashed assets, so a release reaches users at once; gzip or brotli; security headers
   (Content-Security-Policy without unsafe-inline for scripts, HSTS, X-Content-Type-Options,
   Referrer-Policy, frame-ancestors 'none'). Run as a non-root user.

Release
4. Same GitHub Environments and approval as OPS-03. Deploy after the back end when both change.
5. API compatibility: the back end stays backward compatible with the previous front end during a
   release, because browsers keep the old app open. A breaking change needs a new API version
   (see the versioning decision in CFG-04).
6. After deploying, run a browser smoke test (Playwright): the page loads, login works through the
   proxy, the __Host- cookie is set, logout works, and the console has no CSP violation.
7. If the smoke test fails, redeploy the previous digest automatically.
8. Add the front end to docs/deployment.md.

Verify: actionlint; run the pipeline against staging; prove that the staging and production digests
are identical, that a hashed asset is cached while index.html is revalidated, and that a broken
release rolls back by itself.
```

---

## 7. Corrected order of work

> **🗑️ SUPERSEDED** by [section 8](#8-current-plan-back-end-first-feature-freeze). Kept for reference.

> This replaces the order in [section 5](#5-suggested-order-of-work), which stays above for reference. The detailed, class-by-class version is in `bioler plate issues back-end and front-end.md`.

0. **Repair and finish Phase 1:** [FE-09](#fe-09) → [SEC-05](#sec-05) → [step 1.6](#phase-1-6) → [step 1.7](#phase-1-7) (PR to `main`).
1. **Engineering foundation:** [CFG-05](#cfg-05), [CFG-02](#cfg-02), [CFG-01](#cfg-01), [CFG-03](#cfg-03), [FE-02](#fe-02), [FE-08](#fe-08), CI from [OPS-01](#ops-01), [ARC-02](#arc-02).
2. **Persistence:** [PER-02](#per-02), [PER-01](#per-01), [BUG-01](#bug-01), [ARC-04](#arc-04), [PER-04](#per-04).
3. **Error contract:** [BUG-11](#bug-11), [ERR-01](#err-01).
4. **Authorization model:** [ARC-01](#arc-01), [BUG-03](#bug-03), [BUG-09](#bug-09), [BUG-10](#bug-10), [PER-03](#per-03).
5. **Authentication hardening:** [BUG-04](#bug-04), [BUG-05](#bug-05), [SEC-09](#sec-09), [AUTH-01](#auth-01), [SEC-06](#sec-06), [SEC-07](#sec-07), [SEC-08](#sec-08).
6. **Frontend foundation:** [FE-06](#fe-06), [FE-03](#fe-03), [FE-05](#fe-05), [FE-01](#fe-01), [FE-04](#fe-04), [FE-07](#fe-07).
7. **Observability and delivery:** [LOG-01](#log-01), the rest of [OPS-01](#ops-01), [TST-01](#tst-01), [HYG-01](#hyg-01), [CFG-04](#cfg-04).
8. **Only if email returns:** [BUG-06](#bug-06). Permanently closed: [BUG-07](#bug-07), [ARC-03](#arc-03).

---

## 8. Current plan: back end first, feature freeze

> **Decision (2026-11-05).** Close the core system issues before adding anything new. The order is back end, then front end, and Phase 1 is finished last. This replaces sections 5 and 7.

**Feature freeze:** no new domains, endpoints or pages until [the readiness gate](#readiness-gate) is passed. Work means fixing or hardening what exists.

### Stage A: back end core

| Step | Goal | Issues |
|---|---|---|
| A1 | Reproducible build and configuration | [CFG-05](#cfg-05), [CFG-02](#cfg-02), [CFG-01](#cfg-01), [CFG-03](#cfg-03), [CFG-04](#cfg-04), CI for the back end from [OPS-01](#ops-01) |
| A2 | Clean structure before moving more code | [HYG-01](#hyg-01) (back end), [ARC-02](#arc-02) |
| A3 | Trustworthy persistence | ~~[PER-02](#per-02)~~ ✅, ~~the [BUG-01](#bug-01) improvements~~ ✅, ~~[ARC-04](#arc-04)~~ ✅, ~~[PER-01](#per-01)~~ ✅, ~~[PER-04](#per-04)~~ ✅. **Done 2026-12-23.** Reordered 2026-12-15: the BUG-01 improvements and ARC-04 change the schema, so Flyway (PER-01) comes after them and its first migration captures the final schema |
| A4 | One error contract | ~~[BUG-11](#bug-11)~~ ✅, ~~[ERR-01](#err-01)~~ ✅. **Done 2026-12-23** |
| A5 | Extensible authorization | ~~[ARC-01](#arc-01)~~ ✅, ~~[BUG-09](#bug-09)~~ ✅, ~~[BUG-10](#bug-10)~~ ✅, ~~[PER-03](#per-03)~~ ✅. **Done 2026-12-24** |
| A6 | Hardened authentication | ~~[BUG-04](#bug-04)~~ ✅, ~~[BUG-05](#bug-05)~~ ✅, ~~[SEC-09](#sec-09)~~ ✅, ~~[AUTH-01](#auth-01)~~ ✅ (back end), ~~[AUTH-02](#auth-02)~~ ✅, ~~[SEC-08](#sec-08)~~ ✅, ~~[SEC-06](#sec-06)~~ ✅. **Done 2026-12-26** |
| A7 | Observable and deployable | ~~[LOG-01](#log-01)~~ ✅ (back end, finishes the back end of [SEC-02](#sec-02)), ~~the rest of [OPS-01](#ops-01)~~ ✅ (back end), ~~[TST-01](#tst-01)~~ ✅ (back end). **Stage A7 complete (2026-12-26): the back-end plan is done** |

**Stage A is done when** `./mvnw verify` passes in CI, with architecture rules and a coverage threshold enforced.

### Stage B: front end core

| Step | Goal | Issues |
|---|---|---|
| B1 | **It compiles** | ~~[FE-09](#fe-09)~~ ✅. **Stage B1 complete (2026-12-26)** |
| B2 | Strict tooling and same-origin dev | ~~[FE-02](#fe-02)~~ ✅, ~~[FE-08](#fe-08)~~ ✅, ~~[FE-06](#fe-06)~~ ✅, ~~CI for the front end ([OPS-02](#ops-02))~~ ✅. **Stage B2 complete (2026-12-26)** |
| B3 | CSRF, now that the proxy exists | ~~[SEC-07](#sec-07)~~ ✅. **Stage B3 complete (2026-12-26)** |
| B4 | Error and API contract | ~~[FE-03](#fe-03)~~ ✅, ~~[FE-05](#fe-05)~~ ✅. **Stage B4 complete (2026-12-27)** |
| B5 | Authentication state | ~~[FE-01](#fe-01)~~ ✅, ~~[AUTH-01](#auth-01) (silent refresh)~~ ✅, ~~[FE-04](#fe-04)~~ ✅. **Stage B5 complete (2026-12-27)** |
| B6 | Application shell | ~~[FE-07](#fe-07)~~ ✅, ~~[LOG-01](#log-01) (front end, removes the last `console.*` calls from [SEC-02](#sec-02))~~ ✅. **Stage B6 complete (2026-12-27)** |
| B7 | Tested | ~~[TST-01](#tst-01) (front end)~~ ✅, ~~the front-end image from [OPS-01](#ops-01)~~ ✅. **Stage B7 complete (2026-12-27)** |

**Stage B is done when** `npm run lint`, `npm test` and `npm run build` pass in CI, and a user can log in, stay logged in and log out in a real browser.

**Stage B complete (2026-12-27).** Lint, the unit tests with their coverage gate and the build pass in CI, and the end-to-end tests sign in, reload and sign out in Chromium against the real back end: on CI since TST-01 (`ccbb637`, 6 passed), against the front end's Docker image since OPS-01 (`fd0681c`, passed locally; that commit's CI run not checked here). Next: stage C.

### Stage C: finish Phase 1

| Step | Goal | Issues |
|---|---|---|
| C1 | Create accounts, built on the final architecture | ~~[step 1.6](#phase-1-6)~~ ✅ (`a98f89e`). **Stage C1 complete (2026-12-27)** |
| C2 | Merge to `main` | ~~[step 1.7](#phase-1-7)~~ ✅: verified 2026-12-27 (`b223d1f`), the pull request still to open and merge. **Update:** PR #6 merged as `4283ffe`, CI green on `main`. **Stage C2 complete (2026-12-27)** |

**Stage C complete (2026-12-27), and with it Phase 1:** accounts are created by an administrator (`a98f89e`), Phase 1 was checked on the production image, and the branch is in `main` (`4283ffe`). The plan's back end, front end and Phase 1 are done; stage D is next.

### Stage D: delivery

Added 2026-11-08. CD starts from `main`, so it comes after C2. It waits for a real target server: choose the platform first and record it in an ADR.

| Step | Goal | Issues |
|---|---|---|
| D1 | Deliver the back end | [OPS-03](#ops-03). First, because the front end calls its API |
| D2 | Deliver the front end | [OPS-04](#ops-04), reusing the pipeline from D1 |

**Stage D is done when** a change merged to `main` reaches staging by itself, production only after a person approves it, and a broken release rolls back by itself.

Stage D is not part of the readiness gate below: the gate is about whether the code base is ready for new features, and delivery depends on having a server.

<a id="readiness-gate"></a>
### Readiness gate: ready for new domains and features

Open a new domain or feature only when all of these are true:

- [ ] Every issue in stages A, B and C is ✅ DONE, 🗑️ OBSOLETE or ⏸️ DEFERRED.
- [ ] A new back-end domain needs only its own package: entity, migration, permissions, API.
- [ ] A new front-end feature needs only its own lazy-loaded folder, a route and a permission.
- [ ] Every error uses one documented format.
- [ ] CI blocks a merge on failing tests, lint, architecture rules or coverage.
- [ ] `docs/adding-a-feature.md` explains both steps.

### What changes because of this order

| Consequence | What to do |
|---|---|
| **FE-09 can't wait until the very end.** Every stage B issue needs a compiling app. | It opens stage B, not stage C. |
| **[LOG-01](#log-01) and [TST-01](#tst-01) expect `POST /users`**, which won't exist yet. | Create test users through `UserRepository`. Add the `USER_CREATED` audit event in step C1. **TST-01:** the journey test uses the bootstrap administrator; the "new user signs in" step waits for that endpoint. **Update (C1, `a98f89e`):** `USER_CREATED` came with LOG-01 already; the journey's new step and `LoggingFlowTest` now create their member through `POST /users`. |
| **The Role and error API will change during stage A** (`/roles`, `role:read`, `ProblemDetail`) while the UI can't be run. | Expected. Stages B4 and B5 align the front end in one pass. |
| **[AUTH-01](#auth-01) spans both stages.** | ✅ Silent refresh works since `70bb605`: 15 minutes can now be used everywhere. Before it: keep the access token lifetime long until silent refresh works in B5. Then set 15 minutes. `.env.example` already says `15m`: until B5, set a longer `JWT_EXPIRATION` in your own `.env` if signing in again every 15 minutes is a problem. |
| **[AUTH-02](#auth-02) rewrites part of AUTH-01.** | Two separate commits: AUTH-01 first, so there is a working version to compare with and return to. |
| **[SEC-07](#sec-07) moves to the front-end stage.** | It needs the dev proxy from [FE-06](#fe-06) to be tested end to end. |
| **Only the bootstrap admin exists until C1.** | No impact while the feature freeze holds. **Update:** C1 is done; the admin creates the other accounts through the API. |
| **`main` receives nothing until C2**, so this branch keeps growing and the final PR will be very large. | Push often. Keep one commit per issue, so the PR can be reviewed commit by commit. |

### Not part of the core plan

These stay out until the gate is passed: [BUG-06](#bug-06) (mail) and `GET/PATCH /users`, deactivation, password reset, and the user and role administration pages from milestones M6 and M8 of `bioler plate issues back-end and front-end.md`.

> **Note:** that roadmap file still shows the previous milestone order. This section takes priority.

---

<a id="decision-tokens"></a>
## 9. Decision record: access and refresh tokens

> **Decided 2026-12-25**, after comparing the AUTH-01 code with several proposals. Applies to [AUTH-01](#auth-01) and [AUTH-02](#auth-02).

**Context.** AUTH-01 works: a short access JWT, and a random refresh token replaced at each use. To recognize a reuse, it keeps every spent token in Redis until the session ends. These records expire, but their number grows with each refresh. This code is meant to be a reusable starter kit, so storage should not depend on the number of refreshes.

**Decision.**
1. **The access token doesn't change:** HS256, about 15 minutes, identity only. The user and permissions are still read from the database on each request.
2. **The refresh token becomes a signed JWT** with a session id and a version, using the same `JwtService` and its own secret.
3. **Redis keeps one record per session** instead of one per refresh.
4. **What AUTH-01 already protects stays:** single use, reuse ends the session, 10 s of tolerance for two tabs, 8 h idle and 7 days maximum, two separate cookies, and login without a refresh token when Redis is down.
5. **Two steps, separate commits:** finish AUTH-01, then AUTH-02.

**Options compared.**

| Option | Result | Reason |
|---|---|---|
| Keep the random token and its history | ➖ Kept for AUTH-01 only | Safe and simple, but storage grows with each refresh |
| Random token with a session id, only two hashes kept | ❌ Rejected | Anyone who learned a session id could end that session with an invented token |
| **Signed token with a version, one record per session** | ✅ **Chosen (AUTH-02)** | Constant storage per session, and the signature proves that an old token is genuine |
| RS256 with two key pairs | ❌ Not now | Useful only when other services verify the tokens. Reconsider with microservices |
| Permissions inside the access token | ❌ Rejected | A removed permission would keep working until the token expires |
| No tolerance for two tabs | ❌ Rejected | Two tabs refreshing together could sign the user out |
| Sessions of 7 days idle, 30 days maximum | ❌ Rejected | Too long for a financial application |
| Redis check on every request, for an immediate logout | ❌ Not now | A Redis outage would block every user. Accepted limit: a copied access token works until it expires |

**Moved to AUTH-02 on purpose:** checking the user before the rotation. With the random token it would cost an extra Redis read; the signed token already carries the email.

**Still separate:** [SEC-07](#sec-07) (CSRF), [SEC-06](#sec-06) (rate limiting) and silent refresh in Angular (stage B5).
