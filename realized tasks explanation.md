# Realized tasks: explanations

This file explains what was done for each completed task, and why. The issue list and fix prompts are in `issues and resolve prompts-correction.md`. Tasks are listed in the order they were done.

| Task | Stage | Commit | Status |
|---|---|---|---|
| [CFG-04](#cfg-04-hard-coded-values-from-another-project-and-placeholders) | A1 | `10a38c5`, closed on paper in `09736d5` | ✅ DONE |
| [HYG-01](#hyg-01-code-hygiene-back-end) | A2 | `6e699df` | 🟡 PARTIAL (back end done); ✅ DONE since 2026-12-27, front end by later issues ([alignment](#aligning-the-review-file-with-the-commits)) |
| [ARC-02](#arc-02-package-layout-and-architecture-tests) | A2 | `47b3f2e` | ✅ DONE |
| [HYG-01, part 2](#hyg-01-part-2-spotless-formatting-and-line-endings) | A2 | `6d4f8de`, `b61269c` | ✅ back end done; front end in stage B6 (done by FE-01, FE-07, FE-08 and LOG-01: [alignment](#aligning-the-review-file-with-the-commits)) |
| [PER-02](#per-02-entity-modelling) | A3 | `166271b` | ✅ DONE |
| [BUG-01 improvements](#bug-01-improvements-auditableentity-instant-times-and-authors) | A3 | `bbbeda6` | ✅ DONE |
| [ARC-04](#arc-04-user-entity-cleanup-email-and-password-policy) | A3 | `bed3daf` | ✅ DONE |
| [PER-01](#per-01-flyway-owns-the-schema) | A3 | `f79c327` | ✅ DONE |
| [PER-04](#per-04-transaction-boundaries) | A3 | `c4abc23` | ✅ DONE |
| [BUG-11](#bug-11-business-failures-as-domain-exceptions) | A4 | `157a6d5` | ✅ DONE |
| [ERR-01](#err-01-one-error-format-rfc-9457-problem-details) | A4 | `ae36534` | ✅ DONE |
| [ARC-01](#arc-01-self-registering-permissions-one-format) | A5 | `327c94b` | ✅ DONE |
| [BUG-09](#bug-09-get-roles-works-without-parameters) | A5 | `065ac4d` | ✅ DONE |
| [BUG-10](#bug-10-role-management-patch-delete-and-protected-system-roles) | A5 | `4b16225` | ✅ DONE |
| [PER-03](#per-03-constant-query-count-for-get-roles) | A5 | `10a1468` | ✅ DONE |
| [BUG-04](#bug-04-a-security-principal-separate-from-the-jpa-entity) | A6 | `f62446b` | ✅ DONE |
| [BUG-05](#bug-05-users-me-returns-plain-values) | A6 | `14c65e1` | ✅ DONE |
| [SEC-09](#sec-09-jwt-hardening) | A6 | `01d61bd` | ✅ DONE |
| [AUTH-01](#auth-01-refresh-tokens-with-rotation-in-redis) | A6 | `db3bf4e`, `6662806` | ✅ DONE (back end) |
| [AUTH-02](#auth-02-signed-versioned-refresh-tokens-one-redis-record-per-session) | A6 | `bd28e2b` | ✅ DONE |
| [SEC-08](#sec-08-secret-related-logging-and-exposure) | A6 | checked, compose comment | ✅ DONE |
| [SEC-06](#sec-06-login-and-refresh-limits) | A6 | `25bb7ab` | ✅ DONE |
| [LOG-01](#log-01-request-id-audit-trail-and-json-logs) | A7 | `1687c1b` | ✅ DONE (back end) |
| [OPS-01](#ops-01-docker-image-actuator-and-graceful-shutdown) | A7 | `89b6016`, `fb3174a` | ✅ DONE (back end); front end below |
| [TST-01](#tst-01-end-to-end-journey-and-a-coverage-minimum) | A7 | `cb61425` | ✅ DONE (back end) |
| [FE-09](#fe-09-the-front-end-compiles-again) | B1 | `4eb0b1b` | ✅ DONE |
| [FE-02](#fe-02-strict-typescript-and-template-checking) | B2 | `0e3452a` | ✅ DONE |
| [FE-08](#fe-08-front-end-tooling-readme-and-accessibility-basics) | B2 | `52c543b` | ✅ DONE |
| [FE-06](#fe-06-apiservice-interceptors-and-a-single-origin-in-development) | B2 | `7e563b3` | ✅ DONE |
| [OPS-02](#ops-02-front-end-ci) | B2 | `943be88` | ✅ DONE |
| [SEC-07](#sec-07-csrf-protection-for-the-cookie-based-sign-in) | B3 | `0ec3be7` | ✅ DONE |
| [FE-03](#fe-03-one-error-shape-one-place-one-message) | B4 | `da60ed9` | ✅ DONE |
| [FE-05](#fe-05-a-committed-api-contract-and-types-generated-from-it) | B4 | `225d4fe`, `d380204` | ✅ DONE |
| [FE-01](#fe-01-no-more-login-loop-one-session-state) | B5 | `929696b` | ✅ DONE |
| [AUTH-01 front end](#auth-01-front-end-silent-session-refresh) | B5 | `70bb605` | ✅ DONE |
| [FE-04](#fe-04-guards-that-work-and-bring-you-back) | B5 | `8266daa` | ✅ DONE |
| [FE-07](#fe-07-three-languages-the-signed-in-shell-page-titles) | B6 | `05ccb50`, `61142d2` | ✅ DONE |
| [LOG-01 front end](#log-01-front-end-one-logger-request-ids-no-console) | B6 | `5d44610` | ✅ DONE |
| [TST-01 front end](#tst-01-front-end-real-tests-a-coverage-gate-and-a-browser) | B7 | `ccbb637` | ✅ DONE |
| [OPS-01 front end](#ops-01-front-end-the-front-ends-docker-image) | B7 | `fd0681c` | ✅ DONE |
| [Aligning the review file](#aligning-the-review-file-with-the-commits) | — | (docs) | SEC-02 and HYG-01 closed, stale notes updated |
| [Step 1.6](#step-16-the-administrator-creates-accounts) | C1 | `a98f89e` | ✅ DONE |
| [Step 1.7](#step-17-phase-1-checked-on-the-real-application) | C2 | `b223d1f`, merged as `4283ffe` (PR #6) | 🟡 verified; pull request to open. ✅ DONE since the merge |

With HYG-01 part 2, **stage A2 is complete**. With PER-04, **stage A3 (persistence) is complete** (2026-12-23). Its order was changed on 2026-12-15 to: PER-02 ✅ → BUG-01 improvements ✅ → ARC-04 ✅ → PER-01 (Flyway) ✅ → PER-04 ✅. With ERR-01, **stage A4 (one error contract) is complete** (2026-12-23): BUG-11 ✅ → ERR-01 ✅. With PER-03, **stage A5 (extensible authorization) is complete** (2026-12-24): ARC-01 ✅ → BUG-09 ✅ → BUG-10 ✅ → PER-03 ✅. Stage A6 (hardened authentication) has started (2026-12-24): BUG-04 ✅ → BUG-05 ✅ → SEC-09 ✅ → AUTH-01 ✅ (back end) → AUTH-02 ✅ → SEC-08 ✅ → SEC-06 ✅. **Stage A6 is complete** (2026-12-26). Stage A7: LOG-01 ✅ (back end) → OPS-01 ✅ (back end) → TST-01 ✅ (back end). **Stage A7 is complete, and with it the back-end plan** (2026-12-26); Front end: **stage B1 is complete** with FE-09 (2026-12-26); stage B2: FE-02 ✅ → FE-08 ✅ → FE-06 ✅ → OPS-02 ✅. **Stage B2 is complete** (2026-12-26). **Stage B3 is complete** with SEC-07 (2026-12-26). Stage B4: FE-03 ✅ → FE-05 ✅. **Stage B4 is complete** (2026-12-27). Stage B5: FE-01 ✅ → AUTH-01 (silent refresh) ✅ → FE-04 ✅. **Stage B5 is complete** (2026-12-27). Stage B6: FE-07 ✅ → LOG-01 (front end) ✅. **Stage B6 is complete** (2026-12-27), and LOG-01 with it. Stage B7: TST-01 (front end) ✅ → the front-end image (OPS-01). With TST-01's front end, **TST-01 is done**. Then the front-end image (OPS-01) ✅: **stage B7, and with it stage B, is complete** (2026-12-27). Next: stage C, creating accounts (step 1.6). Step 1.6 ✅: **stage C1 is complete** (2026-12-27). Next: C2, verifying Phase 1 and opening its pull request to `main` (step 1.7). Step 1.7 🟡: Phase 1 is verified on the real application (2026-12-27); the pull request is still to open and merge. Then PR #6 merged into `main` ✅: **stage C, and with it Phase 1, is complete** (2026-12-27). Next: stage D, delivery (OPS-03). The reason is in the [PER-02 section](#what-comes-next-and-why-the-order-changed).

---

## CFG-04: Hard-coded values from another project and placeholders

> Stage A1 of the back-end plan (section 8). Code fixed in `10a38c5` (2026-11-08). Re-checked and closed on paper on 2026-12-13 (`09736d5`).

### The problem

A boilerplate gets copied into every new project, so anything left in it ends up in all of them. This one still had values copied from another project, plus fake placeholders:

| Value | Where | Why it was a problem |
|---|---|---|
| Email sender `contacts@avaodessey.com` | `MailService` | A domain from another project. Mail servers check that the sender owns its domain (SPF and DKIM), so these emails would be rejected or flagged as phishing |
| "Avalon Odyssey account activation" subject | `AuthenticationService` | Another project's name, shown to real users |
| CORS origin `https://your-production-domain.com` | `application.yml` | A fake site in the list of websites allowed to call the API |
| `Authorization` header allowed and exposed by CORS | `CorsProperties` | Access nothing needs: the login token travels only in an HttpOnly cookie |
| Context path `/api/v1/` | `application.yml` | A trailing slash, which Spring silently dropped |

### What was done

| Item | How it was resolved |
|---|---|
| Email sender | A validated `MailProperties` record (`application.mail.from`, env `MAIL_FROM`). It's required and must be an email address, so startup stops if it's missing or malformed, instead of failing at the first email |
| "Avalon Odyssey" | Already gone: it was removed with self-registration in Phase 1 |
| Fake CORS domain | Already gone: CFG-01 (`104930f`) made origins come only from `CORS_ALLOWED_ORIGINS`, with no default and no wildcards |
| `Authorization` in CORS | Removed from the allowed and the exposed headers. Exposed headers stay empty until LOG-01 adds `X-Request-Id` |
| Context path | Now `/api/v1`. No URL changed, because Spring had already dropped the slash at runtime |

**Tests added:** `MailPropertiesTest` (a missing or malformed sender stops startup), `MailServiceTest` (every email uses the configured sender), `CorsPolicyTest` (a preflight request for `Content-Type` is allowed, one for `Authorization` is refused, and no headers are exposed). `ProductionProfileStartupTest` also sets `MAIL_FROM`.

### Decisions

- **The API version stays in the context path (`/api/v1`)** while there's only one version. Moving it into the controllers keeps every URL the same, so it can be done when a second version is needed.
- **The rest of the email work moved to BUG-06:** subjects and the app name as settings, the email wording (it said "activation code" but sent a link), a plain-text part, the multipart mode, and `FRONTEND_BASE_URL` for links in emails. Nothing sends email today, because self-registration was removed. Building these now would mean:
  - working on an email nobody receives, during a feature freeze;
  - writing wording for the activation email, a flow that no longer exists, when the next email (an invitation or a password reset) needs its own template;
  - making every environment set a required `FRONTEND_BASE_URL` that does nothing.

### Closing it on paper (2026-12-13)

The review file still had an old correction line saying "still open: `MailService.FROM`, the CORS placeholder domain, and the `/api/v1/` trailing slash". It was written before `10a38c5`, so it made CFG-04 look unfinished. A note was added under it saying it's out of date. The file never deletes lines, so the old line stays.

A search of the code (outside the `.md` files) confirmed that none of the old values are left: `avaodessey`, "Avalon Odyssey", `your-production-domain`, `/api/v1/`, and `Authorization` in the exposed headers. The missing `confirm-email` template was already listed in BUG-06 step 6.

---

## HYG-01: Code hygiene (back end)

> Stage A2 of the back-end plan (section 8). Back end done in `6e699df` (2026-12-13). Full build: 105 tests pass. Still open: the front-end items (stage B6). Running Spotless in the build was done later, see [HYG-01, part 2](#hyg-01-part-2-spotless-formatting-and-line-endings).

### The problem

Dead code, comments that are wrong, and small inconsistencies. None of it breaks the app, but it misleads anyone who copies the boilerplate: they have to guess what's real and what's leftover. Dead code can also come back to life by accident, as the LDAP block below shows.

### Why it came before ARC-02

ARC-02 moves files between packages. It's easier to move code once the dead parts are gone, and the moves' diff then shows only moves.

### What was done

| Change | Where | Why |
|---|---|---|
| **Login returns 200 instead of 202** | `AuthenticationController` | 202 Accepted means "received, will be processed later". Login is finished when the response is sent, so 200 OK is correct. The status was also set twice: by `@ResponseStatus(ACCEPTED)` and by `ResponseEntity.status(ACCEPTED)`. Now it's set once |
| Deleted the commented-out LDAP login block | `AuthenticationController` | It contained `System.out.println(...getPassword())`. If someone uncommented it, passwords would be printed to the logs. It also had a nested `/*` comment, which is fragile. Git history keeps the old code |
| Deleted the commented old "token in the body" login | `AuthenticationController` | The JWT now travels only in the HttpOnly cookie. The old version is in Git history |
| Explicit imports instead of `org.springframework.web.bind.annotation.*` | `AuthenticationController` | Shows exactly what the class uses |
| `assert user != null` became a real check | `AuthenticationService` | Java skips `assert` unless the JVM is started with `-ea`, so this check never ran. It's now an `instanceof` check that throws if the login returns an unexpected user type |
| Deleted the commented `GET /users/{id}` and the "Endpoint 1/2" comments | `UserController` | Dead code. Admin user reading comes with the user administration work after the readiness gate |
| Removed `findByUsernameIgnoreCase` | `UserRepository` | Nothing called it |
| Removed `setHideUserNotFoundExceptions(false)` (commented out) | `SecurityBeansConfig` | Turning it on would reveal whether an email has an account (account enumeration). It shouldn't sit there as a suggestion |
| Removed the commented `authenticationProvider` lines | `SecurityConfig` | The authentication manager is built in `SecurityBeansConfig`; the comment now says so |
| Fixed the CORS comment that still mentioned `Authorization` | `SecurityConfig` | Out of date since CFG-04 |
| Rewrote unclear comments | `User`, `SecurityBeansConfig` | They now say why, not what |
| The vague TODO became `TODO(BUG-06)`; removed the commented `activationCode` parameter | `MailService` | A TODO should point to the issue that resolves it |
| Login tests expect 200 | `BootstrapInitializersTest`, `AuthCookieFlowTest` | Follows the status change |

### Kept on purpose

| Item | Why it stays | Handled by |
|---|---|---|
| The `exceptionDec` typo | It's a field name in the JSON error response, so renaming it changes the API | ERR-01, which replaces the whole error format |
| LDAP fields on `User` (`username`, `domainName`) | Removing them changes the entity and the database | ARC-04 |
| `UserService.saveUser` | It's rewritten when `POST /users` is built | Step 1.6 (stage C1) |
| `activate_account.html` | Deleting it leaves `templates/` empty, and Thymeleaf then logs a warning at every startup. A cleanup shouldn't add warnings | BUG-06 |
| `TODO(BUG-11/ERR-01)` and `TODO(LOG-01)` | They're correct and point to planned work | Those issues |
| Running Spotless in the build | It reformats every file, so it needs its own commit to keep this diff readable | Done in [HYG-01, part 2](#hyg-01-part-2-spotless-formatting-and-line-endings) |

### Build notes

- **Java version:** `mvnw` picks up JDK 17 on this machine, but the project requires Java 21. The build was run with the Java 21 bundled with WebStorm: `JAVA_HOME="C:\Program Files\JetBrains\WebStorm 2025.3\jbr"`.
- **Stale classes:** the first build failed because `target/classes` still held an old copy of `PermissionInitializer` from before it moved. Use `./mvnw clean verify`.
- **Docker:** 58 of the tests use Testcontainers and need Docker Desktop running.

---

## ARC-02: Package layout and architecture tests

> Stage A2 of the back-end plan (section 8). Done in `47b3f2e` (2026-12-13), on branch `admin-bootstrap-user-provisioning`. Full build: 114 tests pass (105 earlier + 9 architecture rules).

ARC-02 is about making the code's structure say what each part does, and making that structure checked automatically.

### 1. The package moves

#### Why a layout matters in a boilerplate

Every new project starts by copying this code. If the packages are vague, each project ends up putting new code wherever seems close. After a few months nobody knows where things belong, and parts start depending on each other in every direction. A clear layout answers "where does this go?" before anyone has to ask.

The layout now has three kinds of top-level package, with one rule about which may depend on which:

```
bootstrap  ──uses──►  features (auth, user, role, permission)  ──use──►  shared
```

Dependencies only go one way: down the arrow. That one rule is what keeps the code base movable.

#### `handler/` → `shared/error/`

- **What's inside:** `GlobalExceptionHandler`, `BusinessErrorCodes` and `ExceptionResponse`.
- **Why:** "handler" is vague. Spring has handlers for requests, for security and for errors. What this package actually holds is the application's **error contract**: the error codes and the JSON shape of every error response. `shared/error` says so.
- **Why under `shared`:** every feature throws errors that end up there, and the error format must not depend on any single feature.
- **Later:** ERR-01 replaces this format with RFC 9457 `ProblemDetail`, in one obvious place.

#### `security/` → `shared/security/`

- **What's inside:** the JWT service and filter, the auth cookie, the 401/403 responses, the CORS and API-docs settings, and the Spring Security config.
- **Why:** this is tooling every feature relies on, not a feature itself. The actual feature is `auth/`, which has the login and logout endpoints.
- **The problem before:** `security/` sat next to `user/` and `role/` as if it were the same kind of thing, which hid the difference.
- **Already true in the code:** `shared/security` depends on nothing in the features. It uses Spring's `UserDetailsService` interface, not the project's `User` class. ArchUnit now keeps it that way.

#### `mail/` → `shared/mail/`

- **What's inside:** sending email.
- **Why:** any feature might send email, such as invitations from `user` or password resets from `auth`. It's a shared capability.

#### `infrastructure/` split into three

This was the vaguest package. It mixed three unrelated things:

| Was in `infrastructure/` | Now | Why there |
|---|---|---|
| `persistence/JpaAuditingConfig` | `shared/persistence/` | JPA auditing (filling `createdDate`) applies to every entity, so it's shared |
| `bootstrap/` (the startup seeders) | `bootstrap/` at the top level | It creates permissions, roles and the admin user, so it uses **every** feature. It belongs on top, not in shared code that must stay independent |
| `permission/` (`PermissionRegistry`, `PermissionExpressions`) | `permission/` | They're about permissions, so they belong to the permission feature |

**Why "infrastructure" was a problem:** a package named after a technical category fills up with anything that "isn't business logic". Code whose purpose isn't clear ends up there, and the package keeps growing. Named packages (`error`, `persistence`, `bootstrap`) can each only hold one kind of thing.

#### `role/dto/mapper/` → `role/mapper/`

- **Why:** a mapper isn't a DTO. It converts between an entity and a DTO, so it depends on both. Inside `dto/`, it made the DTO package depend on entities, which isn't what the name says.
- **The convention it sets:** `user/mapper/` goes in the same place when step 1.6 adds it.

#### What wasn't changed: the layout inside a feature

The original prompt suggests renaming `controller/service/repository/entity` to `api/application/domain/infrastructure`. That wasn't done:

- The current names are already the same in every feature, which is what matters.
- They're the names Spring developers expect.
- Renaming would touch every file for little gain, and make the diff hard to review.

### 2. `/role` → `/roles`

- **What:** `RoleController` now answers on `/roles`.
- **Why:** REST APIs name a collection in the plural: `/roles`, `/roles/{id}`. The project already had `/users`. Mixing `/role` and `/users` means guessing for every endpoint, and the next feature (`/product`? `/products`?) would copy whichever one it saw first.
- **Why now:** it's the only change here that's visible from outside, and now is the cheapest moment. The front end doesn't call `/role` yet, and `main` hasn't shipped it. Section 8 already planned this rename for stage A.
- **What it affects:** only the path. The request and response bodies are unchanged.

### 3. Removing `Permission.rolePermissions`

- **What:** `Permission` had a list of every `RolePermission` that uses it, the reverse of `Role.rolePermissions`. Nothing in the code read it, so it was removed.
- **Why:**
  - **It created a package cycle.** `role` depended on `permission` (roles hold permissions), and through this field `permission` also depended on `role`. With a cycle, neither package can be understood, tested or moved without the other.
  - **It was dangerous.** It had `cascade = ALL, orphanRemoval = true`. Modifying that list by mistake could silently delete role grants from the `Permission` side.
- **Why it's safe:**
  - It was the reverse side of the relationship (`mappedBy = "permission"`). The database column (`role_permission.permission_id`) belongs to `RolePermission`, so **the database schema doesn't change**.
  - Nothing deletes permissions, so the cascade was never used.
  - The bootstrap tests prove that roles still get their permissions.
- **How it works now:** grants are always reached from the role, through `Role.rolePermissions`. That's how the code already used them.

### 4. ArchUnit and the 9 rules

**Why tests at all:** a layout that is only a convention drifts. Someone in a hurry calls a repository from a controller and the review misses it. ArchUnit reads the compiled classes and **fails the build** when a rule is broken. CI runs `./mvnw verify`, so a pull request that breaks the structure can't merge. That's one of the readiness-gate checks in section 8: "CI blocks a merge on … architecture rules".

The rules are in `assofin/src/test/java/com/association/assofin/ArchitectureTest.java`.

| Rule | What it stops | Why it matters |
|---|---|---|
| Controllers live in `..controller..` | A `@RestController` placed anywhere | Every endpoint can be found in the same place |
| Entities live in `..entity..` | `@Entity` classes scattered around | Makes the database model easy to find, and the persistence rule below depend on it |
| Repositories live in `..repository..` | Spring Data interfaces scattered around | Same reason |
| Controllers don't use repositories | A controller reading the database directly | The service owns the transaction and the business rules. Skipping it skips validation, permission checks and transactions. This is the root cause of the BUG-04 lazy-loading failures |
| Entities and repositories don't depend on services, DTOs, controllers or mappers | The bottom layer reaching up | Entities are the core. If they knew about DTOs, every API change would ripple into the database model |
| `shared` only depends on `shared` or external libraries | Shared code importing a feature | Shared code must work in every project, including one without `user` or `role`. One import of `User` from `shared` would tie them together for good |
| Nothing depends on `bootstrap` | A feature calling startup code | Startup seeding sits on top. If a feature used it, startup and runtime code would mix |
| Feature packages have no cycles | `role → permission → role` | Each feature must be understandable and removable on its own. This is what makes "a new domain needs only its own package" (from the readiness gate) possible |
| Only `..redis..` may use the Redis client | Redis classes leaking into features | Handed over from BUG-08, where a Lettuce `@Param` was imported into a JPA repository by mistake. Redis returns with AUTH-01 behind a port; this keeps it there |

#### The one exception, and why it's temporary

`PermissionRegistry` and `PermissionExpressions` import the permission enums of every feature (`RolePermissions`, `UserPermissions`, `ProductPermissions`). So `permission` depends on `role` and `user`, which depend on `permission`. That's a cycle. It's exactly the problem **ARC-01** describes: the central registry has to be edited every time a feature is added.

It wasn't fixed here, because fixing it changes how permissions are registered, which is ARC-01's job. Instead, the cycle rule ignores those two classes and only those two, with a comment pointing to ARC-01. That way:

- every other cycle is caught today;
- the exception is listed in one place, not hidden;
- ARC-01 is done when that exception can be deleted and the test still passes.

The rule was also checked to make sure it isn't empty: without the exception it fails, and it names the `permission` cycles.

### What ARC-02 doesn't do

- **No behavior change** apart from the `/roles` path. The same 105 earlier tests pass, plus the 9 new ones.
- **Not the ARC-01 permission redesign,** for the reason above.
- **Not the `User` entity cleanup** (the LDAP fields): that's ARC-04, in stage A3.
- **Not Spotless formatting:** that's left over from HYG-01, and was done right after, see [HYG-01, part 2](#hyg-01-part-2-spotless-formatting-and-line-endings).

### In short

ARC-02 gives every piece of code an obvious place, makes dependencies go one way only, and turns that into a build check. Stage A3 (persistence) and everything after it can move code without the structure drifting again.

---

## HYG-01, part 2: Spotless formatting and line endings

> Stage A2 of the back-end plan (section 8). Done in `6d4f8de` and `b61269c` (2026-12-15). Full build: 114 tests pass, then the formatting check. This completes stage A2.

### The problem

CFG-05 added the **Spotless** plugin to `pom.xml`, with the Palantir Java Format style (120-character lines, 4-space indents) and `removeUnusedImports`. But it wasn't attached to any step of the build, so it only ran if someone typed `./mvnw spotless:apply` by hand. Nobody did, so it did nothing: 72 of the 74 Java files were not formatted to the project's own style.

Line endings had a related problem. The repository had no `.gitattributes`, so each machine's `core.autocrlf` setting decided whether files were checked out with CRLF or LF. During this work, that caused two bursts of noise: files that showed as modified although only their line endings had changed.

### Why it matters

- **Code reviews show only real changes.** Without one format, every pull request mixes logic changes with someone's editor reformatting lines. That hides what actually changed, which is how bugs slip through.
- **Nobody argues about style.** A tool decides, so reviews stop being about spaces and line breaks.
- **Fewer merge conflicts.** Two people's editors no longer reformat the same lines differently.
- **It's part of the readiness gate.** Section 8 says CI must block a merge on "failing tests, lint, architecture rules or coverage". Formatting is the Java half of "lint".
- **The boilerplate sets the standard.** Every project copied from it gets the check from day one, which is far easier than adding it to a grown code base.

### Why before stage A3

A3 (persistence) changes many files. If the reformat came after A3, it would either be mixed into those changes or rewrite them right after. Done now, it's one large commit that changes nothing else, and every later commit stays small and readable.

### What was done

| Change | File | Why |
|---|---|---|
| One-time `./mvnw spotless:apply` | 72 Java files (+571 / −623 lines) | Brings the whole code base to the project's style in one go. Formatting only: imports in one sorted block, calls joined when they fit, unused imports removed. The same 114 tests pass |
| `spotless:check` runs in the `verify` phase | `assofin/pom.xml` | CI runs `./mvnw verify`, so unformatted code now fails the pipeline like a failing test. `check` only reports; it never changes files |
| LF line endings everywhere | `.gitattributes` (new) | `* text=auto eol=lf` gives every checkout LF, on Windows too, whatever the machine's `core.autocrlf` says. `*.cmd`, `*.bat` and `*.ps1` keep CRLF so they still run in Windows shells. Images, fonts and jars are marked binary |
| Blame skips the reformat | `.git-blame-ignore-revs` (new) | Without it, `git blame` would credit 72 files to the reformat commit and hide who really wrote each line. GitHub reads the file automatically |
| "Code formatting" section; CI table mentions the check | `README.md` | Explains `spotless:apply`, the IntelliJ plugin, the LF rule and the blame setup |

### Checks

- **The format is applied:** `./mvnw clean verify` passes: 114 tests, then `spotless:check`.
- **The check really catches bad formatting:** one file was indented wrongly on purpose. `spotless:check` failed and named the file. After the file was restored, it passed again.
- **`.gitattributes` changes nothing that's committed:** before adding it, `git ls-files --eol` showed every text file already stored as LF, and `git add --renormalize .` produced no changes.
- **Blame works:** with the ignore file, `git blame` on the reformatted `AuthenticationService` credits its lines to the commit that first wrote them (`7b696633`, September), not to the reformat.

### Decisions

- **`check` in the build, `apply` by hand.** Running `apply` automatically during the build would quietly change files, and CI would never catch anything. This is the standard Spotless setup.
- **The whole code base, not only changed files.** Spotless can use `ratchetFrom origin/main` to check only the files a change touches. That avoids one big reformat, but leaves the code inconsistent for months. That's the wrong trade for a boilerplate.
- **Two commits were planned; the work landed in one.** The plan was a formatting-only commit, then a commit with the build rules. Both ended up in `6d4f8de`, which was already pushed, so it was kept as is: rewriting pushed history isn't worth it. The only side effect: because `.git-blame-ignore-revs` lists that commit, blame also skips its ~30 lines in `pom.xml` and `README.md`, and blame on `.gitattributes` shows the commit as unattributable.

### How to use it

```bash
cd assofin
./mvnw spotless:apply      # format before committing
./mvnw verify              # tests, architecture rules and the formatting check
```

- **IntelliJ IDEA:** install the `palantir-java-format` plugin and enable it in *Settings → palantir-java-format*, so the editor formats the same way and the check almost never fails.
- **Local blame:** run `git config blame.ignoreRevsFile .git-blame-ignore-revs` once.
- **Existing checkouts:** files keep their old CRLF endings until Git rewrites them. Git ignores that difference, so nothing breaks. To switch everything to LF at once, run `git rm -r --cached -q . && git reset --hard` with a clean working tree. That second command throws away uncommitted changes.

### What's left in HYG-01

Only the front-end items, in stage B6: Prettier with `format` and `format:check` scripts, an `.editorconfig`, the unused `title` signal in `App`, unused imports in `auth.service.ts`, and the remaining `console.*` calls (with LOG-01).

---

## PER-02: Entity modelling

> Stage A3 of the back-end plan (section 8), the first persistence step. Done in `166271b` (2026-12-15). 15 files, +489 / −62 lines. Full build: 131 tests pass (114 before + 17 new), then the formatting check.

### The problem

The four entities (`User`, `Role`, `Permission`, `RolePermission`) worked, but each one was built differently, and several of those differences were real bugs waiting to happen:

| Problem | Where | What could go wrong |
|---|---|---|
| Two ID strategies | `Role` used `IDENTITY`; the others used sequences (`User` with a generic `AUTO`) | With `IDENTITY`, the database creates the id during the `INSERT`, so Hibernate must send each insert alone to learn the id. That turns batching off. It also makes the Flyway baseline (PER-01) harder, because the schema has to mix both styles |
| `Permission.equals/hashCode` used the `id` | `Permission` | A new permission has no id. Put it in a `HashSet`, save it, and its hash code changes. The set then looks in the wrong bucket, and `contains()` returns `false` for an object that's in it. `Role.replacePermissions` relies on exactly that kind of set |
| No `equals/hashCode` at all | `Role`, `RolePermission`, `User` | Java's default compares memory addresses. The same database row loaded twice (or once as a Hibernate proxy) counted as two different objects |
| No unique constraint on `(role_id, permission_id)` | `role_permission` table | Nothing stopped the same permission from being granted twice to a role, for example by two admins saving at the same moment |
| No optimistic locking | `Role`, `User` | Two admins edit the same role. The second save silently overwrites the first one's changes ("last write wins"), and nobody is told |
| `@Builder`, `@AllArgsConstructor` and `@Setter` on entities | all four | Any code could set an `id`, a `createdDate`, a `null` name, or replace the whole grants collection, which breaks Hibernate's `orphanRemoval` tracking |

### Why it was first in stage A3

The other A3 steps build on top of the entities. Flyway (PER-01) writes down the schema, so the schema must be right first. The `AuditableEntity` base class (BUG-01) gets extended by these entities, so they must already be clean. Fixing the model first means each later step touches it once.

### The commit, explained point by point

The commit message has five bullets. Each one is explained below: what changed, why, and the reasons behind the choice.

#### 1. "One id strategy: a named sequence per table, allocationSize 50"

| Entity | Before | After |
|---|---|---|
| `Role` | `IDENTITY` | `SEQUENCE`, `role_seq` |
| `Permission` | sequence | `SEQUENCE`, `permission_seq` |
| `RolePermission` | sequence | `SEQUENCE`, `role_permission_seq` |
| `User` | `AUTO` (Hibernate picks) | `SEQUENCE`, `users_seq` |

- **Why sequences.** With a sequence, Hibernate asks the database for an id *before* the insert. It can then group many inserts into one JDBC batch. `IDENTITY` makes that impossible.
- **Why `allocationSize = 50`.** Hibernate fetches a block of 50 ids in one call and hands them out from memory. Saving 50 rows costs 1 sequence call instead of 50. Gaps in ids (for example after a restart) are normal and harmless.
- **Why one named sequence per table.** Each table's ids are independent and easy to read, and the Flyway baseline can declare them by name. `AUTO` leaves the choice to Hibernate, and that choice changed between Hibernate versions.
- **Why not UUIDs.** The prompt mentions UUIDv7 "if IDs are exposed publicly". Here, access to every endpoint is checked by permission, so guessing an id gives nothing. Numeric ids are smaller and faster to index. This can be revisited if a public, unauthenticated resource ever appears.

#### 2. "Permission equality by its immutable name; Role, RolePermission and User by id with a constant hashCode, proxy-safe"

There are two safe patterns for entity equality, and each entity got the one that fits it.

**Natural key, for `Permission`.** A permission's `name` (for example `ROLE_READ`) comes from the code enums, never changes, and is unique. So two `Permission` objects are equal when they have the same name, whether or not they're saved. The column is now `updatable = false`, so the database enforces "never changes", and the hash code comes from the name, so it's the same before and after saving.

**Id-based with a constant hash code, for `Role`, `RolePermission` and `User`.** These have no key that's both unique and unchangeable: a role can be renamed, and a user's email can change. The pattern Hibernate recommends for this case:
- `equals`: two objects are equal only if both are saved and have the same id. Two unsaved objects are different, unless they're the same object.
- `hashCode`: returns the same constant for every instance of the class (for example `Role.class.hashCode()`). That looks odd, but it's the point: the hash code can't change when the id is assigned, so the object never gets "lost" in a `HashSet`. The cost is slower lookups in large sets of the same type. Entity sets here are small (a role's grants), so it doesn't matter.

**"Proxy-safe".** Hibernate often hands out a *proxy*: a generated subclass that loads the real data on first use. Two details make `equals` work with proxies:
- `instanceof` instead of `getClass() ==`: the proxy's class is a subclass, so `getClass()` would say "different" for the same row.
- getters (`getId()`) instead of fields (`other.id`): on a proxy, the fields are empty. Only the getter triggers loading.

**"Fixes entities disappearing from a HashSet once saved".** This is the concrete bug behind bullet 2. `RoleTest` reproduces it: it adds an unsaved permission to a set, gives it an id the way saving does, and checks that `contains()` still finds it. With the old `equals/hashCode`, that check failed.

#### 3. "Unique constraint on role_permission (role_id, permission_id)"

```java
@Table(name = "role_permission",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_role_permission_role_permission",
           columnNames = {"role_id", "permission_id"}))
```

- **Why in the database and not only in Java.** `Role.replacePermissions` and `grantPermissions` already avoid duplicates, but only inside one request. Two requests running at the same time can't see each other. Only the database sees every write, so only it can guarantee "one grant per pair".
- **Why a name.** Without one, Postgres generates something like `ukq8x7...`. An explicit name shows up in error messages and logs, and Flyway can refer to it.
- The join columns are also `updatable = false`: a grant links one role to one permission for its whole life. To change it, delete it and create another.

#### 4. "@Version on Role and User; a stale update returns 409 CONCURRENT_MODIFICATION"

- **What `@Version` does.** Each row gets a `version` number. Every update runs `UPDATE ... SET version = version + 1 WHERE id = ? AND version = ?`. If someone else saved in between, the version no longer matches, no row is updated, and Hibernate throws an `OptimisticLockingFailureException`.
- **Why on `Role` and `User` only.** They're the *aggregate roots*: the objects an admin edits as a whole. `RolePermission` rows are changed only through their `Role`. `Permission` rows never change after they're created.
- **Why "optimistic".** Nothing is locked while someone edits. Conflicts are rare, so the check happens only at save time. Locking rows during an edit (pessimistic locking) would block other users for no reason.
- **The 409 response.** Without a handler, the exception would reach the generic handler and return a 500, which tells the client "the server is broken". `GlobalExceptionHandler` now maps it to **409 Conflict** with the new code `CONCURRENT_MODIFICATION` (411) and the message "The resource was changed by another request. Reload it and retry". That tells the front end exactly what to do.
- **No entity details in the response.** Hibernate's exception message contains the entity class and id. That's internal information, so it's logged at debug level only, never returned. `GlobalExceptionHandlerTest` checks that the body doesn't contain it.

#### 5. "Entities can no longer be put in an invalid state"

| Change | Why |
|---|---|
| Protected no-arg constructor (`@NoArgsConstructor(access = PROTECTED)`) | JPA needs a no-arg constructor to create objects when loading rows. `protected` lets Hibernate use it, but not application code |
| No more class-wide `@Setter`, `@AllArgsConstructor`, `@Builder` | They let any code set `id`, `version`, audit dates or a `null` name |
| `Permission.named(name)`, `Role.named(name)` | The only way to create them. Both reject a `null` name |
| `role.rename(newName)` | The only way to change a role's name. `RoleService` uses it instead of a setter |
| `RolePermission` constructor is package-private | Only `Role` can create a grant, through `replacePermissions` or `grantPermissions`. That keeps the two sides of the relationship consistent |
| `getRolePermissions()` returns a read-only view | Callers can read the grants but can't add, remove or replace the collection. Replacing a collection that has `orphanRemoval = true` is a known Hibernate error ("A collection with cascade=all-delete-orphan was no longer referenced") |
| `User` builder limited to creation fields | The builder sits on a private constructor that takes only first name, last name, email, password, role, enabled and username. It checks that email, password and role aren't `null`, and always starts with `accountLocked = false`. `id`, `version` and the dates can't be set |
| "UserService no longer sets createdDate by hand" | JPA auditing fills `createdDate`. Setting it by hand duplicated that and could disagree with it |

#### The tests

| Test | Type | What it proves |
|---|---|---|
| `RoleTest` (13 tests) | Plain unit test, no database, very fast | Equality rules before and after saving; a saved permission stays findable in a `HashSet`; `replacePermissions` with unsaved and saved permissions, keeping grants that don't change and only touching the difference; `grantPermissions` adds only what's missing and never removes; the grants view can't be modified; names can't be `null`. "Saved" is simulated by setting the id with `ReflectionTestUtils` |
| `RolePersistenceTest` (3 tests) | Spring Boot + real Postgres (Testcontainers) | A stale copy of a role can't overwrite a newer one; the database itself refuses the same grant twice, naming `uk_role_permission_role_permission`; the four sequences exist and no `IDENTITY` column is left |
| `GlobalExceptionHandlerTest` (+1 test) | Web layer | A stale update returns 409 `CONCURRENT_MODIFICATION`, with no entity name or id in the body |

`RolePersistenceTest` isn't `@Transactional` on purpose. A test transaction would hide the problem: both copies would live in the same persistence context, and the version check would never run against the database.

#### Small changes in callers

`PermissionInitializer`, `RoleInitializer`, `RoleService`, `AdminUserInitializer`, `UserService` and `AdminUserInitializerTest` were updated to use the factories (`Permission.named`, `Role.named`, `rename`) and to stop setting fields the entities now own (`accountLocked`, `createdDate`).

### Decisions

- **`Role` is compared by id, not by name.** Its name is unique, but it can be renamed. A hash code based on a changeable field brings back the exact `HashSet` bug this task fixes.
- **`Permission.rolePermissions`** (prompt step 3) was already removed in [ARC-02](#3-removing-permissionrolepermissions), so there was nothing left to do.
- **`LocalDate` → `Instant` was left out.** The prompt itself says it's done "via `AuditableEntity` in BUG-01". Doing it here would change the same fields twice in two commits.
- **The LDAP fields on `User`** (`username`, `domainName`) stay until [ARC-04](#arc-04), which removes them. The new `User` builder still accepts `username` for that reason.

### ⚠️ What you must do locally

`application-dev.yml` uses `ddl-auto: update`. On an existing dev database, it would create the new sequences starting at 1, while rows with those ids already exist, so the next insert would fail with a duplicate key. `role` is the worst case, because it used `IDENTITY` before. Recreate the dev database once:

```bash
docker compose down -v
```

The tests aren't affected, because the test profile creates a fresh schema each run (`create-drop`). Production has no data yet; from PER-01 on, Flyway handles this kind of change.

### What comes next, and why the order changed

Section 8 listed stage A3 as PER-02 → PER-01 → BUG-01 improvements → ARC-04 → PER-04. It was changed to:

**PER-02 ✅ → BUG-01 improvements → ARC-04 → PER-01 (Flyway) → PER-04**

The BUG-01 improvements (audit dates as `Instant`, in an `AuditableEntity` base class) and ARC-04 (removing the LDAP columns) both change the schema. If Flyway came first, its `V1` migration would be out of date right away and need `V2` and `V3` before any real data existed. With Flyway after them, `V1__init_schema.sql` describes the final schema in one readable file.

---

## BUG-01 improvements: AuditableEntity, Instant times and authors

> Stage A3 of the back-end plan (section 8), the second persistence step. Done in `bbbeda6` (2026-12-15). 10 files, +320 / −61 lines. Full build: 139 tests pass (131 before + 8 new), then the formatting check.

### Background

BUG-01 itself was "JPA auditing is switched off": `@CreatedDate` was never filled, so inserts into tables with a `NOT NULL created_date` failed. That was fixed in `e6c0248` by `JpaAuditingConfig` (`@EnableJpaAuditing`). The bug was closed, but its prompt also asked for improvements that were postponed to stage A3. This step does them.

### The problem

| Problem | What could go wrong |
|---|---|
| Audit fields were `LocalDate` | Only the day was stored (`2026-12-15`). You couldn't tell which of two changes on the same day came first, or when something happened during an incident. There was also no time zone, so "the day" depended on the server's settings |
| The same four lines were copied into `Role`, `RolePermission` and `User` | Each copy could drift (one had `insertable = false`, another might not). `Permission` had no audit fields at all. Every new entity would need the copy again |
| Auditing read the system clock directly | A test couldn't control time, so it could only check "not null", never "the right value" |
| Nobody was recorded as author | For an admin back office, "who changed this role's permissions?" is the first audit question, and there was no answer |

### Why now, and before Flyway

It renames columns (`created_date` → `created_at`, `last_modified_date` → `updated_at`) and adds new ones. If Flyway (PER-01) came first, its first migration would be out of date immediately. Doing it now means the baseline describes the final columns. It also came after PER-02, because PER-02 cleaned up the entities that now extend the new base class.

### The commit, explained point by point

#### 1. "New AuditableEntity (@MappedSuperclass)"

```java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity {
    @CreatedDate      @Column(name = "created_at", nullable = false, updatable = false) Instant createdAt;
    @CreatedBy        @Column(name = "created_by", updatable = false)                   String  createdBy;
    @LastModifiedDate @Column(name = "updated_at")                                      Instant updatedAt;
    @LastModifiedBy   @Column(name = "updated_by")                                      String  updatedBy;
}
```

- **`@MappedSuperclass`** means "not a table of its own; copy these columns into each subclass's table". So each of the four tables gets the four columns.
- **`@EntityListeners(AuditingEntityListener.class)`** is declared once here, so subclasses don't repeat it. The listener fills the fields just before insert and update.
- **Only getters (`@Getter`), no setters.** Only auditing writes these fields. Application code can read them but can't fake a date or an author.
- **`updatable = false` on the "created" fields.** Even if something tried, Hibernate never includes them in an `UPDATE`.
- **Where it lives:** `shared/persistence`, next to `JpaAuditingConfig`. It's used by every feature, so it's shared code, and it depends on nothing from a feature (the ArchUnit rule from ARC-02 checks that).

#### 2. "createdAt/updatedAt as Instant (timestamp with time zone)"

- **`Instant`** is an exact moment on the UTC timeline, with no time zone to misread. It's the right type for "when did this happen".
- Hibernate maps `Instant` on PostgreSQL to **`timestamp with time zone`** (`timestamptz`). Postgres stores it as UTC and converts only for display. `AuditingTest` checks this type in all four tables.
- **`updatedAt` is also set on insert** (the Spring Data default). So "last change" always has a value, and "never updated" is simply `updatedAt == createdAt`. The old code had `insertable = false`, which left it `null` until the first update.
- **`User.birthDate` stays a `LocalDate`.** A birth date is a calendar date, not a moment. The rule is: moments are `Instant`, calendar dates are `LocalDate`.

#### 3. "Role, RolePermission, User and Permission extend it; columns renamed"

- The three copied blocks (field, annotations, the listener, four imports) were removed from `Role`, `RolePermission` and `User`. Each now says `extends AuditableEntity`.
- **`Permission` was added.** It had no audit fields. Now you can see when each permission was first created by the startup sync, which helps when a permission appears after a deployment.
- **The names follow the type:** `created_at` and `updated_at` are the usual names for timestamps (`_date` suggests a calendar date). The prompt asked for `createdAt`/`updatedAt` too.
- **No API change.** No DTO or mapper exposed the old fields, so nothing outside the entities and two tests used them.

#### 4. "An application-wide UTC Clock, a DateTimeProvider backed by it (truncated to microseconds)"

```java
@Bean Clock clock() { return Clock.systemUTC(); }

@Bean DateTimeProvider auditingDateTimeProvider(Clock clock) {
    return () -> Optional.of(Instant.now(clock).truncatedTo(ChronoUnit.MICROS));
}
```

- **Why a `Clock` bean.** Code that calls `Instant.now()` directly can't be tested at a precise time. With a `Clock` bean, a test swaps in its own clock (`AuditingTest` uses a `MutableClock` marked `@Primary`) and checks exact values. It's also the bean other time-dependent code (JWT expiry, for example) can use later.
- **Why UTC.** The server's time zone must not change the stored value or the code's behaviour.
- **Why `dateTimeProviderRef`.** By default, Spring Data auditing reads the system time itself. `@EnableJpaAuditing(dateTimeProviderRef = "auditingDateTimeProvider")` tells it to use the bean instead.
- **Why microseconds.** Java's clock can give nanoseconds; PostgreSQL stores microseconds. Without truncation, the object in memory would hold `…123456789` while the database holds `…123457` (or `…123456`). The same row would then show two different times depending on whether it was just saved or freshly loaded. Truncating first makes both the same. `AuditingTest` checks it with a time that has microseconds.

#### 5. "An AuditorAware returning the signed-in user's name or system"

```java
@Bean AuditorAware<String> auditorProvider() {
    return () -> {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.of(SYSTEM_AUDITOR); // "system"
        }
        return Optional.of(authentication.getName());
    };
}
```

- **Where the name comes from.** The JWT filter puts the signed-in `User` in the `SecurityContext`. `getName()` returns its username, which for `User` is the email.
- **Why `system` and not `null`.** Some writes have no user: the startup seeding of permissions, roles and the admin account, and later scheduled jobs. `system` says that explicitly. `null` would look like a bug. `BootstrapInitializersTest` now checks that the seeded admin has `createdBy = "system"`.
- **Why anonymous counts as `system`.** Spring Security gives unauthenticated requests an "anonymousUser" token. Recording that name would be misleading, so it's treated like "nobody".
- **Why a string and not a link to `User`.** Shared code must not depend on the `user` feature (ArchUnit rule). A string also survives if the user is deleted. The trade-off: if a user's email changes, old rows keep the old email. That's acceptable for an audit trail, which should show what was true at the time.

#### 6. The tests

| Test | Type | What it proves |
|---|---|---|
| `JpaAuditingConfigTest` (5 tests) | Plain unit test | The time comes from the clock and is cut to microseconds; the application clock is UTC; nobody signed in → `system`; an anonymous request → `system`; a signed-in user → their name |
| `AuditingTest` (3 tests) | Spring Boot + real Postgres, with a clock the test sets | An insert fills all four fields with the exact clock time (microseconds kept) and `system`; an update changes only `updatedAt`/`updatedBy` and records the signed-in user, while `createdAt`/`createdBy` stay; all four tables have the four columns, stored as `timestamp with time zone` |
| `BootstrapInitializersTest` (changed) | Existing | The seeded admin has a `createdAt` and `createdBy = "system"` |
| `RolePersistenceTest` (changed) | Existing | Its raw SQL insert uses `created_at` and `now()` |

`AuditingTest` is a `@SpringBootTest`, not the `@DataJpaTest` the prompt mentions. A `@DataJpaTest` doesn't load `JpaAuditingConfig` (that's on purpose, see its comment), so it wouldn't test the real configuration. Like `RolePersistenceTest`, it isn't transactional, so every reload reads what the database really stored.

### Decisions

- **Every entity gets all four fields**, including `RolePermission` and `Permission`, which are never updated. One rule for every table is simpler than deciding entity by entity, and the cost is two small columns.
- **The email, not the user id, as author** (see point 5).
- **`created_by` is nullable in the schema.** Auditing always fills it, but rows inserted by raw SQL (tests, future migrations) don't have to invent an author.

### ⚠️ What you must do locally

`ddl-auto: update` adds the new columns but never removes old ones. The old `created_date` column is `NOT NULL`, and nothing fills it any more, so **every insert would fail**. Recreate the dev database once:

```bash
docker compose down -v
```

Tests aren't affected (`create-drop`). From PER-01 on, Flyway handles changes like this with a migration.

### What's next

ARC-04: remove the LDAP fields (`username`, `domainName`) from `User`. It's the last schema change before the Flyway baseline (PER-01).

---

## ARC-04: User entity cleanup, email and password policy

> Stage A3 of the back-end plan (section 8), the third persistence step. Done in `bed3daf` (2026-12-15). 16 files, +371 / −58 lines. Full build: 161 tests pass (139 before + 22 new), then the formatting check.

### The problem

`User` still carried traces of an LDAP login that was planned but never built, and the rules around logging in weren't consistent:

| Problem | Where | What could go wrong |
|---|---|---|
| `username` held `"first last"` | `User`, filled by `UserService` and `AdminUserInitializer` | Spring Security's `getUsername()` returns the **email**, so the class had two different "usernames". The field wasn't unique and nothing read it. It invited someone to log in with it |
| `domainName`, `birthDate` | `User` | Never set, never read. Columns in the database with no purpose |
| Email not normalized | everywhere | `John@x.org` and `john@x.org` could become two accounts, and a user who typed their email with a capital letter couldn't log in |
| Two password policies | `CreateUserRequestDTO` (min 8), `BootstrapAdminProperties` (12 to 128) | Weaker passwords for normal users than for the admin, for no reason. And 128 characters is more than BCrypt accepts (see below) |
| `@Size(min = 8)` on the **login** request | `AuthenticationRequestDTO` | It tells an attacker the minimum length, and the day the policy goes up to 12, every user with a 10-character password would get a 400 at login instead of being able to sign in |
| A plain `BCryptPasswordEncoder` | `SecurityBeansConfig` | Hashes have no label saying which algorithm made them. Moving to Argon2 one day would make every existing hash unreadable |
| `@NotEmpty` + `@NotNull` on the same field | both request DTOs | Redundant (`@NotEmpty` already rejects `null`), and both still accept a name made only of spaces |

### Why now, and before Flyway

Removing three columns and making `email` required and unique are schema changes. Doing them before PER-01 means the Flyway baseline describes the final `users` table, with no follow-up migration.

### The commit, explained point by point

#### 1. "User: remove username, domainName and birthDate (unused LDAP leftovers)"

- The three fields are gone from the entity, and `username` is gone from the builder. `UserService` and `AdminUserInitializer` no longer build `"first last"`.
- **Nothing outside the entity used them.** `UserProfileResponseDTO` returns id, names, email and role only, and the front end never read these fields. So there's no API change.
- **Why not keep them "just in case".** A boilerplate is copied into new projects. Unused fields are copied too, and someone eventually fills them with meaning nobody agreed on. If a project ever needs LDAP, it will need its own design (and probably a separate table for external identities), not these three columns.
- **No `displayName` and no ADR.** The prompt suggested a `displayName` instead of `username`, and an ADR (architecture decision record) for LDAP. Nothing would use a display name today, and the feature freeze forbids new fields without a need. There's no LDAP plan to write down. The commented LDAP code was already removed in HYG-01.

#### 2. "Email is the login identifier, stored normalized"

```java
public static String normalizeEmail(String email) {
    return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
}
```

- **One place decides** when two emails are the same account: surrounding spaces removed, letters lower-cased. It lives on `User`, because "what identifies a user" is part of the user model.
- **Stored normalized.** The `User` constructor applies it, so no code path can save `John@X.org`.
- **Normalized before every lookup.** Saving normalized isn't enough: a lookup with `John@X.org` would still miss. So `UserDetailsServiceImpl` (login), the duplicate check in `UserService`, the profile lookup and `BootstrapAdminProperties` all normalize first. `BootstrapInitializersTest` logs in as `"  ADMIN@Test.Local "` and gets 200.
- **`Locale.ROOT`.** Lower-casing depends on the language: in Turkish, `I` becomes a dotless `ı`. `Locale.ROOT` gives the same result on every server.
- **Why not lower-case the part before `@` differently.** Strictly, the part before the `@` may be case-sensitive, but in practice no provider treats it that way, and treating `John@` and `john@` as two people causes far more problems than it solves.
- **In the database:** `email` is `NOT NULL`, at most 320 characters (the maximum length of an email address), with the named unique constraint `uk_users_email`. The prompt suggested a unique index on `lower(email)`. Because the stored value is always lower-case already, a plain unique constraint gives the same guarantee. The Flyway baseline can add `CHECK (email = lower(email))` so the database enforces it even for raw SQL.
- `password` is also `NOT NULL` now: an account without a password hash makes no sense.

#### 3. "One password policy, @ValidPassword: at least 12 characters, at most 72 UTF-8 bytes"

- **Where it lives:** `shared/security/password`: the annotation `@ValidPassword`, the limits in `PasswordPolicy`, and `PasswordPolicyValidator`. Shared, because both the `user` feature and the `bootstrap` code use it.
- **Why 12 characters.** It's the minimum OWASP recommends when there's no second factor. It was already the admin's rule; now everyone has it.
- **Why "72 bytes" and not "72 characters".** BCrypt only reads the first 72 **bytes** of a password. Recent Spring Security versions refuse to hash anything longer, which would surface as a 500 when creating a user. Bytes and characters differ: `é` is 2 bytes in UTF-8, an emoji is 4. So the rule counts the UTF-8 bytes. `PasswordPolicyTest` checks that 18 emoji (72 bytes) pass and 20 (80 bytes) fail.
- **The minimum counts characters, not Java `char`s.** An emoji is two Java `char`s but one character to the user. The test checks that 11 emoji are refused even though that's 22 `char`s.
- **Where it applies:** every place a password is **set**: `CreateUserRequestDTO` (was min 8) and `BootstrapAdminProperties` (was 12 to 128, beyond what BCrypt accepts). The admin keeps its own message that names the `ADMIN_PASSWORD` env var.
- **The password is never in a message.** The validator only returns true or false; the existing `AdminUserInitializerTest` still checks that a rejected password never appears in the error.
- **No strength check (zxcvbn or Passay).** It would reject `aaaaaaaaaaaa`, but it adds a dependency and a policy decision (which score, which language lists). Left for later.

#### 4. "Login request only checks @NotBlank"

```java
public record AuthenticationRequestDTO(
        @NotBlank(message = "Email is mandatory") String email,
        @NotBlank(message = "Password is mandatory") String password) {}
```

- **Login checks the password, not the policy.** The policy applies when a password is set. Checking it at login reveals it to anyone and locks out users whose password was valid under an older policy.
- **`@Email` was removed too.** A malformed email can't match any account, so it simply fails with 401 like any wrong email. A separate 400 would tell an attacker which part was wrong.
- **An overlong password is a plain 401.** `BootstrapInitializersTest` sends a 200-character password and checks that the result is 401, not a 500 from BCrypt.

#### 5. "DelegatingPasswordEncoder: new hashes are {bcrypt}-prefixed"

```java
DelegatingPasswordEncoder encoder =
        (DelegatingPasswordEncoder) PasswordEncoderFactories.createDelegatingPasswordEncoder();
encoder.setDefaultPasswordEncoderForMatches(new BCryptPasswordEncoder());
```

- **What it does.** Each hash starts with the name of its algorithm: `{bcrypt}$2a$10$…`. When checking a password, the encoder reads the prefix and uses the matching algorithm. New passwords are hashed with the current default (BCrypt).
- **Why it matters.** The day the project moves to Argon2, new passwords get `{argon2}…`, and old `{bcrypt}` hashes keep working. Without prefixes, the change would lock every user out.
- **Hashes written before this change.** They have no prefix. `setDefaultPasswordEncoderForMatches(new BCryptPasswordEncoder())` tells the encoder to check unprefixed hashes as BCrypt, so existing accounts keep working. `PasswordPolicyTest` checks this with an old-style hash.

#### 6. "DTOs: @NotEmpty + @NotNull replaced by @NotBlank"

`@NotBlank` rejects `null`, an empty string and a string of only spaces. It replaces both annotations in one, and a first name of `" "` is now refused. `RequestValidationTest` checks it.

#### 7. The tests

| Test | Type | What it proves |
|---|---|---|
| `PasswordPolicyTest` (12 tests) | Unit | 12 characters to 72 bytes; the byte limit with emoji; the character minimum with emoji; `null` left to `@NotBlank`; new hashes start with `{bcrypt}$2`; old unprefixed hashes still match |
| `UserTest` (3 tests) | Unit | The email is stored normalized and is what `getUsername()` returns; `normalizeEmail` handles `null`; a new account is never locked |
| `RequestValidationTest` (3 tests) | Unit, real Bean Validation | Creating a user applies the policy (too short, 73 bytes, valid); blank names are refused; login accepts any non-blank email and password |
| `UserPersistenceTest` (2 tests) | Spring Boot + Postgres | The three LDAP columns are gone; `email` is `NOT NULL` with `uk_users_email` |
| `BootstrapInitializersTest` (+2, 1 changed) | Spring Boot + Postgres | Login works with different case and surrounding spaces; a 200-character password gives 401; the admin's hash starts with `{bcrypt}$2` |

### Decisions

- **Normalization lives on `User`**, not in a separate `Email` value object. A value object would be cleaner in theory, but it would change every DTO, repository method and mapper that uses a `String` email, which is too much for the feature freeze. One static method gives one rule with a tiny change.
- **Plain unique constraint instead of a `lower(email)` index**, because the stored value is already normalized (see point 2).
- **`@Email` stays on `CreateUserRequestDTO`**, where it belongs: an address being stored should be valid. Only the login dropped it.

### ⚠️ What you must do locally

`ddl-auto: update` leaves the removed columns in place and can't add `NOT NULL` or unique constraints to tables that already have data. Recreate the dev database:

```bash
docker compose down -v
```

### What's next

PER-01: Flyway. All three schema changes of A3 are now done (PER-02, BUG-01 improvements, ARC-04), so `V1__init_schema.sql` can describe the final schema, and `ddl-auto` becomes `validate` everywhere.

---

## PER-01: Flyway owns the schema

> Stage A3 of the back-end plan (section 8), the fourth persistence step. Done in `f79c327` (2026-12-15). Full build: 165 tests pass (161 before + 4 new), then the formatting check. In the build log, Flyway applies `V1` on a fresh Postgres for every test context, and Hibernate validates the result.

### The problem

Until now, Hibernate created and changed the database itself, from the entities (`ddl-auto: update` in dev **and production**, `create-drop` in tests):

| Problem | What could go wrong |
|---|---|
| `update` never drops or renames anything | A renamed field leaves the old column behind. We saw it three times in stage A3: each time, the old `NOT NULL` column stayed and broke every insert, so the dev database had to be reset |
| `update` can't migrate data | Splitting a column, filling a new required column or fixing bad rows is impossible |
| Nobody reviews schema changes | A typo in an entity changes the production database at the next deployment, with no review and no record |
| No way back, no history | Nobody can say which schema a given database has, or when it changed |
| `show-sql: true` in production | Every statement goes to standard output, bypassing the logging setup: noisy, slow, and parameter values can leak |
| Tests used `create-drop` | Tests ran against a schema that production would never have. A wrong migration couldn't be caught |

### What Flyway is

Flyway keeps the schema in **versioned SQL files** (`V1__init_schema.sql`, then `V2__...`, and so on). At startup, it compares them with a history table in the database (`flyway_schema_history`) and runs the ones not applied yet, in order, each exactly once. It stores a checksum of every applied file, so an edited migration is detected and startup stops.

The result: the schema is code. It's reviewed in pull requests, it's the same on every machine, and the history table says exactly which version each database is at.

### Why it came last in A3

PER-02, the BUG-01 improvements and ARC-04 all changed the schema. Doing Flyway after them means `V1` describes the final schema in one readable file, instead of `V1` plus three corrective migrations before any real data existed. That's why the A3 order was changed.

### The commit, explained point by point

#### 1. "Add spring-boot-starter-flyway and flyway-database-postgresql"

- **Two dependencies, both without a version:** the Spring Boot 4.1.2 BOM manages them (Flyway 12.4.0).
- **Why the starter.** In Spring Boot 4, the auto-configuration moved into separate modules. `flyway-core` alone runs nothing at startup. The starter brings `spring-boot-flyway`, which does.
- **Why `flyway-database-postgresql`.** Since Flyway 10, each database's support is a separate module. Without it, Flyway refuses to work with PostgreSQL.

#### 2. "V1__init_schema.sql: the final stage A3 schema"

**How it was written.** Hibernate was asked to export the DDL it would generate for the current entities (JPA's schema-generation script option, written to a scratch file). That export was the checklist. The migration was then written by hand, so it's readable and adds what Hibernate can't express:

| Element | Why |
|---|---|
| 4 sequences, `increment by 50` | Must match `allocationSize = 50` in the entities (PER-02). If they differed, Hibernate would hand out ids that collide |
| `version` columns on `role` and `users` | Optimistic locking (PER-02) |
| `created_at`/`updated_at` as `timestamp(6) with time zone`, plus `created_by`/`updated_by` | The audit columns (BUG-01 improvements) |
| Named constraints: `pk_*`, `uk_*`, `fk_*` | Error messages and logs show `fk_users_role`, not `FK4qu1gr772nnf6ve5af002rwya`. Later migrations can refer to them by name |
| `idx_users_role_id`, `idx_role_permission_permission_id` | PostgreSQL doesn't index foreign key columns automatically. Without an index, "which users have this role?" scans the whole table, and deleting a role or permission scans the referencing table. Lookups by `role_id` in `role_permission` already use the unique constraint `(role_id, permission_id)`, because it starts with `role_id` |
| `fk_role_permission_role ... on delete cascade` | Deleting a role deletes its grants. The application already does this through `orphanRemoval`; the database now does too, for any delete |
| `fk_role_permission_permission`, `fk_users_role` (no cascade) | A permission still granted, or a role still assigned to a user, can't be deleted. Deleting it by mistake would silently remove access or orphan accounts |
| `ck_users_email_normalized` (`email = lower(btrim(email))`) | ARC-04 made `User` store emails lower-case and trimmed. The check makes the database enforce it too, even for raw SQL. Together with `uk_users_email`, `John@x.org` and `john@x.org` can never both exist. That's why there's no separate `lower(email)` index |

**What's not in it: seed data.** The prompt suggested a `V2` with roles and permissions. Permissions come from the code enums, and the first admin from the `ADMIN_*` variables. The startup initializers (`bootstrap/`) already create them idempotently and are tested. In SQL, they would be a second list to keep in step with the enums. So the rule is: **Flyway owns the structure, the code owns the seed.**

**The file's header** says the rule every developer must follow: never edit a migration that has run anywhere; add a new one.

#### 3. "ddl-auto: validate in every profile"

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: validate
```

- **Once, in `application.yml`.** Every profile gets it, and no profile file can quietly differ (the CFG-01 rule: shared settings live in one place).
- **What `validate` does.** At startup, Hibernate checks that every entity has its table and columns with compatible types. If not, the application stops with a message naming the missing column. It never changes the database.
- **Dev:** `ddl-auto: update` and `show-sql: true` are gone. SQL is still visible, through `logging.level.org.hibernate.SQL: debug`. Unlike `show-sql`, that goes through the logging system, so it can be filtered and formatted.
- **Prod:** `ddl-auto: update`, `show-sql: true` and `format_sql` are gone. The prod file now only pins the API docs to off.
- **Test:** `create-drop` is gone. Tests now build the database exactly like production: Flyway runs `V1`, Hibernate validates.

#### 4. "Entities name the same constraints, foreign keys and indexes; users.role_id is NOT NULL"

- `@UniqueConstraint(name = ...)`, `@ForeignKey(name = ...)` and `@Index(name = ...)` in the entities use the same names as the SQL. `validate` doesn't check names, but the entities stay an accurate description of the schema, and anyone reading an entity sees the same names as in error messages.
- `Role.name` and `Permission.name` moved from `@Column(unique = true)`, which gets a random name, to named `@UniqueConstraint`s.
- **`users.role_id NOT NULL`.** Since PER-02, `User`'s constructor requires a role, but the column allowed `NULL`. Now the mapping (`optional = false`, `nullable = false`) and the database agree.

#### 5. "MigrationTest"

| Test | What it proves |
|---|---|
| `everyMigrationIsAppliedSuccessfully` | `flyway_schema_history` lists version 1, and no migration failed |
| `theDatabaseRefusesAnEmailThatIsNotNormalized` | A raw `INSERT` of `Mixed.Case@Example.org` fails on `ck_users_email_normalized` |
| `aRoleStillAssignedToAUserCannotBeDeleted` | Deleting `ADMIN` fails on `fk_users_role` |
| `deletingARoleDeletesItsGrants` | After deleting a test role, it has no grants left (`on delete cascade`) |

There's no separate "Hibernate accepts the schema" test, because every `@SpringBootTest` already proves it: with `validate`, the application context wouldn't start otherwise. `RolePersistenceTest`, `UserPersistenceTest` and `AuditingTest` now check sequence names, columns and types on the **migrated** schema, no longer on Hibernate's generated one.

#### 6. "README: Database migrations section"

How to add `V2__...` (and change the entity in the same commit), why an applied migration must never be edited, why seed data isn't in migrations, and what to do with an old local database.

### Decisions

- **Hand-written `V1`, with Hibernate's export as a checklist.** A raw export would carry random constraint names, no indexes and no delete rules.
- **No `baselineOnMigrate`.** It tells Flyway "this non-empty database is already at version 1". No environment has data to keep, and turning it on could make Flyway accept a database with the wrong schema without complaint.
- **`open-in-view: false` isn't here.** It's a request-handling setting, not a schema one, and it belongs to BUG-04 (stage A6).
- **Flyway's `clean` stays disabled** (the Spring Boot default), so no command can wipe a database through the application.

### ⚠️ What you must do locally (one last time)

A database created earlier by `ddl-auto` has tables but no `flyway_schema_history`. Flyway refuses to guess and startup stops with *"Found non-empty schema(s) without schema history table"*. Recreate it once:

```bash
docker compose down -v
docker compose up -d --wait
```

From now on, schema changes arrive as migrations, so these resets are over.

### What's next

PER-04, the last step of stage A3.

---

## PER-04: Transaction boundaries

> Stage A3 of the back-end plan (section 8), the fifth and last persistence step. Done in `c4abc23` (2026-12-23). 8 files, +157 / −13 lines. Full build: 171 tests pass (165 before + 6 new), then the formatting check. **This completes stage A3.**

### Background

A **transaction** groups database operations so they all succeed or all fail, and so the data a method reads doesn't change under it halfway. In Spring, `@Transactional` on a public service method opens one when the method starts and commits it when it returns (or rolls it back if it throws).

Part of PER-04 was already done before this step: no `jakarta.transaction.Transactional` import was left, and `AuthenticationService` no longer used `UserRepository` directly. This step closes the rest.

### The problem

| Problem | Where | What could go wrong |
|---|---|---|
| Write methods without a transaction | `UserService.saveUser` | The duplicate-email check and the insert ran as two separate operations. Two requests at the same time could both pass the check; the second insert then hits the unique constraint as an unexpected error instead of a clean "email already exists" |
| Read methods without a transaction | `UserService.findById`, `PermissionService` | Each repository call got its own short transaction, and lazy relations loaded later fail outside it. `readOnly = true` also lets Hibernate skip dirty checking (comparing every loaded entity before commit), which saves work |
| An unused `saveUser(User)` | `UserService` | It saved any `User` object as given, bypassing the duplicate check and the password hashing of the real method. Unused today, an easy trap tomorrow |
| One check and one insert per permission | `PermissionInitializer` | At every startup: an `existsByName` query per declared permission, then one `INSERT` per missing one. 12 permissions today, and it grows with every feature |
| Inserts never batched | Hibernate configuration | PER-02 switched every table to sequences so inserts *could* be batched, but batching was never switched on, so `saveAll` still sent one statement per row |
| No rule against regressions | — | Nothing stopped someone from importing the Jakarta annotation again, or from putting `@Transactional` on a controller |

### The commit, explained point by point

#### 1. "UserService: saveUser is @Transactional, findById is read-only; remove the unused saveUser(User)"

- **`saveUser` in one transaction.** The check (`existsByEmail`), the role lookup and the insert now share one transaction. If anything throws, nothing is saved. The unique constraint `uk_users_email` (ARC-04) remains the final guard for two requests racing each other; the transaction makes the method's own steps consistent.
- **`findById` read-only.** It only reads, so `readOnly = true` tells Hibernate and the PostgreSQL driver there's nothing to flush or write.
- **`saveUser(User)` deleted.** Nothing called it (checked with a search over `src`). A service method should protect its aggregate's rules; one that saves whatever it's given doesn't. `saveUser(CreateUserRequestDTO)` stays: step 1.6 (`POST /users`) rewrites it.

#### 2. "PermissionService: read-only transactions"

`@Transactional(readOnly = true)` on the **class** applies to every public method. That fits this service: permission rows are written only by the startup sync, never through it. `RoleService.save` and `updateRole` call `findByNameIn` (through `resolvePermissions`) inside their own write transaction. Spring's default propagation (`REQUIRED`) makes the inner call join the outer transaction, so the read-only marker doesn't interfere with the role write.

#### 3. "PermissionInitializer: one findAllNames() query and one saveAll"

```java
Set<String> existing = permissionRepository.findAllNames();   // select p.name from Permission p
List<Permission> missing = declared.stream()
        .map(PermissionDefinition::value)
        .distinct()
        .filter(name -> !existing.contains(name))
        .map(Permission::named)
        .toList();
permissionRepository.saveAll(missing);
```

- **`findAllNames()`** is a JPQL query that returns only the `name` column, so no entity is loaded or tracked.
- **The difference is computed in memory.** `distinct()` guards against the same name being declared twice in code.
- **`saveAll` once.** With batching on (point 4), the missing permissions go to the database in one batch. On a database where everything exists, startup does a single read.
- The method stays `@Transactional`, so a failure halfway inserts nothing.
- The build log shows both cases: a fresh database logs "12 declared in code, 12 created", the second run "0 created".

#### 4. "JDBC batching in every profile"

```yaml
spring.jpa.properties.hibernate:
  jdbc.batch_size: 50
  order_inserts: true
  order_updates: true
```

- **`batch_size: 50`** lets Hibernate send up to 50 `INSERT`/`UPDATE` statements in one round trip. 50 matches `allocationSize = 50` of the sequences, so one id block fills one batch.
- **`order_inserts` / `order_updates`** group statements by table. Without them, saving a role and its grants alternates `role`, `role_permission`, `role`… and each table switch ends the batch.
- **Why it only works now.** With `IDENTITY` ids (what `Role` used before PER-02), Hibernate must run each insert alone to learn the id, so batching is impossible. PER-02 removed that obstacle; this switches the benefit on.
- In `application.yml`, so every profile gets it (dev's `format_sql` is merged with it, not replaced).

#### 5. "ArchitectureTest: no jakarta Transactional, no @Transactional on controllers"

| Rule | What it stops | Why |
|---|---|---|
| `onlySpringTransactionalIsUsed` | Any dependency on `jakarta.transaction.Transactional` | The Jakarta annotation has no `readOnly` and different rollback rules. Two annotations with the same name and different behaviour is a classic source of bugs, and the IDE often offers the wrong import first |
| `controllersAreNotTransactional` | `@Transactional` on a controller class **or method** | A transaction belongs to the service method that owns the work. On a controller, it would stay open during JSON serialization and hide lazy-loading bugs. It complements the ARC-02 rule "controllers don't use repositories" |

The second rule checks both `beAnnotatedWith` (class level) and "depends on `Transactional`" (which ArchUnit also reports for method-level annotations). **Both rules were tested by breaking them:** both annotations were added to `UserController` temporarily, each rule failed with its message, and the file was restored unchanged.

#### 6. The tests

| Test | Type | What it proves |
|---|---|---|
| `PermissionInitializerTest` (3 tests) | Unit, mocked repository, real `PermissionRegistry` | Only the missing permission is saved; nothing new when everything exists; every declared permission once on an empty database. Each test ends with `verifyNoMoreInteractions`: exactly one `findAllNames` and one `saveAll`, so a per-row `existsByName` or `save` would fail it |
| `JdbcBatchingTest` (1 test) | Spring Boot + Postgres | The three batching settings really reach Hibernate's `EntityManagerFactory` (a typo in the YAML key would be silently ignored otherwise) |
| `ArchitectureTest` (+2 rules) | ArchUnit | See point 5 |

### Decisions

- **Startup initializers keep their own `@Transactional`.** Each one is a single unit of work that must succeed or fail as a whole. They're in `bootstrap/`, not controllers, so the new rule doesn't apply to them.
- **Class-level `readOnly` only on `PermissionService`**, where every method reads. `UserService` and `RoleService` mix reads and writes, so they're annotated per method.
- **`open-in-view: false` is still not set.** It's part of BUG-04 (stage A6), which also fixes the principal and filter issues it would expose.

### Stage A3 in summary

| Step | Commit | What it gave the boilerplate |
|---|---|---|
| PER-02 | `166271b` | One id strategy, safe equality, unique grants, optimistic locking |
| BUG-01 improvements | `bbbeda6` | `AuditableEntity`: `Instant` times, authors, a controllable clock |
| ARC-04 | `bed3daf` | A clean `User`: normalized email, one password policy, evolvable hashing |
| PER-01 | `f79c327` | Flyway owns the schema; Hibernate only validates |
| PER-04 | `c4abc23` | Transactions at service boundaries, batched writes, rules that keep it so |

### What's next

Stage A4, one error contract: BUG-11, then ERR-01.

---

## BUG-11: Business failures as domain exceptions

> Stage A4 of the back-end plan (section 8), the first error-contract step. Done in `157a6d5` (2026-12-23). 11 files, +309 / −26 lines. Full build: 181 tests pass (171 before + 10 new), then the formatting check.

### The problem

`GlobalExceptionHandler` turns each exception type into a status and a body. Exceptions it doesn't recognise fall into the catch-all handler and become **500 "Internal server error"**. Several expected business failures were thrown with types it didn't recognise, or with types whose message isn't safe to return:

| Where | Thrown | Client got | Should be |
|---|---|---|---|
| `UserService.saveUser`, duplicate email | `IllegalArgumentException("Email already exists")` | 500 | 409 |
| `UserService.findById`, unknown id | `IllegalArgumentException("User not found")` | 500 | 404 |
| `MailService`, mail can't be built | `RuntimeException(e)` | 500 (the 503 mail handler only matched `MessagingException`, now wrapped) | 503 |
| `RoleService`, `UserService` profile | JPA's `EntityNotFoundException` / `EntityExistsException` | 404 / 409 with the exception's message | 404 / 409, but… |

The last row worked, but by accident: the handler returned `exp.getMessage()` because our services wrote that message. **Hibernate throws the same types itself**, for example `Unable to find com.association.assofin.role.entity.Role with id 5`. That message would have reached the client, revealing class names and the package structure. The handler even had a `TODO(BUG-11/ERR-01)` saying so.

Why it matters: a 500 tells the client "the server is broken, retry later", so the front end can't show "this email is already used". It also pollutes the error logs with stack traces for normal situations, which hides the real bugs.

### The commit, explained point by point

#### 1. "New BusinessException, ResourceNotFoundException (404), ResourceAlreadyExistsException (409)"

```java
public abstract class BusinessException extends RuntimeException {
    private final BusinessErrorCodes code;
    protected BusinessException(BusinessErrorCodes code, String message) { ... }
}

public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String message) { super(ENTITY_NOT_FOUND, message); }
}
```

- **Abstract base, concrete subclasses.** Code throws a meaningful type (`ResourceNotFoundException`), never the base. A new kind of failure is a new subclass with its catalog code; nothing else changes.
- **It carries its catalog entry.** The status (404, 409) isn't written anywhere else: it comes from `BusinessErrorCodes.getHttpStatus()`.
- **The message is a contract.** It goes to the client as is, so the Javadoc says: write it for a user, never put SQL, class names or other users' data in it. Both arguments are `requireNonNull`.
- **Unchecked** (`RuntimeException`), like every Spring exception, so it rolls back the transaction by default (PER-04) and doesn't clutter signatures.
- **Where it lives:** `shared/error`, next to the catalog and the handler. Features depend on `shared`, never the other way (ARC-02 rule).
- **Why only two subclasses.** They cover every case in the code today. The feature freeze says: don't add `InvalidActivationTokenException` for a feature that no longer exists, or a `BusinessRuleViolationException` nobody throws yet.

#### 2. "One handler takes the status from the code"

```java
@ExceptionHandler(BusinessException.class)
public ResponseEntity<ExceptionResponse> handleBusiness(BusinessException exp) {
    return build(exp.getCode(), exp.getMessage());
}
```

Spring picks the closest matching handler, so every subclass, present and future, lands here. `build` uses the catalog entry for both the status and `businessCode`, so a handler can no longer return a status that contradicts the catalog (one of the ERR-01 complaints).

#### 3. "UserService: duplicate email and unknown id are now 409 and 404"

- Duplicate email → `ResourceAlreadyExistsException("A user with this email already exists")`.
- Unknown id → `ResourceNotFoundException("User with id 42 not found")`.
- Profile lookup → `ResourceNotFoundException("User not found")`, without the email in the message. The email comes from the caller; echoing input back in error messages is a habit worth avoiding.
- **Why 409 and not a silent success.** The prompt suggested hiding duplicates (a 202 either way) to stop account enumeration, which is when an outsider learns which emails have accounts. That mattered for self-registration, which Phase 1 removed. Creating users is admin-only, and an admin may see which accounts exist. A comment in the code records this.

#### 4. "RoleService: the JPA exceptions it threw are replaced"

Its six throws (`findByName`, `findById`, `save`, `updateRole` twice, `resolvePermissions`) now use the two domain exceptions. The client sees the same status codes and messages as before, but they no longer depend on the JPA handlers returning `getMessage()`.

#### 5. "JPA's own exceptions return only the catalog text"

The `EntityNotFoundException` and `EntityExistsException` handlers stay, because Hibernate can still throw them (for example when a lazy reference points to a deleted row). They now log the type at debug level and return the catalog description ("Entity does not exist"), **never the message**. The test sends a message with `SECRET-DETAIL` and the full class name and checks neither appears in the response.

#### 6. "MailService: RuntimeException replaced by MailPreparationException"

- `MessagingException` is checked, so `MailService` had to wrap it, and it used a plain `RuntimeException`.
- Now it throws Spring's own `MailPreparationException` (a subclass of `MailException`, which `JavaMailSender.send` already throws for delivery failures).
- The mail handler now covers `MessagingException` **and** `MailException`: 503 `MAIL_SERVICE_UNAVAILABLE`, an `errorId`, and the SMTP details only in the log.
- `sendAccountActivationEmail` is `@Async` and unused today (BUG-06). Once the method runs synchronously in a request (an invitation email, for example), its failure becomes a proper 503.

#### 7. "ArchitectureTest: services and controllers may not throw generic exceptions"

```java
noClasses().that().resideInAnyPackage("..service..", "..controller..")
        .should().callConstructorWhere(<RuntimeException, IllegalArgumentException,
                                        EntityNotFoundException, EntityExistsException>)
```

- It checks **constructor calls**, so it catches `throw new IllegalArgumentException(...)` whatever the method.
- **`IllegalStateException` stays allowed.** It means "this can't happen": a bug, for which 500 is the honest answer. `AuthenticationService` uses it when login returns an unexpected principal type.
- **Startup code isn't covered**, on purpose: `*Properties` classes and `bootstrap/` initializers stop the application on bad configuration, and `IllegalArgumentException`/`IllegalStateException` are correct there. The issue's correction says the same.
- **Tested by breaking it:** `IllegalArgumentException` was put back into `UserService.saveUser` temporarily, the rule failed naming that method, and the file was restored.

#### 8. The tests

| Test | Type | What it proves |
|---|---|---|
| `RoleErrorsTest` (3 tests) | Real HTTP on Postgres, `@WithMockUser` with the role permissions | Creating `ADMIN` again → 409 with the message; updating role 999999999 → 404; granting `no::such` → 404 |
| `UserServiceTest` (3 tests) | Unit, mocked repository | Duplicate email (given as `" Jane@Example.ORG"`, so normalization is checked too) → `ResourceAlreadyExistsException`, nothing saved; unknown id → 404 message; unknown profile → "User not found", no email echoed |
| `GlobalExceptionHandlerTest` (+3 tests) | MockMvc with the test-only `ThrowingController` | Business exceptions take status and code from the catalog; Hibernate-style JPA messages never leak; Spring `MailSendException` → 503 without SMTP details |

### Decisions

- **The response format doesn't change** (`businessCode`, `exceptionDec`, `errorMessage`). Switching to RFC 9457 `ProblemDetail` with stable string codes is ERR-01. BUG-11 makes every business failure go through one handler and the catalog, so ERR-01 changes the format in one place.
- **An unknown permission in a role request stays 404.** That was the existing behaviour. Whether it should be 400 (the request is invalid) is a contract decision for ERR-01.
- **No `EmailAlreadyUsedException`.** A generic "already exists" with a clear message covers it, and keeps the hierarchy small.

### What's next

ERR-01: one standard error format (RFC 9457 Problem Details), stable string codes, the `exceptionDec` typo, shared security handler bodies, and the Angular interceptor. It finishes stage A4.

---

## ERR-01: One error format, RFC 9457 Problem Details

> Stage A4 of the back-end plan (section 8), the second and last error-contract step. Done in `ae36534` (2026-12-23), back end and front end in one commit. 17 files, +604 / −277 lines. Full build: 185 tests pass (181 before + 4 new), then the formatting check. The front end is type-checked with `tsc`; its tests can't run until FE-09 is fixed. **This completes stage A4.**

### The problem

The API returned errors in a home-made format, `ExceptionResponse`:

```json
{ "businessCode": 304, "exceptionDec": "Login and / or password is incorrect",
  "errorMessage": "...", "validationErrors": ["..."], "errors": {"email": "..."} }
```

| Problem | Why it hurt |
|---|---|
| Numeric codes such as 304, 404, 409, 500 | They look like HTTP statuses but aren't (`304` meant "bad credentials", not "Not Modified"). Clients had to keep a lookup table |
| `exceptionDec` | A typo frozen into the public API |
| Two validation shapes | A list of messages without field names, plus a map `field → "msg1; msg2"`. A form couldn't show two errors for one field separately |
| No time, no request path | A bug report saying "I got an error" couldn't be matched to anything |
| Not a standard | Every client, test and tool needed to learn this one format. HTTP already has a standard for error bodies |
| The security layer built its own bodies | The 401 and 403 handlers repeated the construction by hand, so they could drift from the rest |
| Undocumented | The OpenAPI spec didn't describe any error response |
| The front end didn't read it | The login page read `err.error?.message`, a field that never existed in any version |

### What RFC 9457 is

RFC 9457, "Problem Details for HTTP APIs" (it replaced RFC 7807), is the IETF standard for error bodies. It defines the media type `application/problem+json` and five members: `type`, `title`, `status`, `detail`, `instance`. An API may add its own members ("extensions"). Spring has native support (`ProblemDetail`), and its own built-in errors (404, 405, malformed JSON…) already use it.

### The new format

```json
{
  "type": "about:blank",
  "title": "Entity does not exist",
  "status": 404,
  "detail": "Role with id 5 not found",
  "instance": "/api/v1/roles/5",
  "code": "ENTITY_NOT_FOUND",
  "timestamp": "2026-12-23T21:00:00.123456Z",
  "errorId": "…",
  "errors": [{ "field": "email", "message": "must be a well-formed email address" }]
}
```

| Member | Source | Rule |
|---|---|---|
| `type` | Always `about:blank` | The standard's default: "no extra semantics beyond the status". We use `code` for that instead of inventing URLs |
| `title` | The catalog's description | Fixed per code: the same text for every occurrence |
| `status` | The HTTP status | Repeated in the body, as the standard asks, for logs and proxies that lose the status line |
| `detail` | Our code | What happened this time, written for the user. Never an exception's raw message |
| `instance` | The request path | Which request failed |
| `code` | The catalog constant's name | **The stable identifier.** Clients branch and translate on it, never on the text |
| `timestamp` | The shared `Clock` (BUG-01 improvements) | When it happened, in UTC |
| `errorId` | A random UUID, 5xx only | The same id is in the server log, so support can find the stack trace |
| `errors` | Validation only | One `{field, message}` per failure; `field` is absent for a rule on the whole object. The rejected value is never included |

### The commit, explained point by point

#### 1. "Every error response is application/problem+json" (`ProblemDetails`)

`shared/error/ProblemDetails` is the only place that builds a problem. It has four entry points: `create(code, detail, path)`, `create(status, code, detail, path)` (a framework 4xx keeps its own status, such as 413), `serverError(...)` (adds `errorId`), and `validation(errors, path)`. It sets `type` explicitly to `about:blank`, because in this Spring version an unset type is `null`, and the hand-written 401/403 bodies would otherwise lack it. The class's Javadoc shows the full format, so it's documented where it's built.

#### 2. "BusinessErrorCodes: numeric codes removed; the constant name is the code"

- `ENTITY_NOT_FOUND` was `(404, NOT_FOUND, "…")`; it's now `(NOT_FOUND, "…")`, and its `code` is simply `"ENTITY_NOT_FOUND"`.
- **Why the name.** It's already unique, readable in logs, and checked by the compiler. A separate string field could drift from the name.
- **"Never rename a constant"** is now the rule written in the class, because the name is part of the API.
- **Six unused entries removed**: `NO_CODE`, `BAD_REQUEST_BUS`, `INCORRECT_CURRENT_PASSWORD`, `NEW_PASSWORD_DOES_NOT_MATCH`, `ACCOUNT_LOCKED`, `ACCOUNT_DISABLED`. Nothing threw them (a locked account answers `BAD_CREDENTIALS` on purpose, to prevent account enumeration), and a catalog should list what the API can really return. Removing them now costs nothing, because no client has used the codes yet.
- **The name `BusinessErrorCodes` stays.** The prompt calls it `ErrorCode`; renaming would touch every handler and test for no behaviour change.

#### 3. "FieldViolation makes validation errors a list of {field, message}"

```java
@JsonInclude(NON_NULL)
public record FieldViolation(@Nullable String field, String message) {}
```

A list of objects is what form libraries expect: each field error is separate, so two rules failing on `password` give two entries instead of `"msg1; msg2"`. The old duplicated `validationErrors` list is gone. Class-level rules ("passwords must match") have no `field`.

#### 4. "GlobalExceptionHandler returns ProblemDetail everywhere and enriches Spring's own ProblemDetail"

- Every `@ExceptionHandler` now returns `ResponseEntity<ProblemDetail>` and receives the request, to fill `instance`.
- **Framework errors.** `ResponseEntityExceptionHandler` (the parent class) already builds a `ProblemDetail` for Spring's own exceptions. The old `handleExceptionInternal` threw that away and rebuilt an `ExceptionResponse`. The issue's correction said to stop converting, so it now keeps Spring's status and its client-safe `detail` (e.g. "Method 'PUT' is not supported"), and adds `code`, `timestamp` and `instance`.
- **What didn't change:** 5xx details are still replaced by "An unexpected error occurred" plus an `errorId`; exception messages from libraries never reach the client; a locked or disabled account still gets exactly the same body as a wrong password (the test compares the bodies, ignoring only `timestamp` and `instance`).
- **Why not `spring.mvc.problemdetails.enabled=true`.** That property registers Spring's own handler. Ours already extends the same parent, so both would compete. The correction said so.

#### 5. "The security entry point and access-denied handler share ProblemDetailWriter"

The 401 (`RestAuthenticationEntryPoint`) and 403 (`RestAccessDeniedHandler`) run in the security filter chain, **before** Spring MVC, so `GlobalExceptionHandler` can't answer for them. Each used to build its body by hand. Now both call `ProblemDetailWriter.write(request, response, code, detail)`, which uses the same `ProblemDetails` builder and writes the result with the `problem+json` content type. The 401 handler still clears the JWT cookie first.

The writer serializes through `ProblemDetails.toMap(...)`, a flat map, because Spring MVC's special `ProblemDetail` converter isn't involved at that stage.

#### 6. "OpenAPI: ProblemDetail schema listing every code, 4XX/5XX responses on every operation"

A generated OpenAPI document showed springdoc doesn't infer error responses from `@RestControllerAdvice` here: no `ProblemDetail` schema, and only the success response on each operation. `shared/error/ProblemDetailsOpenApi` is an `OpenApiCustomizer` that:
- adds a `ProblemDetail` schema, whose `code` property is an **enum generated from `BusinessErrorCodes`**, so the documentation can't miss a code;
- adds a `FieldViolation` schema;
- adds `4XX` and `5XX` responses, with that schema as `application/problem+json`, to every operation. OpenAPI 3 allows these status ranges. They're accurate for every endpoint, whereas listing 404 or 409 everywhere wouldn't be.

It only affects the documentation, which stays off outside dev (SEC-05).

#### 7. "ExceptionResponse deleted, and the exceptionDec typo with it"

Nothing uses it any more. The prompt also asked to rename the `handler` package; ARC-02 had already moved it to `shared/error`.

#### 8. The front end

| File | Change |
|---|---|
| `core/models/api-problem.ts` (new) | `ApiProblem` (the TypeScript shape of the format), `isApiProblem` (a type guard), `toApiProblem` (accepts an `HttpErrorResponse` or an already unwrapped body, returns `null` for network errors) |
| `core/models/api-problem.spec.ts` (new) | Recognizes a problem and rejects the old format; reads from both inputs; `null` for a network error |
| `error-interceptor.ts` | 400 shows the server's `detail`; 500/503 show "Reference: `errorId`" so users can quote it |
| `login-page.ts` | Branches on `code === 'BAD_CREDENTIALS'` and shows a "Login failed" toast. The interceptor deliberately shows nothing on 401 (every expired session is a 401), so the page notifies that one case itself, and the user never gets two toasts for the same failure |

**About the login notification.** The first version of this change removed the old `this.notificationService.show(err.message)`, because it was broken: `show()` expects toast options, not a string, and `err` (the body rethrown by `ApiService`) has no `message`. The review spotted that `login-page.html` never displays the `errorMessage` signal either, so removing the toast left a failed login with **no feedback**. The toast was restored with a correct call. Displaying `errorMessage` inline is added to FE-09's checklist.

**Verification.** The front end doesn't compile (FE-09: template errors in the login components), so `ng test` and `ng build` can't run. The TypeScript itself was checked with `tsc -p tsconfig.app.json` and `tsc -p tsconfig.spec.json`, both clean, because the FE-09 errors come only from Angular's template compiler.

#### 9. The tests

| Test | What it proves |
|---|---|
| `everyErrorIsAProblemDetailWithCodeTimestampAndInstance` | The full shape for a business error: `problem+json` content type, all members, an ISO timestamp, no `errorId`/`errors`, and none of the old fields |
| `frameworkErrorsUseTheSameFormat` | A Spring 405 gets `code`, `instance` and `timestamp` too |
| `validationErrorsAreAListOfFieldAndMessage` | Two invalid fields give exactly two `{field, message}` entries |
| `theErrorFormatIsDocumented` (`ApiDocsExposedTest`) | The OpenAPI document has `ProblemDetail` with the codes, `FieldViolation`, and `4XX`/`5XX` responses on `POST /roles` |
| 401 and 403 tests (changed) | The security handlers' bodies have the same content type, `status`, `title`, `instance` and `timestamp` |
| ~30 existing assertions | Moved from `businessCode`/`errorMessage` to `code`/`detail`, so 400, 401, 403, 404, 405, 409, 415, 500 and 503 are all checked in the new format |

### Decisions

- **No server-side translation (prompt step 3).** The front end has no i18n library or language files yet, so there's nothing to "match". With a stable `code`, the client can translate (`ENTITY_NOT_FOUND` → its own text in French or Arabic), which works without the server knowing the user's language. `MessageSource` can be added later for `detail` if needed.
- **`errorId` on 5xx only, no `traceId` yet.** A request id on every response, also in every log line, is LOG-01's job. When it lands, `errorId` becomes that id.
- **`type` stays `about:blank`.** Per-error type URLs would need pages to point to; `code` already identifies the error.
- **Errors raised before Spring MVC** (for example the firewall rejecting `;` in a URL) still get Spring Boot's `/error` body. They're rare, contain no internals, and changing them means replacing Boot's error controller. Left for later.
- **One commit for both sides**, as the issue's correction recommended: the front end wasn't reading the old format, so nothing breaks in between.

### What you can do now

- In dev, open Swagger UI: every operation shows the `4XX`/`5XX` responses and the `ProblemDetail` schema with all codes.
- When the front end compiles (FE-09), run `ng test` to execute `api-problem.spec.ts`, and try a wrong password: one "Login failed" toast.

### Stage A4 in summary

| Step | Commit | What it gave the boilerplate |
|---|---|---|
| BUG-11 | `157a6d5` | Business failures as domain exceptions, statuses from the catalog, no generic exceptions in services |
| ERR-01 | `ae36534` | One standard error format everywhere, stable codes, documented in OpenAPI, read by the front end |

### What's next

Stage A5, extensible authorization: ARC-01 (self-registering permissions), BUG-09, BUG-10, PER-03.

---

## ARC-01: Self-registering permissions, one format

> Stage A5 of the back-end plan (section 8), the first step. Done in `327c94b` (2026-12-24), back end and front end in one commit. 29 files, +485 / −150 lines. Full build: 200 tests pass (185 before + 15 new), then the formatting check. The front end is type-checked with `tsc`.

### The problem

Permissions are the strings Spring Security checks (`hasAuthority("role:read")`), stored in the `permission` table and granted to roles. Before this commit:

| Problem | Why it hurt |
|---|---|
| `PermissionRegistry` listed every feature's enum by hand | Adding a feature meant editing central code. `UserPermissions` had been added exactly that way. It broke the Open/Closed principle, and it made `permission` depend on the features that depend on it: the only cycle ArchUnit had to ignore (left by ARC-02) |
| `ProductPermissions` in `src/main` ("only for test") | A fake feature shipped to production and seeded four real `product::*` rows, granted to ADMIN |
| `PermissionExpressions` | One hand-written method per permission (`roleRead()`, `roleCreate()`…), called by SpEL as `@permissions.roleRead()`. A typo in the SpEL string was only found at runtime |
| Two formats | The back end wrote `role::read`, the front end `user:read`. A permission check in Angular could never match what the back end sent |
| `PermissionDefinition` in `permission/entity` | It isn't an entity; and every feature had to import the `permission` feature to declare its permissions |

### The commit, explained point by point

#### 1. "Each feature contributes its permissions with a PermissionProvider bean"

`shared/security/permission` now holds the contract every feature uses:

| Type | Role |
|---|---|
| `PermissionDefinition` | Moved here from `permission/entity`. One permission: `value()`. Also holds the format as a constant |
| `PermissionProvider` | New. `List<? extends PermissionDefinition> permissions()`. Each feature declares one bean of this type |
| `RequiresPermission` | New. The annotation for endpoints (point 4) |

Role and user each got a five-line `@Component` provider returning `List.of(RolePermissions.values())`. `PermissionRegistry` takes `List<PermissionProvider>` in its constructor (Spring injects every bean of that type) and flattens them. It no longer imports `role` or `user`.

**Why a bean, not classpath scanning.** Spring already finds beans; a scan for enums implementing an interface would be a second, hidden discovery mechanism. A provider is explicit, testable (the tests pass lambdas), and a feature can be switched off by not loading its bean.

**Why `shared`.** Features may depend on `shared`, but not on each other in a circle. With the contract in `shared`, both `role` and `permission` depend only on `shared`, and the cycle disappears.

#### 2. "The registry stops the startup on a value outside <domain>:<action> or declared twice"

The registry checks once, in its constructor:
- each value matches `[a-z][a-z0-9-]*:[a-z][a-z0-9-]*` (e.g. `role:read`, `bank-account:export`);
- no value is declared by two enums.

Either mistake throws `IllegalStateException`, so the application doesn't start. Without it, a typo such as `Role:Read` or an old `role::read` would quietly create a new row that no endpoint checks.

#### 3. "One format, role:read. V2 renames the existing rows in place"

- **Why single colon.** The front end already used it; it's the common convention (`domain:action`, as in OAuth scopes); and the issue suggested it.
- **The enums** now say `"role:read"`, through `Names` constants (point 4).
- **Existing databases** have `role::read` rows. `V2__permission_names_single_colon.sql` runs `update permission set name = replace(name, '::', ':')`. `role_permission` points to `permission.id`, not to the name, so **every grant survives**. It also sets `updated_at`/`updated_by = 'flyway:V2'` for the audit trail.
- **V1 is untouched.** Its comment still says `'role::read'`, but changing any byte of an applied migration changes its checksum, and Flyway refuses to start.
- On a fresh database V2 has nothing to do: the rows are created afterwards by `PermissionInitializer`, already in the new format.

#### 4. "@RequiresPermission replaces the per-permission PermissionExpressions bean"

```java
// before
@PreAuthorize("hasAuthority(@permissions.roleRead())")
// after
@RequiresPermission(RolePermissions.Names.READ)
```

- `RequiresPermission` is itself annotated `@PreAuthorize("hasAuthority('{value}')")`. Spring Security replaces `{value}` with the annotation's value, thanks to one bean in `SecurityConfig`: `AnnotationTemplateExpressionDefaults` (declared `static`, as Spring Security recommends, so it exists before method security is set up).
- **Why `Names` constants.** An annotation value must be a compile-time constant, and an enum constant (`RolePermissions.READ`) isn't a `String`. Each enum now has a nested `Names` class with `public static final String READ = "role:read"`, and the enum is built from them, so the two can't differ. A typo (`Names.RAED`) is a compile error.
- `PermissionExpressions` is deleted: new permissions need no new method.
- The issue's other option, a custom `AuthorizationManager`, would be more code for the same result.

#### 5. "ProductPermissions deleted from src/main; a test-only example"

`ProductPermissions` and the `products` package are gone. The startup log now says "8 declared in code" (role and user, 4 each) instead of 12. `src/test/.../permission/ExampleInvoicePermissions` shows the pattern (enum with `Names`) and is used by the registry tests. The step-by-step example is also in `PermissionProvider`'s Javadoc.

#### 6. "PermissionInitializer logs database permissions no longer declared in code"

At startup the initializer already reads every existing name. It now also computes the names that exist in the database but not in code, and logs them as a WARN. **It never deletes them**: a role may still be granted one, and deleting a permission (and its grants) is a decision for a reviewed Flyway migration, not for a restart. On an existing dev database the old `product:*` rows show up there.

#### 7. "Angular AppPermission lists exactly the back end's permissions"

`AppPermission` now has `role:read|create|update|delete` and `user:read|create|update|delete`, the back end's exact strings. The fictional `invoice:*` entries are gone. A comment says to keep it in sync with the two enums. Generating the union from the API (the prompt's "ideally") needs an endpoint or a generated client; it's left to FE-05.

#### 8. The tests

| Test | What it proves |
|---|---|
| `PermissionRegistryTest` (11 cases) | The union of several providers, in order; no provider gives no permission; 7 malformed values (`role::read`, `Role:read`, `role`, `role:`, `:read`, `role:read:all`, `role read`) stop the startup; a duplicate stops the startup; hyphens and digits are allowed |
| `RequiresPermissionTest` | Every permission an endpoint requires (scanned from the MVC handler methods) is registered. An unregistered one would lock out everyone, ADMIN included, because ADMIN only receives registered permissions |
| `MigrationTest.v2Renames…KeepsTheGrants` | On a separate schema: migrate to V1, insert `role::read` with an ADMIN grant, migrate to the latest, check the name is `role:read` and the grant still joins. The schema is dropped afterwards |
| `PermissionInitializerTest.aPermissionRemovedFromCodeIsKeptNotDeleted` | A stale row produces no delete (the mock allows only the read and the batch insert) |
| `ArchitectureTest` | The cycle rule has **no exception** any more; a new rule forbids `permission` from importing `role`, `user` or `auth` |
| Existing security tests | `RoleErrorsTest` passes with the `role:create` authority, and the 403 test without it is still refused: `@RequiresPermission` resolves to the right string |

### Decisions

- **Rename, not dual format.** Accepting both `::` and `:` for a while would mean two strings per permission in the database. Nothing is deployed yet, so one migration is the simplest correct fix.
- **Providers are `@Component` classes**, not `@Bean` lambdas in a configuration class: one small, named, discoverable class per feature.
- **Fail fast in the registry** rather than a test: a mistake in a future feature is caught even by a project that has no such test.
- **The TS union stays hand-written** for now (FE-05).

### What you can do now

To add a feature with permissions, for example invoices:
1. `InvoicePermissions` enum implementing `PermissionDefinition`, with `Names` constants (`"invoice:read"`…).
2. `InvoicePermissionProvider` `@Component` returning `List.of(InvoicePermissions.values())`.
3. `@RequiresPermission(InvoicePermissions.Names.READ)` on the endpoints.

On the next start the rows are created and granted to ADMIN. Nothing else changes.

### What's next

BUG-09: `RolePageRequestDTO` has `@Min(20)` on `size` and primitive `page`/`size` that default to 0, so `GET /roles` without parameters is a 400.

---

## BUG-09: GET /roles works without parameters

> Stage A5 of the back-end plan (section 8), the second step. Done in `065ac4d` (2026-12-24), back end only. 12 files, +201 / −40 lines. Full build: 210 tests pass (200 before + 10 new), then the formatting check.

### The problem

```java
public record RolePageRequestDTO(@Min(0) int page, @Min(20) @Max(100) int size) {}
```

| Problem | Why it hurt |
|---|---|
| `int`, not `Integer` | A missing query parameter can't be "nothing" for a primitive: Spring binds it as `0` |
| `@Min(20)` on `size` | Probably meant as "default 20", but it's a **minimum**: `size=0` (what a missing parameter became) fails, and so does `size=10` |
| Together | `GET /roles` with no parameters was always **400**. Every test worked around it with `?page=0&size=20` |
| `@Valid @NotNull` on a query-bound record | `@NotNull` is meaningless there: Spring always creates the object |
| Sorting fixed to `id` | No way to list roles by name |
| `RolePageResponseDTO` | A page type usable only for roles; the next feature would copy it. No `totalPages` |

### The commit, explained point by point

#### 1. "Integer fields defaulted in a compact constructor"

```java
public RolePageRequestDTO {
    page = Objects.requireNonNullElse(page, 0);
    size = Objects.requireNonNullElse(size, DEFAULT_SIZE);   // 20
    sort = Objects.requireNonNullElse(sort, "id");
    direction = Objects.requireNonNullElse(direction, "asc");
}
```

A record's **compact constructor** runs whenever the record is created, including when Spring binds query parameters to it. A missing parameter arrives as `null` (possible now that the fields are `Integer`) and gets its default there. Bean Validation runs **after** construction, so it checks the final values: `page ≥ 0`, `1 ≤ size ≤ 100`. The constants `DEFAULT_SIZE` and `MAX_SIZE` give the numbers a name.

#### 2. "Sorting on whitelisted properties only, with id as a tie-breaker"

- `sort` accepts `id`, `name` or `createdAt`; `direction` accepts `asc` or `desc`. Both are checked with `@Pattern`, with a readable message ("must be one of: id, name, createdAt").
- **Why a whitelist.** Without it a client could sort on any entity property: an internal field, or an unindexed column that makes the database scan the whole table on every request.
- **Why the tie-breaker.** If two rows have the same sort value, SQL doesn't guarantee their order, so a row could appear on two pages, or on none. Adding `id` (unique) as a second key makes the order total. Sorting by `id` alone needs nothing more.

#### 3. "shared/web/PageResponse<T>"

```java
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
    public static <E, T> PageResponse<T> from(Page<E> page, Function<? super E, ? extends T> mapper) { ... }
}
```

- **Generic**, in `shared/web`: every future list endpoint returns the same shape, and the front end can have one paging component.
- **Why not return Spring Data's `Page`.** Its JSON form is an implementation detail that Spring itself warns about (it logs a warning and the shape changed between versions). Our record is a stable contract.
- `from(page, roleMapper::toDto)` maps each element with the one existing mapping method, inside the service's transaction. `RolePageResponseDTO` and `RoleMapper.toPageDto` are deleted.
- `totalPages` is new; a pager needs it.

#### 4. "@ParameterObject: Swagger shows the parameters"

Without it, springdoc documented the record as a single object parameter named `request`, which isn't how a client calls it. `@ParameterObject` lists `page`, `size`, `sort` and `direction` as separate optional query parameters; `@Schema` on each record component gives the description, default and allowed values. The pointless `@NotNull` is removed.

#### 5. "A query value that can't be converted answers invalid value"

Found while testing: `?page=abc` fails **before** validation, when Spring converts the text to `Integer`. That error's message is "Failed to convert property value of type 'java.lang.String' to required type 'java.lang.Integer'…", and it went straight into the response. `GlobalExceptionHandler` now checks `error.isBindingFailure()` and returns "invalid value" for those. It's the ERR-01 rule (no internals in responses), applied to a case it had missed.

#### 6. The tests

| Test | What it proves |
|---|---|
| `withoutParametersReturnsTheFirstPageOf20` | The bug itself: 200, page 0, size 20, `totalPages` present, ADMIN listed |
| `sizeAndPageAreApplied` | `size=1&page=1` gives one role on the second page, and at least two pages |
| `sortsByNameDescending` / `theDefaultOrderIsById` | The order really is applied |
| `anInvalidParameterIsA400NamingTheParameter` (6 cases) | `size=500`, `size=0`, `page=-1`, `sort=password`, `direction=sideways`, `page=abc`: each is `VALIDATION_FAILED` with the right `field`, and no message contains `java.` |
| `ApiDocsExposedTest` | The four parameters are documented and none is required |
| Existing tests | The `?page=0&size=20` workaround is removed from `GlobalExceptionHandlerTest`, `AuthCookieFlowTest` and `BootstrapInitializersTest`, as the issue's correction asked |

The paging tests never count roles exactly: other test classes add roles to the same database.

### Decisions

- **The record, not `Pageable`** (the prompt offered both). `Pageable` accepts any sort property, so it would need a separate whitelist, and springdoc documents it less precisely. The record keeps defaults, limits and allowed values in one file.
- **`size=500` is a 400, not capped to 100.** A silent cap returns fewer rows than asked, and the client can't tell why.
- **The N+1** (prompt step 4) is PER-03's job, at the end of stage A5.

### What's next

BUG-10: `UpdateRoleRequestDTO` has `@NotNull` on every field although the endpoint is `PATCH`; there's no DELETE endpoint and no protection of the system roles (ADMIN, USER).

---

## BUG-10: Role management, PATCH, DELETE and protected system roles

> Stage A5 of the back-end plan (section 8), the third step. Done in `4b16225` (2026-12-24), back end only. 15 files, +463 / −14 lines. Full build: 240 tests pass (210 before + 30 new), then the formatting check.

### The problem

| Problem | Why it hurt |
|---|---|
| **ADMIN could be renamed** through `PATCH /roles/{id}` | The worst one. After a rename no user holds `ADMIN`, so at the next start `AdminUserInitializer` tries to create the admin, finds the email already taken, and **the application doesn't start**. Anyone with `role:update` could do it, by mistake or not |
| ADMIN could be stripped of its permissions | Everybody is locked out until the next restart (`RoleInitializer` grants them back then) |
| `@NotNull` on every field of a PATCH body | PATCH means "change what I send". Forcing every field turned it into a PUT, and contradicted the service's own null checks |
| Role names not validated | Blank names were accepted, and `ROLE_MANAGER` became `ROLE_ROLE_MANAGER` once Spring Security added its prefix (gap left by BUG-03). `name().trim()` could throw a NullPointerException |
| No DELETE endpoint | Although the `role:delete` permission existed |

### The commit, explained point by point

#### 1. "Role names: UPPER_SNAKE, at most 50 characters, never ROLE_"

`role/dto/request/RoleNameRules` holds the rule once, used by both DTOs:

```java
static final String PATTERN = "^(?!ROLE_)[A-Z][A-Z0-9_]*$";
```

- `[A-Z][A-Z0-9_]*`: upper case letters, digits and `_`, starting with a letter. That's the style of `ADMIN`, `USER`, and of Spring's role names.
- `(?!ROLE_)`: a *negative lookahead*, "not followed by `ROLE_`". `User.getAuthorities()` adds the prefix once; a name that already has it would get two.
- At most 50 characters: a role name is a label, not a text.
- **No trimming any more.** The pattern refuses spaces, so `"  EDITOR "` is a 400 instead of being silently changed, and the `trim()` calls that threw on `null` are gone.

#### 2. "POST: permissions required but may be empty, no blank element"

```java
@NotNull Set<@NotBlank String> permissions
```

`@NotBlank` *inside* the type parameter is a container element constraint: it checks every element of the set. An empty set is fine (a role without permissions yet), a missing field isn't: the client must say what it wants.

#### 3. "PATCH: a missing field is unchanged, a present one is validated"

The `@NotNull` are gone; `name` keeps `@Size(min = 1, max = 50)` and the pattern. Bean Validation ignores `null` for those constraints, so "missing" passes and "present" is checked. `@Size(min = 1)` makes `""` a 400 rather than "unchanged". `permissions`, when present, replaces the whole set (replacing is clearer than add/remove operations in one PATCH).

#### 4. "DELETE /roles/{id}"

- Guarded by `@RequiresPermission(RolePermissions.Names.DELETE)` (ARC-01); returns **204 No Content**.
- **Refused while users hold the role**: 409 `RESOURCE_IN_USE`, "Role EDITOR is still assigned to 3 user(s); reassign them first". The alternatives were worse: deleting the users, or leaving them without a role (the column is `not null`).
- **How the holders are counted.** `RoleRepository.countUsersWithRole` is a JPQL query on `User`. Calling `UserRepository` from the role service would make `role` depend on `user`, while `user` already depends on `role` (`User` has a `Role`): ArchUnit's cycle rule would fail. JPQL names the entity as text, so there's no compile-time dependency. The foreign key `fk_users_role` still protects the data if two requests race.
- The role's grants are removed with it (`orphanRemoval`, and `on delete cascade` in the schema).

#### 5. "System roles: new system column"

- **Why a column, not just the name.** The issue asked for it, and it makes the rule visible in the data and in the API (`system: true` in `RoleResponseDTO`, so a UI can grey out Rename and Delete). Since a system role can't be renamed, the flag and the name never disagree.
- **`V3__role_system_flag.sql`** adds `system boolean not null default false` and sets it to `true` for the existing `ADMIN` and `USER` rows (with `updated_by = 'flyway:V3'`). On a fresh database there are no rows yet; `RoleInitializer` now creates both with the new factory `Role.system(name)`. API-created roles use `Role.named(name)`, so `system` can't be set from outside.
- **The rules, in `RoleService`:**

| Action | ADMIN | USER | Other roles |
|---|---|---|---|
| Rename | 409 | 409 | allowed |
| Delete | 409 | 409 | allowed if nobody holds it |
| Change permissions | 409 | **allowed** | allowed |

  ADMIN must always hold every permission (that's what `RoleInitializer` guarantees). USER is the default role for members, and choosing its permissions is exactly what an administrator should be able to do.
- **Sending the current values back is not a change.** A form usually sends the whole role. `{"name": "ADMIN", "permissions": [...all...]}` on ADMIN is a 200, not a 409. Only a real difference is refused.

#### 6. "BusinessRuleException and two new catalog codes"

- `PROTECTED_RESOURCE` (409, "The resource is protected") and `RESOURCE_IN_USE` (409, "The resource is still in use"). They're **generic on purpose**: any future feature with a protected or referenced resource (a closed financial year, an account with transactions) reuses them. The `detail` says which resource.
- `shared/error/BusinessRuleException(code, message)` is the reusable exception for "a rule refused this". Thanks to BUG-11 nothing else is needed: the handler takes the status from the code, and ERR-01's OpenAPI schema lists the new codes automatically.

#### 7. The tests

`RoleManagementTest` (29 cases, with all four role permissions; every test uses its own random role name, because the database is shared):

| Group | Cases |
|---|---|
| Create | 8 invalid names (`""`, `" "`, `editor`, `Editor`, `1EDITOR`, `MY ROLE`, `ROLE_EDITOR`, `EDITOR-X`); 51 characters; missing `permissions` (400) but `[]` accepted; a blank permission |
| PATCH | only the name changes; only the permissions change; `{}` changes nothing; 3 invalid present names; unknown id is 404; a taken name is 409 |
| DELETE | deleted (then 404 on a second delete); 409 `RESOURCE_IN_USE` with the exact message while a user (inserted with SQL) holds it; 403 without `role:delete` |
| System roles | ADMIN and USER can't be renamed or deleted; ADMIN can't lose its permissions; resending the current values is a 200; USER's permissions are editable (restored in a `finally`, because `BootstrapInitializersTest` expects USER without permissions) |

`MigrationTest.v3MarksTheExistingSystemRoles`: on a separate schema migrated to V2, insert ADMIN, USER and EDITOR, migrate to the latest, and check only ADMIN and USER are `system`.

### Decisions

- **PATCH, not PUT.** The prompt allowed either "but be consistent". PATCH with "null = unchanged" was the intent of the existing service code.
- **Refuse deleting a role in use** instead of cascading or reassigning: removing access from people should be an explicit decision.
- **Generic codes** rather than `SYSTEM_ROLE_PROTECTED` / `ROLE_IN_USE`: the catalog belongs to the boilerplate, not to one feature.
- **USER stays editable**, ADMIN doesn't (see the table above).

### What's next

PER-03, the last step of stage A5: the N+1 queries when listing roles and building authorities, and the JWT filter that loads the user from the database on every request.

---

## PER-03: Constant query count for GET /roles

> Stage A5 of the back-end plan (section 8), the fourth and last step. Done in `10a1468` (2026-12-24), back end only. 4 files, +179 / −1 lines. Full build: 244 tests pass (240 before + 4 new), then the formatting check. **This completes stage A5.**

### The problem: N+1

`GET /roles` loaded one page of roles with one query. Then `RoleMapper.toDto` read each role's `rolePermissions` (a lazy collection: **one query per role**) and each grant's `permission` (a lazy reference: one query per permission not yet loaded). The "1" query brings N rows, and then N more queries follow: the classic **N+1**.

It's invisible in development, with two roles. With 20 roles on a page it was 30 statements per call, and the number grows with the page size and with every new lazy association. Nothing measured it.

The issue also mentioned the JWT filter, which loads the user from the database on every authenticated request.

### The commit, explained point by point

#### 1. "Two-step fetch"

```java
@Query("select r.id from Role r")
Page<Long> findPageOfIds(Pageable pageable);                          // 1. ids + count

@EntityGraph(attributePaths = {"rolePermissions", "rolePermissions.permission"})
@Query("select r from Role r where r.id in :ids")
List<Role> findAllWithPermissionsByIdIn(@Param("ids") Collection<Long> ids);   // 2. full roles
```

- **Why not one query with `join fetch` and a page?** A page is `limit 20` in SQL, but joining a collection multiplies the rows (one row per grant), so "20 rows" isn't "20 roles". Hibernate knows this: it then fetches **all** rows and pages in memory, only logging a warning (`HHH90003004`). That is a slow, silent bug on a big table. The build log was checked: no such warning.
- **Step 1** pages only the ids, with the sort from BUG-09 applied by Spring Data, so `limit` and `order by` are correct. Spring Data adds the count query when it needs the total.
- **Step 2** loads exactly those roles, with their grants and permissions, in one query (the entity graph turns the lazy associations into joins).
- **Order.** `where id in (...)` returns rows in any order, so the service builds an id → role map and uses `ids.map(loaded::get)`: the page keeps the order of step 1.
- **An empty page** (`page=1000`) skips step 2: no query with an empty `in ()`.

Result: **2 statements, or 3 when the total count is needed, whatever the page size.**

#### 2. "hibernate.default_batch_fetch_size=50 as a global safety net"

When code touches a lazy association that wasn't fetched, Hibernate now loads it for up to 50 owners at once (`where role_id in (?, ?, ...)`) instead of one query each. It doesn't replace explicit fetching on hot paths (the role list uses the entity graph), but it limits the damage of the next forgotten one anywhere in the application, from N queries down to N/50.

#### 3. "JWT filter unchanged on purpose"

The issue offered two ways to skip the per-request user load: trust the authorities in the token, or cache the user. The correction said to keep the load, and it's kept:
- It's what makes **disabling a user, or changing a role's permissions, take effect on the next request**. (Correction, found in BUG-04: for disabling, this became true only with `f62446b`; until then the filter didn't check the account status.) With trusted tokens, a removed permission stays usable until the token expires; a cache needs reliable invalidation on every change.
- It's **one query**: `UserRepository.findByEmail` already has an entity graph for role, grants and permissions (done earlier for `User.getAuthorities()`). The new test proves it.
- A cache can come later, if a measurement ever shows this query matters.

#### 4. The tests (`RoleQueryCountTest`)

Hibernate statistics (`hibernate.generate_statistics`) are switched on **for this test class only**, through `@SpringBootTest(properties = ...)`; its per-session log line is turned off. `Statistics.getPrepareStatementCount()` counts every SQL statement sent; each measurement clears it first. No extra library was needed (the prompt suggested datasource-proxy or Hypersistence).

`@BeforeEach` makes sure there are at least 25 roles, each holding every permission, so pages of 20 are full and every role has several grants.

| Test | What it proves |
|---|---|
| `aPageOf20CostsTheSameStatementsAsAPageOf2` | The count doesn't grow with the page size, and is at most 3 |
| `sortingDoesNotAddStatements` | Sorting by name costs the same as by id |
| `aPagePastTheEndSkipsTheSecondQuery` | At most 2 statements, empty content |
| `anAuthenticatedRequestAddsOneStatementForTheUser` | Logging in for real and calling with the cookie costs exactly one statement more than the same call with a mock user: the JWT filter's user load is a single query |

**Does the test really catch an N+1?** The old service code was put back temporarily and the test run against it:

| Code | Page of 2 | Page of 20 | Test |
|---|---|---|---|
| Before | 12 | 30 | fails (not equal) |
| Before, with only the batch size | 4 | 4 | fails (more than 3) |
| Now | 3 | 3 | passes |

(A first attempt left the new queries in place next to the old line; the roles were then already loaded in the same session, and the old line looked free. It was redone by replacing the whole block.) Both files were restored afterwards, checked with `git diff`.

### Decisions

- **Both steps of prompt item 1**: the two-step fetch for the endpoint, and the batch size for everything else.
- **Hibernate's own statistics** rather than a new test dependency.
- **No user cache** (see point 3).

### Stage A5 in summary

| Step | Commit | What it gave the boilerplate |
|---|---|---|
| ARC-01 | `327c94b` | Permissions registered by each feature, one `domain:action` format, `@RequiresPermission` |
| BUG-09 | `065ac4d` | Paging that works without parameters, whitelisted sorting, a shared `PageResponse<T>` |
| BUG-10 | `4b16225` | PATCH semantics, role-name rules, DELETE, protected system roles |
| PER-03 | `10a1468` | A constant, tested query count for the role list |

### What's next

Stage A6, hardened authentication: BUG-04, BUG-05, SEC-09, AUTH-01 (back end), SEC-06, SEC-08.

---

## BUG-04: A security principal separate from the JPA entity

> Stage A6 of the back-end plan (section 8), the first step. The root cause was fixed earlier in `a5c3b50`; the rest is `f62446b` (2026-12-24), back end only. 15 files, +412 / −107 lines. Full build: 252 tests pass (244 before + 8 new), then the formatting check.

### The problem

The security **principal** is the object Spring Security keeps in the `SecurityContext` for the request: "who is calling, with which authorities". Here it was the JPA entity `User` itself (`User implements UserDetails`).

| Problem | Why it hurt |
|---|---|
| The entity was the principal | `User.getAuthorities()` walks `role → rolePermissions → permission`, all lazy. It's called by the login check and by the JWT filter, **outside any transaction**: a `LazyInitializationException` waiting to happen. `a5c3b50` fixed the symptom with an entity graph, but any new lazy field read from the principal would break again. And a managed entity was sitting in the security layer |
| `catch (Exception ex)` in the JWT filter | **Every** failure became "anonymous": a database outage cleared the cookie, answered 401 ("log in again") and logged nothing. The real problem was invisible |
| Disabled or locked users kept access | Found while reading the filter: it checked only the token's email and expiry. A user disabled by an administrator kept working until their token expired |
| `open-in-view` not set | Spring Boot then keeps a Hibernate session open for the whole request (and warns about it at startup). Lazy loading "works" from controllers and during JSON serialization, hiding N+1 and lazy-loading bugs until they reach a filter or a background job |
| The filter ran on login and logout | Useless work, and an expired cookie was processed on the login request itself |

### The commit, explained point by point

#### 1. "AuthenticatedUser, an immutable UserDetails record, is the security principal"

```java
public record AuthenticatedUser(Long id, String email, String firstname, String lastname,
        String passwordHash, boolean enabled, boolean accountLocked,
        Set<GrantedAuthority> authorities) implements UserDetails { ... }
```

- **A snapshot, not an entity.** Plain values, no Hibernate proxy, nothing lazy. It can be read anywhere, in any thread, after any transaction.
- **Immutable.** A record; the compact constructor copies the authorities with `Set.copyOf`, so the set can't be changed afterwards.
- **In `shared/security`**, next to the filter that uses it. The `user` feature depends on `shared`, never the other way round (ArchUnit rule from ARC-02).
- **`toString()` leaves out the password hash.** A principal ends up in logs, debugger views and error reports; a hash there is a gift to an attacker.
- `displayName()` gave "Jane Doe" (or the email) for the token's `fullname` claim. (Removed in SEC-09, together with that claim.)

#### 2. "UserDetailsServiceImpl builds it from the entity inside a read-only transaction"

`loadUserByUsername` is now `@Transactional(readOnly = true)`: it loads the user (with role and permissions, the entity graph from `a5c3b50`), maps it to an `AuthenticatedUser`, and the entity stays inside. The authority mapping (`ROLE_<role>` plus one authority per permission) moved here from `User.getAuthorities()`. The return type is `AuthenticatedUser` (allowed: a method may return a subtype of what it overrides), so callers that need it don't have to cast.

`User` no longer implements `UserDetails`: `getAuthorities`, `getUsername`, `isAccountNonLocked`… are gone. Lombok's getters (`getEmail`, `isEnabled`, `isAccountLocked`, `getPassword`) remain.

#### 3. "JwtAuthenticationFilter catches only token errors and an unknown user"

| Failure | Before | Now |
|---|---|---|
| Expired, tampered, malformed token | anonymous | anonymous, DEBUG log (`JwtException`, `IllegalArgumentException`) |
| Valid token, user deleted | anonymous | anonymous, DEBUG log (`UsernameNotFoundException`) |
| Valid token, user **disabled or locked** | **authenticated** | anonymous, DEBUG log |
| Database down | anonymous, cookie cleared, 401, **no log** | propagates: the container logs it and answers 5xx |

"Anonymous" means the request continues without a user; if the endpoint needs one, `RestAuthenticationEntryPoint` answers 401 (and clears the cookie, as before). DEBUG, not WARN: expired tokens are normal and would flood the log.

The account-status check is two lines (`isEnabled()`, `isAccountNonLocked()`), done on the freshly loaded principal. Together with the per-request load kept in PER-03, an administrator's "disable" now really takes effect at the next request.

#### 4. "Public endpoints skip the filter"

`shouldNotFilter` (from `OncePerRequestFilter`) returns true for login and logout. The list moved to `shared/security/PublicEndpoints`, used by both `SecurityConfig` (`permitAll`) and the filter, so they can't disagree. The path is compared without the context path (`/api/v1`).

#### 5. "spring.jpa.open-in-view=false"

Each lazy association must now be loaded inside the service's transaction. A mistake fails loudly with a `LazyInitializationException` in development, instead of silently running queries from the controller or from Jackson. The full build ran with it: no such exception anywhere, and Spring Boot's startup warning is gone.

The one known casualty was expected to be `GET /users/me`, whose DTO still contained the `Role` entity (BUG-05, next). It had no test. (Measured in BUG-05: it still answered 200, because the entity graph had loaded the role, but without the `role.permissions` field the front end needs.)

#### 6. The tests

| Test | What it proves |
|---|---|
| `JwtAuthenticationFilterTest.theTokenAuthenticatesTheMember` | A member with their own role (`role:read`) and a real token reads `/roles` |
| `…thePrincipalIsAnImmutableSnapshotWithoutThePasswordInItsText` | `loadUserByUsername` returns an `AuthenticatedUser`, its authorities are unmodifiable, its text has no hash |
| `…aDisabled… / aLocked… / aDeletedMemberIsRefusedAtTheNextRequest` | With the same valid token, a change in the database gives 401 at the next request |
| `JwtFilterFailureTest.aDatabaseOutageIsNotDisguisedAsA401` | The user lookup (mocked) fails like a database outage: the exception comes out of the filter instead of a 401 |
| `JwtFilterFailureTest.publicEndpointsSkipTheFilter` | Logout with a token never calls the user lookup |
| `ArchitectureTest.entitiesAreNotSecurityPrincipals` | No class in an `entity` package implements `UserDetails` |
| `BootstrapInitializersTest`, `UserTest` (changed) | The admin's authorities are checked on the principal (`ROLE_ADMIN`, never `ROLE_ROLE_ADMIN`); the entity tests use `isAccountLocked` |

The test members get a role of their own, not ADMIN: a first run failed because `BootstrapInitializersTest` checks that there is exactly one admin.

### Decisions

- **`/users/me` in BUG-05, not here.** The correction said to do the principal and the DTO "together"; they are two consecutive commits, so each stays reviewable on its own.
- **No `eraseCredentials`.** A record is immutable, so it can't implement `CredentialsContainer`. The hash lives only for the request, is never serialized, and is left out of `toString`.
- **A database outage is a 5xx from the container**, not a Problem Details body: it's an infrastructure failure, logged with its stack trace. Shaping it would mean catching it again, which is what this issue removes.

### What's next

BUG-05: `/users/me` returns the JPA `Role` entity. Replace it with a role summary (name and permissions), add a mapper, test the exact JSON, and align the Angular DTO.

---

## BUG-05: /users/me returns plain values

> Stage A6 of the back-end plan (section 8), the second step. Done in `14c65e1` (2026-12-25), back end and front end in one commit. 8 files, +185 / −35 lines. Full build: 256 tests pass (252 before + 4 new), then the formatting check. The front end is type-checked with `tsc`.

### The problem

```java
public record UserProfileResponseDTO(long id, String firstname, String lastname, String email, Role role) {}
```

`Role` is the JPA entity. Putting it in a response DTO means Jackson serializes whatever getters the entity has, after the transaction is over.

| Problem | Why it hurt |
|---|---|
| The response depended on the entity's getters | Any field added to `Role` (or to the grant entities, or the audit base class) would silently appear in the API. Lazy associations reached Jackson; open-in-view is off since BUG-04, so the next one would throw |
| **No `role.permissions` in the body** | Measured with the new test against the old code: 200, but `role` had no `permissions`. The Angular `AuthService.hasPermission` and the permission guard read exactly `user.role.permissions`, so every permission check on the front end would fail |
| The mapping was written twice | `getProfileByUsername` and `getUserProfileById` built the DTO by hand, each its own way to get wrong |
| `/users/me` had no test | So nobody knew the above |
| The Angular type disagreed | `id: string` while the back end sends a number; names typed as always present |

### The commit, explained point by point

#### 1. "UserProfileResponseDTO holds a RoleSummaryDTO"

```java
public record RoleSummaryDTO(String name, List<String> permissions) { ... }
public record UserProfileResponseDTO(long id, String firstname, String lastname, String email, RoleSummaryDTO role) {}
```

- **Only plain values.** Strings, numbers, a list of strings. The JSON is exactly what the record says, nothing more.
- **Permissions sorted.** A `Set` has no order, so the JSON array could change between calls; a sorted `List` is stable, readable, and comparable in tests. The compact constructor copies it with `List.copyOf` (unmodifiable).
- **Why a separate summary and not `RoleResponseDTO`** (the role API's DTO): the profile shouldn't depend on the role API's shape (it has `id` and `system`, which the profile doesn't need), and the `user` feature would depend on `role`'s DTOs.

#### 2. "UserMapper maps the profile inside the read-only transaction"

`user/mapper/UserMapper` is the one place that turns a `User` into its API form, like `RoleMapper` for roles. `getProfileByUsername` is `findByEmail(...).map(userMapper::toProfile)` inside `@Transactional(readOnly = true)`: `findByEmail` loads user, role, grants and permissions in **one** query (the entity graph), and the mapper reads them before the transaction ends.

#### 3. "Unused getUserProfileById removed"

The issue's correction noted it has no caller (its controller method had been commented out and is gone). Keeping it would mean a second mapping path, untested, using `findById` without the entity graph: a lazy-loading bug waiting for its first caller. If a "profile by id" endpoint is needed later, it should be written then, with its own test.

#### 4. "Angular AuthUserProfileDto matches the response"

```ts
export interface AuthUserProfileDto {
  id: number;
  email: string;
  firstname: string | null;
  lastname: string | null;
  role: { name: string; permissions: AppPermission[] };
}
```

`id` is a number (it's a `long`), the names may be `null` (the bootstrap admin has none), and `permissions` uses `AppPermission`, aligned with the back end in ARC-01. Type-checked with `tsc`; the front end can't be run until FE-09.

#### 5. "Tests"

| Test | What it proves |
|---|---|
| `UserProfileTest.theProfileHasExactlyTheDocumentedShape` | The bootstrap admin logs in, then `GET /users/me` with the cookie. The body is compared with `JsonCompareMode.STRICT` against an object built from the database (id, names) and the permission registry (every permission, sorted): any extra field, missing field or wrong order fails. This is also the end-to-end test BUG-04's step 5 asked for |
| `…thePermissionsArePlainStrings` | `role.permissions` holds strings; no `rolePermissions`, no role `id`, no `password` |
| `…anonymousCallersGet401` | Without a login, 401 |
| `ArchitectureTest.dtosDoNotDependOnEntities` | No class in a `dto` package depends on one in an `entity` package. Only this DTO broke the rule before |
| `UserServiceTest` (changed) | Builds the service with the mapper |

**Checked against the old code.** The old DTO and service were put back temporarily (and the new mapper removed, so it compiled) and the new test run: 2 of 3 fail, with "No value at JSON path `$.role.permissions[0]`". A first attempt didn't compile and only showed the previous run's report; it was redone after clearing the reports. The files were restored and the full build rerun.

### Decisions

- **A full `@SpringBootTest` instead of `@WebMvcTest`** (the prompt's suggestion): the point is the real chain, login cookie → JWT filter → principal → service → mapper → JSON. A slice test with mocks would have passed with the old bug too.
- **Hand-written mapper, no MapStruct**: two small mappers don't justify an annotation processor.
- **Generated TypeScript types** stay with FE-05.

### What's next

SEC-09, in stage A6: JWT hardening (refresh tokens are handled separately, in AUTH-01).

---

## SEC-09: JWT hardening

> Stage A6 of the back-end plan (section 8), the third step. Done in `01d61bd` (2026-12-25), back end and `.env.example`. 8 files, +273 / −71 lines. Full build: 271 tests pass (256 before + 15 new), then the formatting check. Step 4 (refresh tokens) is AUTH-01.

### The problem

A JWT (JSON Web Token) is three Base64 parts: a header, a payload of *claims*, and a signature. The server signs it with a secret key; anyone holding the token can **read** the claims, but nobody can change them without the key.

| Problem | Why it hurt |
|---|---|
| No `iss` (issuer) or `aud` (audience) | Any token signed with the key was accepted. Another application, or another environment, configured with the same secret could mint tokens this API would trust |
| No `jti` (token id) | Nothing to identify a single token: no way to revoke one later (AUTH-01) |
| The key decoded on every call | Wasted work, and a key that was too short or not Base64 was only discovered **at the first login**, in production, instead of at startup |
| An `authorities` claim nobody read | Authorities are reloaded from the database on every request (PER-03, BUG-04). Two sources of truth, one of them stale for up to 24 hours |
| A `fullname` claim | Personal data readable by anyone who sees the token (logs, proxies, browser tools), with no use on the server |
| `new Date()` for times | Expiry couldn't be tested without waiting |

### The commit, explained point by point

#### 1. "The signing key is decoded and checked once, at startup"

`JwtService` now has a constructor that:
1. decodes the Base64 secret (not Base64 → `IllegalStateException`, "is not valid Base64");
2. checks it has at least **32 bytes = 256 bits**, the minimum for HS256 (RFC 7518, section 3.2); the message gives the actual size and the `openssl rand -base64 32` command;
3. builds the `SecretKey` and the **parser** once, and keeps them.

A bean whose constructor throws stops the Spring context, so the application doesn't start with a weak key. Before, `getSignInKey()` decoded the string on every token issued or read.

#### 2. "Tokens carry iss, aud and a jti"

| Claim | Value | Checked when reading |
|---|---|---|
| `iss` | `assofin` (env `JWT_ISSUER`) | `requireIssuer`: must be equal |
| `aud` | `assofin-web` (env `JWT_AUDIENCE`) | `requireAudience`: must contain it |
| `jti` | a random UUID | not yet; AUTH-01 can denylist it |
| `sub` | the email | the filter loads that user |
| `iat`, `exp` | from the shared `Clock` | expiry, with 30s tolerance |

- **Why issuer and audience matter even with a secret key.** Secrets get reused: a dev and a staging environment, or two apps of the same association. With `iss`/`aud` required, a token minted elsewhere is refused even with the right signature.
- **Clock skew** (`clock-skew: 30s`): two servers rarely agree to the second. Without tolerance, a token could be "expired" on one and valid on the other.
- **Defaults** (`${JWT_ISSUER:assofin}`): nothing to add to an existing `.env`. `.env.example` shows the two optional variables, commented out.
- `JwtProperties` gains `issuer` and `audience` (`@NotBlank`) and `clockSkew` (default 30s, refused if negative); its `toString()` still hides the key.

#### 3. "authorities and fullname claims removed"

The issue's correction made the decision: **the database is the only source of authorities**, so a disabled user or a changed role applies at the next request. The `authorities` claim was therefore misleading, and removed. `fullname` too: the server never read it, and a token should carry no personal data it doesn't need. A token is now exactly `jti, iss, aud, sub, iat, exp`. `AuthenticationService` calls `generateToken(user)` without extra claims, and `AuthenticatedUser.displayName()`, which existed only for `fullname`, is gone.

#### 4. "Issue and expiry times come from the shared Clock"

`issuedAt` and `expiration` use `clock.instant()`, and the parser is given the same clock (`.clock(() -> Date.from(clock.instant()))`). The `Clock` bean is the one added in the BUG-01 improvements (also used by auditing and Problem Details). In tests, a `Clock.fixed(...)` makes time a parameter.

#### 5. The tests (`JwtServiceTest`)

No Spring context: the service is built directly with a fixed clock. To test expiry, a token is issued by a service at `T0` and read by another service, with the same key, whose clock is later.

| Test | What it proves |
|---|---|
| `aFreshTokenIsValidForItsUser` | Round trip |
| `theTokenCarriesIdentityOnly` | Exactly the six claims, right values; no `authorities`, no `fullname` |
| `everyTokenHasItsOwnId` | Two tokens, two `jti` |
| `anExpiredTokenIsRefused` / `aSmallClockDifferenceIsTolerated` | Refused 31s after expiry, accepted at 29s: the skew works in both directions |
| `aTokenSignedWithAnotherKeyIsRefused` | `SignatureException` |
| `…AnotherIssuer… / …AnotherAudience…IsRefusedEvenWithTheSameKey` | `IncorrectClaimException`, with a correct signature |
| `aTokenWithoutIssuerIsRefused` | A token built like the old ones (no `iss`/`aud`) is refused |
| `garbageIsRefused`, `aTokenForSomeoneElseIsNotValidForThisUser` | The obvious cases |
| `aKeyUnder256BitsStopsTheStartup` (16, 31 bytes), `aKeyThatIsNotBase64StopsTheStartup` | Clear startup errors |
| `thePropertiesNeverPrintTheKey` | `toString` hides the key and shows the default skew |

The existing filter, cookie and login tests (BUG-04, BUG-05, HYG-01) still pass with the new tokens.

### Decisions

- **Tokens issued before this commit are refused** (no `iss`/`aud`). Accepting them for a transition period would mean keeping the weakness; users simply log in once more.
- **The `jti` is written but not checked yet**: checking it means a denylist, which belongs with refresh tokens and logout in AUTH-01.
- **Defaults for issuer and audience** rather than required variables: secure by default, and no deployment breaks.

### What's next

AUTH-01 (back end): short-lived access tokens, rotated refresh tokens stored hashed in Redis, `POST /auth/refresh`, and a logout that revokes them.

---

## AUTH-01: Refresh tokens with rotation, in Redis

> Stage A6 of the back-end plan (section 8), the fourth step. Two commits: `db3bf4e` (2026-12-25, the mechanism: 33 files, +1513 / −28) and `6662806` (2026-12-26, the corrections: 10 files, +104 / −35). Full build: 303 tests pass (271 before AUTH-01, then 301, then 303), then the formatting check. Back end only: silent refresh in Angular is stage B5, and AUTH-02 will replace the token format.
>
> The mechanism is explained in depth, with diagrams and the Redis keys, in **`refresh token explained.md`**. This section explains the two commits.

### The problem

After SEC-09 a JWT was solid, but it lived **24 hours** and logout only deleted the browser's cookie. A copied token kept working all day, and nothing on the server could stop it. Making the JWT short (15 minutes) without anything else would log users out every 15 minutes.

The usual answer is **two tokens**:

| | Access token | Refresh token |
|---|---|---|
| What | The SEC-09 JWT | 256 random bits, Base64URL (opaque, not a JWT) |
| Lifetime | 15 min | 8 h idle, 7 days maximum |
| Sent to | Every endpoint (`Path=/`) | `/api/v1/auth` only (refresh and logout) |
| Checked by | The JWT filter, **without Redis** | `POST /auth/refresh`, **in Redis** |
| On the server | Nothing | Its SHA-256 hash only |

### Commit 1 (`db3bf4e`), point by point

#### 1. "Redis, auto-configured, in compose and in the tests"

- `spring-boot-starter-data-redis` and nothing else: Boot builds the connection and a `StringRedisTemplate`. No `RedisConfig` class, which was the lesson of ARC-03.
- `application.yml`: `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`, **2 s timeouts** (an outage must fail fast, not hang a minute), Redis repositories off (unused, and otherwise Spring asks of every JPA repository whether it belongs to Redis).
- `compose.yaml`: `redis:8.10.2-alpine` (exact version), `--requirepass`, `--appendonly yes` (sessions survive a restart), port on `127.0.0.1`, a healthcheck that reads the password from `REDISCLI_AUTH` instead of the command line.
- Tests: the same image in `TestcontainersConfiguration`, through `@ServiceConnection(name = "redis")` on a `GenericContainer`. `LocalEnvironmentContractTest` checks that compose and tests use the same image and that Redis requires a password.

#### 2. "One opaque token, hashed, in a family"

- **Opaque** because a refresh token only needs to be recognized by this server: a random value means nothing to anybody else.
- **Hashed** (SHA-256) because Redis is a second copy of the credentials: whoever reads Redis finds hashes, which can't be sent back. No salt is needed, because the token has full entropy (unlike a password).
- **A family** is one login. Every token obtained by rotating it belongs to it; deleting the family key ends the session on all its tokens at once.

#### 3. "Rotation is one Lua script"

On each refresh the old token is marked *rotated* and a new one becomes *active*. Two requests could do that at the same time with the same token (two tabs). A Lua script runs in Redis **without any other command in between**, so the first marks the token rotated and the second sees "rotated": exactly one winner. This is the lesson of BUG-07 (validate-then-act must be one step).

What the script answers:

| Case | Meaning | Response |
|---|---|---|
| `ROTATED` | Active token, now spent | 204 + both new cookies |
| `RACE` | Rotated 10 s ago or less: a second tab | **401** in `db3bf4e`, **204 without cookies** since `6662806` |
| `REUSE` | Rotated more than 10 s ago: someone kept a copy | 401, **family ended**, WARN + `RefreshTokenReuseDetectedEvent` |
| `UNKNOWN`, `REVOKED`, `EXPIRED` | Never existed or idle-expired, logged out, past 7 days | 401, both cookies cleared |

A rotated token is kept until the session's absolute end: that is how a later reuse is recognized. (This history is what AUTH-02 removes.)

#### 4. "Refresh reloads the user"

After a successful rotation the user is loaded again from PostgreSQL. Disabled, locked, deleted, or an email now belonging to another id: the session is revoked and the answer is 401. **Limit, kept on purpose:** the check comes *after* the rotation, so a database failure at that moment spends the token. Doing it before would need one more Redis read; AUTH-02's signed token carries the email, so it fixes this for free.

#### 5. "Cookies and endpoints"

- `AuthCookieService` gets `createRefreshTokenCookie`, `createClearingRefreshCookie`, `extractRefreshToken`. `Secure`, `SameSite` and `Domain` come from the existing cookie settings, so the two cookies can't disagree. Name `__Secure-refresh_token` (not `__Host-`, which forces `Path=/`); `refresh_token` in dev.
- `/auth/refresh` is in `PublicEndpoints`: it is called precisely when the access token has expired. The refresh cookie is its credential.
- Login returns an internal `IssuedTokens` record (its `toString()` hides both values) instead of a response DTO carrying a secret.

#### 6. "Redis down"

| Action | Result |
|---|---|
| Request with a valid access token | Works: the filter never touches Redis |
| Refresh | 503 `SESSION_STORE_UNAVAILABLE` with an `errorId`, no internal detail, cookies kept |
| Login | Works with an **access token only**, error logged, any old refresh cookie cleared |
| Logout | `db3bf4e`: 200 and an error log. **Since `6662806`: 503**, see below |

### Commit 2 (`6662806`): the corrections

Reviewing commit 1 found two answers a client would misread, plus two leftovers.

#### 1. "The losing tab gets 204, not 401"

With 401 `SESSION_EXPIRED`, the tab that lost the race looked exactly like a finished session. JavaScript can't read `Set-Cookie`, so it couldn't see that cookies were *not* cleared, and a client would show the login page to a user whose session was fine. Now the race answers **204 with no `Set-Cookie` and no body**. The browser keeps the cookies the winner is setting; the client retries its request as after any 204. Redis is not changed by the losing request.

#### 2. "Logout is honest"

When Redis couldn't confirm the revocation, logout answered 200 and only logged an error. The user believed the session was over, while a copied refresh token could keep renewing it until 7 days. Now:
- both cookies are cleared **first**, as before;
- `AuthenticationService.logout` turns the store failure into the new `SessionRevocationUnavailableException`;
- the answer is **503 `SESSION_REVOCATION_UNAVAILABLE`**, with an `errorId` and a message about logout: "You are signed out on this device, but the server could not confirm that your session has ended. Please sign out again shortly." It is not the renewal message, so a failed logout never reads like a failed refresh.

The clearing cookies survive the error response (Spring resets only the body buffer when an exception handler takes over, not the headers); a test proves it. `GlobalExceptionHandler` now handles both 503s in one method, using each exception's own code. A logout **without** a refresh cookie (no session, or one opened during an outage) has nothing to revoke and still answers 200.

#### 3. "Leftovers"

- `AuthenticationResponseDTO.token` was never filled any more. Checked first: nothing in the back end or the front end read it. Removed from the record and from the Angular `AuthResponseDto` type (`tsc` gives 0 errors before and after). The login body is just `{"message": "Login successful"}`.
- Two files failed the formatting check: an IDE had reordered imports and split records over several lines after the first build. `spotless:apply` fixed them.
- The `refresh()` Javadoc said the user was checked "first"; it now states the real order and the limit above.

### Tests

| Test class | What it proves |
|---|---|
| `RefreshTokenRotationTest` (9, real Redis, movable clock) | Rotation; race within 10 s keeps the session; reuse after 10 s ends it and publishes the event; logout with any token of the family; `revokeAllForUser` touches only that user; 7-day limit; unknown or blank tokens; **no raw token anywhere in Redis**; **16 concurrent refreshes, exactly one winner** |
| `RefreshTokenFlowTest` (7, HTTP) | Login sets both cookies with the right attributes; refresh gives a new pair that works; **losing tab: 204, no cookies, winner's token still works**; no cookie: 401 and both cleared; logout revokes; a disabled user loses the session; **login body has no `token`** |
| `RedisOutageTest` (5, its own context, Redis on a closed port) | Access token still works; refresh 503 without internal details; access-only login; **logout 503 `SESSION_REVOCATION_UNAVAILABLE` with both cookies cleared**; logout without a refresh cookie 200 |
| `AuthCookieServiceTest` (+4), `RefreshTokenPropertiesTest` (5), `LocalEnvironmentContractTest` (+2) | Refresh cookie attributes in prod and dev; settings validation; compose contract |

Mutation checks on commit 1: removing the "already rotated" check from the Lua script fails 3 tests; storing the raw token instead of its hash fails 8.

### Decisions

- **Opaque token for now, signed token next.** The opaque token is simple and safe, but recognizing a reuse means keeping every spent token until the session ends: storage grows with the number of refreshes. That is fine for one association and not for a starter kit, so AUTH-02 replaces it (decision record, section 9 of the review file). AUTH-01 stays a separate commit, a working version to compare with.
- **Login doesn't fail when Redis is down.** Locking everyone out for a cache outage is worse than a session limited to 15 minutes.
- **Logout reports what really happened**, even if that means a 503 after clearing the cookies.
- **Step 8 waits.** `revokeAllForUser` is ready and tested; no feature changes a password or disables a user yet.

### What's next

AUTH-02: the refresh token becomes a signed JWT (same `JwtService`, its own `JWT_REFRESH_SECRET`) with a session id and a version, and Redis keeps **one record per session** instead of one per refresh. The user is checked before the rotation, and the refresh cookie gets the time left in the session instead of a new 7 days. Then SEC-06 and SEC-08.

---

## AUTH-02: Signed, versioned refresh tokens, one Redis record per session

> Stage A6 of the back-end plan (section 8), the fifth step. Done in `bd28e2b` (2026-12-26): 29 files, +1509 / −933 lines. Full build: 337 tests pass (303 before), then the formatting check. Back end only. The mechanism is described in full in **`refresh token explained.md`**, rewritten for this commit; this section explains the commit and the evaluation that followed it.

### The problem

AUTH-01 worked, but to recognize a stolen copy it kept **every spent refresh token** in Redis until its session ended. The records expire, so nothing leaks, but storage grows with the number of refreshes: 10,000 sessions with 100 refreshes each make about a million records. Fine for one association, not for a reusable starter kit. Two smaller defects came with it: a database failure during a refresh spent the token (the user was checked *after* the rotation), and every refresh gave the cookie a new 7 days.

### The idea

If the refresh token **proves by itself** that the server issued it, and which version it is, Redis only needs the current version. A validly signed version 2 arriving while the session is at version 5 can only be a copy. A forged or modified token fails its signature, so it can't end anyone's session. No history needed.

### Before starting

The prompt said to stop if real sessions existed. Checked: there is no target server, and the only Redis data on this machine is the container and volume of the Redis removed two months ago (never used by AUTH-01, left untouched). AUTH-01's compose service had never run. So no migration.

### The commit, point by point

#### 1. "A refresh token is a JWT of its own kind"

- **Own key:** `JWT_REFRESH_SECRET`. Startup fails if it's missing, not Base64, under 256 bits, or **equal to the access key**: one leaked key must not compromise both kinds.
- **Own audience** (`assofin-refresh`, must differ from `assofin-web`), **own header type** (`typ: rt+jwt`, RFC 8725 explicit typing), **HS256 only**.
- **No clock tolerance**: the access token keeps 30 s, but the refresh token's `exp` is the session's hard end.
- **Claims:** `sub` (email), `sid` (session), `version`, `jti`, `iss`, `aud`, `iat`, `exp`. Nothing is read from the token before its signature is verified; then every claim is required, and `version` must be an integer from 1 to 2^53 − 2 (Lua's numbers are exact up to 2^53, and the successor must be too). Tokens over 4,096 characters are refused before parsing.
- `JwtService.validateRefreshToken` returns an immutable `RefreshTokenClaims`; `successor()` gives the next version with the same session and end.
- **Why neither token works as the other:** the server picks the parser (the filter for access, the refresh flow for refresh), never the token. A swap fails on the signature first. Both swaps are tested.

#### 2. "One record per session"

```text
assofin:refresh:v2:session:<sid>   userId, version, currentHash, previousHash, rotatedAt, absoluteExpiresAt
assofin:refresh:v2:user:<id>       sorted set: session ids scored by their absolute end
```

- The record is **rewritten in place** at each rotation: current becomes previous, the new fingerprint becomes current. Exactly one previous fingerprint is kept, for the two-tab case.
- **No token, no email** in Redis: SHA-256 fingerprints of the exact compact tokens, and an id for the owner.
- **`v2` namespace:** AUTH-01 used a plain *set* at `assofin:refresh:user:<id>`. A sorted set under the same name would have hit old local data with a type error that looked like an outage. A test leaves an AUTH-01 set in place and logs in.
- The user's index is pruned at each login and lives as long as the latest session. It never grants anything; it only serves "revoke all".
- **Measured:** after 100 rotations, 1 session key, 6 fields, 1 index entry.

#### 3. "One script decides, following the answer table"

`refresh-rotate.lua` reads the record once and decides atomically:

| Case | Answer |
|---|---|
| Invalid token (checked in Java, before Redis) | 401, Redis not read |
| No record | 401, never recreated |
| Other owner, other end, future version, right version with another fingerprint | 401 **without** ending the session (mismatch) |
| Past the end | 401 |
| Current version and fingerprint | Rotated: 204 with two new cookies |
| Exact previous, less than 10 s after the rotation | 204 **without** cookies, nothing changed (not even the TTL) |
| Previous after 10 s, or any older version | Session ended (reuse): 401, WARN, event |

Why is a mismatch not a reuse? A mismatch can't come from a token the server delivered (only committed successors are delivered). Ending the session on one would let a strange request end a session a valid token still controls. The boundary of the grace is exact: 9.999 s is a race, 10 s is a reuse.

#### 4. "The user is checked before the rotation"

The refresh flow became: verify the JWT → load the user by the verified email → sign the new access and refresh tokens → rotate → send only what Redis confirmed. A database failure now stops the request **before** anything is spent: the token stays usable (tested with a user lookup that throws). A disabled, locked or deleted user has the session ended. The user's **id** is compared with the session's owner inside the script, so an email reassigned to another account can't take over a session.

#### 5. "The cookie gets the time left"

The absolute end is computed once at login, **cut to whole seconds** (JWT dates have none, and Redis compares the two exactly), and copied unchanged into every successor. The refresh cookie's `Max-Age` is the time left, rounded down: a login at `10:00:00.700` gets 7 days minus one second; a refresh on day six gets about one day. In AUTH-01 every refresh set a new 7 days.

#### 6. "An outage is not a bug"

AUTH-01 turned every Redis error into a 503, which also triggered the access-only login. Now only **connection failures and timeouts** do. A script error or a wrong key type is a defect: it becomes a 500 and is not hidden behind the fallback (tested by putting a string where the session hash should be).

#### 7. "Logout trusts only a valid token"

Logout verifies the refresh token first. Any genuine version of the session ends it. An invalid or expired one names nothing trustworthy: nothing is revoked and the answer is 200 (the cookies are cleared either way). When Redis can't confirm, AUTH-01's honest 503 stays.

#### 8. "What was removed"

The opaque-token logic, `refresh-revoke-family.lua` (replaced by `refresh-revoke-session.lua`), the email in Redis, and the history of spent tokens. The access token, the JWT filter, permissions, cookie names and time limits did not change.

### Tests

| Test class | What it proves |
|---|---|
| `RefreshTokenRotationTest` (18, real Redis, movable clock) | Each row of the answer table; both sides of the 10 s boundary; a version 2 older than the 8 h idle limit against version 5 ends only its session; mismatches leave the session alive; 100 rotations stay at one record; 16 concurrent refreshes have one winner and 15 races; logout racing refresh 25 times never brings a session back; login at a fraction of a second; index pruning and lifetime; AUTH-01 legacy set; no token, email or `jti` anywhere in Redis; wrong type is not an outage; DB failure leaves the token usable; disabled user loses the session |
| `JwtServiceTest` (+20) | Refresh round trip and exact claims; `typ` and HS256; access ↔ refresh swaps refused; tampered, untyped, wrong-audience, oversized, garbage tokens; invalid versions (0, −1, 2^53, a string, 5.5); missing `sid`/`sub`/`jti`; no clock tolerance; startup refuses an equal or weak refresh key and an equal audience |
| `RefreshTokenFlowTest` (+4) | Through HTTP: an access token can't refresh, a refresh token can't call the API, refresh works with a broken access cookie, a forged token naming a real session leaves it alive (refresh and logout) |
| `RedisOutageTest` (adapted) | Uses a validly signed token, so the request really reaches Redis before the outage shows; an invalid token at logout revokes nothing |

Mutation checks: making an older version a mismatch instead of a reuse, and making the grace boundary inclusive, each fail exactly the intended test.

### The evaluation, after the commit

The design was reviewed against the definition of done: constant storage per session, theft detection without history, no revocation from an untrusted token, existing behavior preserved, separate commits. All five hold.

A **temporary experiment** checked the one outage path the permanent tests don't cover, a timeout: Redis was paused for 3 s, longer than the 2 s timeout. The rotation failed after 2,002 ms with a timeout, which became the 503 `SESSION_STORE_UNAVAILABLE`, as designed. In that run the timed-out rotation was not applied and a retry renewed normally; but if Redis did apply a rotation whose reply came too late, the client would keep a spent token and end up signing in again. That limit is documented; the experiment was deleted afterwards.

**Follow-ups found, none blocking:**
1. Two comments to correct (`JwtService` still links the access `jti` to AUTH-01; `RefreshTokenClaims` claims every instance is genuine, but its constructor is public).
2. A `VerifiedRefreshToken` type, made only by `verify()`, so `rotate` can't be given claims and a token that don't belong together.
3. A permanent timeout test.
4. With several application servers: read the time inside the scripts (Redis `TIME`), so clock drift can't shift the grace window.
5. Elsewhere: call `revokeAllForUser` when password change and user disabling exist; LOG-01 listens to the reuse event; SEC-06 limits logins and sessions.

### Decisions

- **Signed token instead of history.** The cost is a second secret, a JWT profile and a cookie of about 380 characters instead of 43 (far below the ~4 KB limit). Worth it for a starter kit; AUTH-01 would have been enough for one association.
- **HS256 with a second key, not RS256.** One application signs and verifies; key pairs would only matter if other services had to verify tokens.
- **Mismatch never ends a session**, reuse always does.
- **No old-key support yet.** Changing `JWT_REFRESH_SECRET` ends every session; after a key leak that is the right response anyway.
- **No migration code**, because no real session existed.

### What's next

SEC-06 (rate limiting, which will also reuse Redis) and SEC-08, to finish stage A6. Silent refresh in Angular comes in stage B5, following section 13 of `refresh token explained.md`.

---

## SEC-08: Secret-related logging and exposure

> Stage A6 of the back-end plan (section 8). Closed 2026-12-26 without new code: the three steps of the prompt had already been done by other commits. This step checked them, measured one exposure the prompt didn't name, and added a comment to `compose.yaml`.

### The problem

A secret can leak without any attack, simply by being written where too many people can read it:
- a debug class logged the length of the Redis password at startup (it narrows guessing, and is noise in every log);
- the Redis healthcheck ran `redis-cli -a <password>`, putting the password in the process list and in `docker inspect`;
- the database ports were published on every network interface, and Docker publishes ports **past the host firewall**: anyone on the same network could reach PostgreSQL.

### What was already done

| Step | Done by |
|---|---|
| `RedisDebugConfig` deleted; no log line prints anything derived from a secret (searched all of `src/main`) | Phase 1 |
| Healthcheck reads the password from `REDISCLI_AUTH`, runs `redis-cli ping` | AUTH-01, `db3bf4e` |
| Every port bound to `127.0.0.1` (Postgres, Redis, MailDev UI and SMTP) | CFG-03, `a97068c` |

### What the check found

The Redis **server** itself receives its password on the command line (`--requirepass ${REDIS_PASSWORD}`), which the prompt didn't mention. Rather than assume, it was measured: a throwaway `redis:8.10.2-alpine` container started with a fake password, then removed.

| Where | Visible? |
|---|---|
| Host `ps`, `/proc/<pid>/cmdline` | No. Redis overwrites its own arguments; they read `redis-server *:6379` |
| `docker inspect` | Yes, in `Args` |

### Decision: accept, and write it down

`docker inspect` shows every container's environment variables too, so `POSTGRES_PASSWORD` and `REDISCLI_AUTH` are already there. On Linux, whoever may run `docker inspect` controls Docker and therefore the machine. Moving the password into a generated config file would hide it from **nobody new**, and would mean wrapping the image's entrypoint, which is what drops root privileges before Redis starts: more risk than gain.

The measurement is recorded in a comment next to the line in `compose.yaml`, so nobody "fixes" it later on the belief that `ps` shows it. For production, the advice goes to OPS-01: give secrets to containers as files (Docker or orchestrator secrets), not as environment variables.

### What's next

SEC-06 (limits on login and refresh attempts, counted in Redis), the last step of stage A6.

---

## SEC-06: Login and refresh limits

> Stage A6 of the back-end plan (section 8), the last step: with it, **stage A6 (hardened authentication) is complete**. Done in `25bb7ab` (2026-12-26): 19 files, +787 / −13 lines. Full build: 349 tests pass (337 before + 12), then the formatting check.

### The problem

Nothing limited `/auth/login`: anyone could try passwords as fast as the server answered, against one account (guessing) or many (trying a leaked list). `/auth/refresh` had no limit either. `accountLocked` exists on `User`, but nothing ever set it.

### The idea

Count, in Redis, what an attacker has to repeat:

| Counter | Key (under `assofin:throttle:v1:`) | Default | Stops |
|---|---|---|---|
| Failed logins for one email, from any address | `login-fail:email:<id>` | 10 per 15 min | Guessing one account from many machines |
| Failed logins from one address, for any email | `login-fail:addr:<id>` | 50 per 15 min | One machine trying many accounts |
| Login and refresh requests from one address | `requests:addr:<id>` | 60 per minute | Floods, failed or not |

At a limit, the answer is **429 `TOO_MANY_ATTEMPTS`** with a `Retry-After` header, sent **before the password is checked**: a blocked guesser can't learn that a guess was right.

### The commit, point by point

#### 1. "Counted in advance, so parallel attempts can't cheat"

The obvious way, "check, then try the password, then count the failure", has a gap: 12 requests sent at once all pass the check before any failure is counted. Instead, `throttle-login-begin.lua` checks both counters and, in the **same atomic step**, counts the attempt as a failure. When the attempt turns out not to be one, `throttle-login-end.lua` takes it back. Tested: 12 simultaneous guesses against a limit of 3 give exactly 3 password checks and 9 refusals.

#### 2. "What counts as a failure"

| Outcome | Counted? |
|---|---|
| Wrong password, unknown email, locked or disabled account | Yes, all alike: the limits reveal nothing about accounts |
| Success | No; the email's failures are cleared. The **address's** are not: logging into one's own account must not reset an address that is guessing others |
| Server failure (`InternalAuthenticationServiceException`, e.g. database down) | No: it's taken back. Spring wraps this failure in an `AuthenticationException` too, so it is excluded explicitly; otherwise a database outage would lock users out |

The email is trimmed and lower-cased first: `Admin@Test.Local` and `admin@test.local` share one count (tested).

#### 3. "Why not Spring Security's events, as the prompt said"

`SecurityBeansConfig` builds its `ProviderManager` by hand, and a hand-built one publishes no events: listeners would never run, silently. Rather than depend on that wiring, the counting is written out in `AuthenticationService.authenticate`, where it can't be lost by a configuration change.

#### 4. "Why not lock the account"

`accountLocked` in the database would last until an admin unlocks it: anyone could lock any member out by failing on purpose. A Redis counter has the same weakness, but only for one window (15 minutes). That remaining limit is documented in `AuthThrottle`.

#### 5. "Which address"

The one the server sees, `getRemoteAddr()`. Our code reads no header, because a client can write any `X-Forwarded-For` it likes. Behind a reverse proxy, every client would share the proxy's address, so one guesser would block everyone: the README now says to set `SERVER_FORWARD_HEADERS_STRATEGY=native` there (Tomcat then trusts the header only from private addresses), and never without a proxy.

#### 6. "When Redis is down"

The limits are skipped and an error is logged. The same rule as the access-only login of AUTH-01: an outage must not lock everyone out. BCrypt still makes each guess slow. Only connection failures and timeouts count as an outage; any other Redis error is a bug and becomes a 500.

#### 7. "Nothing personal in Redis"

Emails and addresses are stored only as SHA-256 fingerprints, and every key expires with its window (tested by scanning the keys).

### Tests

`AuthThrottleTest` (12, real Redis, the real endpoints, each test with its own addresses from documentation ranges):

| Test | Proves |
|---|---|
| Email limit | After 3 failures, even the right password gets 429, without cookies, with `Retry-After` |
| Unknown email | Same 401 body as a wrong password, same limit |
| Email case | Case and spaces don't give extra attempts |
| Success | Clears the email's failures, not the address's |
| Many emails, one address | Stopped; another address still logs in |
| Shared request limit | Refresh and login share it; a 429 keeps the cookies |
| Parallel guesses | Exactly the limit is checked |
| Database failure | Not counted |
| Storage | No email or address in clear; every key expires |
| Settings and `Retry-After` | Checked at startup; seconds rounded up |

Mutation checks: weakening `>=` to `>` in the limit fails 7 tests; counting a server failure as a guess fails exactly its own test. The existing outage tests confirm that logins still work without Redis (the "limits not applied" error appears in their log).

### What's next

Stage A6 is complete. Next is stage A7 (observable and deployable): LOG-01 (structured logs, request id, audit events, including the "login refused" and stolen-token events), the rest of OPS-01, and TST-01.

---

## LOG-01: Request id, audit trail and JSON logs

> Stage A7 of the back-end plan (section 8), the first step. Done in `1687c1b` (2026-12-26): 36 files, +1044 / −37 lines (the logging and the guardrails, planned as two commits, made as one). Full build: 376 tests pass (349 before + 27), then Checkstyle and formatting. Back end only: the Angular part (`LoggerService`, the `no-console` rule) belongs to stage B6.

### The problem

Logs existed but couldn't answer the questions operations ask:
- **"What happened to this request?"** Nothing linked the lines of one request, and a user reporting an error had nothing to quote except a 5xx `errorId`.
- **"Who did what?"** No trace of logins, refusals, logouts or administrative changes.
- **"Can a secret leak?"** A record DTO's generated `toString()` prints every field, so one `log.debug("{}", request)` would have written a password. And nothing stopped a `System.out.println` from coming back.
- Production wrote the same text lines as a laptop, which a log aggregator can only search as free text.

### The commit, point by point

#### 1. "Every request has an id"

`RequestCorrelationFilter` runs first, before Spring Security:

| Step | Detail |
|---|---|
| Choose the id | A valid incoming `X-Request-Id` is kept (letters, digits, dashes, 8 to 64 characters), so the front end or a proxy can follow its own id. Anything else is replaced by a UUID: the value goes into logs and headers, so it must not carry line breaks or other surprises |
| Spread it | Into the logging context (MDC `requestId`), the `X-Request-Id` response header, and every error body (`requestId`). The 5xx `errorId` is now the same value; the field stays, because clients may already use it |
| Add the user | The JWT filter adds MDC `userId` once the caller is known: the id, never the email |
| Clean up | Both entries are removed in `finally`: server threads are reused, and a leftover id would appear in someone else's lines |

Text lines now read `... [69cc4d3c-...] [user=2] AUDIT : event=ACCESS_DENIED ...`. The header is exposed through CORS, so the Angular client will be able to show it in an error message.

#### 2. "An audit trail apart from diagnostics"

`AuditLogger` writes one line per security event on a logger named `AUDIT`, which operations can route to longer storage and alert on:

| Event | Written by |
|---|---|
| `LOGIN_SUCCESS`, `LOGIN_FAILURE` (reason `BAD_CREDENTIALS`, `LOCKED`, `DISABLED`, `SERVICE_ERROR`...) | `AuthenticationAuditListener`, from Spring Security's own events |
| `AUTH_THROTTLED` | `AuthThrottle` (SEC-06), replacing its plain log lines |
| `LOGOUT` (success, or failure when Redis can't confirm) | `AuthenticationService` |
| `ACCESS_DENIED` (method, path) | `RestAccessDeniedHandler` |
| `REFRESH_TOKEN_REUSE_DETECTED` | the listener, from AUTH-02's event, which finally has a listener |
| `BOOTSTRAP_ADMIN_CREATED`, `USER_CREATED`, `ROLE_CREATED/UPDATED/DELETED` | the initializer and the services |

Three rules make it trustworthy:
- **Nothing to remember at the call site:** the actor comes from the security context and the client address from the request.
- **Nothing sensitive:** emails masked (`j***@domain.com`), every value stripped of line breaks (a forged line is CWE-117), no password, token or request body.
- **Nothing false:** inside a transaction, the line is written after the commit, so a change that was rolled back is never reported as done (tested).

The login events needed one fix: `SecurityBeansConfig` builds the `ProviderManager` by hand, and such a manager publishes no events, so the listener would never have run, silently. It now gets an `AuthenticationEventPublisher`, set so that an unexpected exception (a database failure) still gives a failure event.

#### 3. "JSON in production"

`prod` uses Spring Boot's built-in structured logging in the Elastic Common Schema format: one JSON object per line, no extra dependency. The MDC entries become fields (`requestId`, `userId`), and the audit fields too, under `audit.`.

#### 4. "No secret in a toString()"

`AuthenticationRequestDTO` and `CreateUserRequestDTO` now print `password=***` and a masked email (the user's names are left out). The other classes holding a secret already did.

#### 5. "Prints can't come back"

| Guard | Reads | Catches |
|---|---|---|
| ArchUnit (`ArchitectureTest`) | The compiled code | Standard streams (including `printStackTrace()`), `java.util.logging`, a logger that isn't `private static final` |
| Checkstyle (`validate` phase) | The source, **comments included** | A print or a `printStackTrace(`, even commented out, because one uncomment brings it back |

Checkstyle runs only these two regex rules, on purpose: Spotless already formats the code, and line rules need no Java parser, so newer Java syntax can't trip it. Both guards were proved by adding a print (commented, then real) and reverting.

### Two bugs found by looking at the real JSON

The tests run with text logs. To see production's format, a temporary test started the application with the `prod` profile and wrote one audit line during a simulated request. **Nothing came out.**

1. **Duplicate field.** The request id was both in the logging context and among the audit fields. Spring Boot's JSON writer refuses a name written twice; Logback caught the error and dropped the line without a word. In production, every audit line of a request would have been lost, while every text-based test passed. Now the id comes from the logging context only, and `AuditLoggerTest` checks that no audit field repeats a context name.
2. **Reserved name.** ECS defines `event` as an object; an index using the ECS template would reject a document whose `event` is a string. The audit fields moved under `audit.` (`audit.event`, `audit.outcome`, ...). The message keeps the short form (`event=LOGIN_FAILURE ...`) for people reading text logs.

After both fixes, the same check showed the line with `requestId`, `userId`, the `audit.*` fields and the masked email. The temporary test was deleted. The lesson: a format that only exists in production has to be looked at in that format at least once.

### Tests

| Test class | Proves |
|---|---|
| `LoggingFlowTest` (9) | Request id generated, kept when valid, replaced when not (including a value with a line break), in the error body, readable through CORS, removed from the MDC afterwards; a 5xx is logged once with its stack trace under the request id; audit lines for a failed and a successful login, a user created, access denied (with the member's id on the line), a stolen token, and a rolled-back change (absent); the output never contains the password, the full email or the access token |
| `AuditLoggerTest` (3) | The fields and their names; no field repeats a logging-context entry (the regression); values are sanitized |
| `LogSanitizerTest` (12) | Email masking and its edge cases; line breaks removed; long values cut; neither DTO prints its password |

Existing tests changed only for intended effects: two "identical body" comparisons now ignore `requestId` (each response has its own), the CORS test expects `X-Request-Id` to be exposed, and hand-built services receive an `AuditLogger`.

### Decisions

- **`errorId` kept** alongside `requestId`, with the same value: removing a field is an API change.
- **Client address** as decided in SEC-06: what the server sees; `server.forward-headers-strategy` only behind a real proxy.
- **No `lombok.config`, no `logback-spring.xml`:** the defaults and `application.yml` already do the job.
- **Front end later:** its `console.*` calls (the rest of SEC-02) go with the Angular `LoggerService` in stage B6.

### What's next

OPS-01, the rest of the back-end deployment work (stage A7), then TST-01.

---

## OPS-01: Docker image, Actuator and graceful shutdown

> Stage A7 of the back-end plan (section 8), the second step. CI (step 5) was already done in `89b6016`; the rest in `fb3174a` (2026-12-26): 11 files, +412 lines. Full build: 382 tests pass (376 before + 6), then Checkstyle and formatting. Back end only: the front-end image comes with stage B7, its CI with OPS-02, publishing and deploying with OPS-03 and OPS-04.

### The problem

The application could be built and tested, but not operated:
- **No image:** nothing said how to package and run it on a server.
- **Nothing to probe:** an orchestrator or a load balancer couldn't ask "are you alive, can you serve?", and nothing exposed metrics.
- **Abrupt stops:** a redeploy could cut requests in the middle, and a database outage made requests wait 30 s for a connection.
- **The README and the API docs** explained how to run it locally, but not the architecture, deployment, or how to add a feature.

### The commit, point by point

#### 1. "An image that holds no configuration"

| Choice | Why |
|---|---|
| Build stage on the JDK image with the **Maven wrapper** | The same Maven as developers and CI; a cache mount keeps downloads between builds without putting them in the image |
| Tests skipped in the image build | They need Docker (Testcontainers); CI runs them on every push before the image job |
| Runtime on the **JRE** image, **pinned by digest** | Smaller, no compiler; a digest can't be moved by the image's owner, unlike a tag (the same rule as CI) |
| Spring Boot **layers** | Libraries first, code last: a code change rebuilds only the last layer |
| **uid 10001**, no shell login | A compromised process has no root rights in the container; CI fails if the image would run as root |
| `HEALTHCHECK` on readiness | Docker itself knows when the instance can serve |
| Exec-form `ENTRYPOINT` | Java is process 1 and receives SIGTERM, which starts the graceful shutdown |
| No profile, no settings inside | One image for every environment; everything comes from the environment variables in the README |

#### 2. "Actuator, on a port of its own"

Actuator runs on **port 8081 only**; the API port (8080) has none. Exposed: `health` with its two probes, `info` (build version, Java), `metrics` and `prometheus`.

| Probe | Says | Includes |
|---|---|---|
| `/actuator/health/liveness` | The process works | The application state |
| `/actuator/health/readiness` | It can serve | The application state and **the database only** |
| `/actuator/health` | Everything | Database, Redis, mail, disk |

Why is readiness the database only? An instance that fails readiness gets no traffic. Without Redis the application still works (logins without a refresh token, AUTH-01), and only some requests need mail: taking every instance out of service for that would turn a partial outage into a full one. The tests have no mail server, which shows the design at work: health says 503, readiness says 200.

#### 3. "The probes were refused at first"

The first test run answered **401 to every probe**: the API's security chain, which denies everything not listed, also covers the management port. Safe, but the orchestrator can't log in. A second chain now handles Actuator requests first (`@Order(1)`, Spring Boot's `EndpointRequest` matcher): the four exposed endpoints are open, because the port belongs to the internal network, and **any other Actuator endpoint is denied**, even if someone exposes more later. The API chain is unchanged.

#### 4. "Stop cleanly, fail fast"

- **Graceful shutdown:** on SIGTERM the server stops accepting requests and lets those in progress finish, for at most 20 s. Docker's default stop timeout (10 s) is shorter, so the README says `docker stop -t 30`.
- **Connection pool:** 10 connections per instance (`DB_POOL_SIZE`), and a request waits at most 5 s for one instead of Hikari's 30 s. When the database is down, requests fail quickly instead of piling up. (Hikari's timeout is a plain number of milliseconds: `5s` stopped the application at startup, caught by the first test run.)

#### 5. "The API document says what it is and how it's secured"

The OpenAPI document gets a title, the build's version, and one security scheme: the access-token cookie, under the name the running profile uses (`access_token` locally, `__Host-access_token` in production). It applies to every operation except login, refresh and logout. In Swagger UI the cookie comes from calling `/auth/login`; nobody pastes a token.

#### 6. "A README for operators and newcomers"

Three new sections: **Architecture** (a diagram and the main design choices), **Deploy the back end** (build, run, ports, the probes table, stopping, pool sizing against PostgreSQL's `max_connections`), and **Add a feature** (package, migration, permissions, endpoints, errors, audit, tests, with `role/` as the model).

### Verification

| Check | How | Result |
|---|---|---|
| Probes, ports, exposure | `ActuatorTest`, real server on two random ports | Probes open without a login; no Actuator on the API port; unexposed endpoints reveal nothing; mail down → health 503, readiness 200 |
| API document | `ApiDocsExposedTest` | Title, version, cookie scheme with the profile's name, public operations without a requirement |
| The real image | Run under `prod` with throwaway Postgres and Redis on a private network | `healthy`, readiness 200, login 200, uid 10001, JSON logs, "Graceful shutdown complete" in 1 s |
| CI file | Parsed with a YAML parser | Four jobs; the image job after the build |

Everything the smoke test started was removed afterwards.

### Decisions

- **A separate port**, not authenticated endpoints on the API port: Prometheus and orchestrators can't sign in with a cookie, and a port is easy to keep off the public network.
- **Readiness on the database only**, for the reason above.
- **The Maven wrapper in the image**, not a Maven image: one Maven version everywhere.
- **No image published yet:** where and how is OPS-03/OPS-04's subject.

### What's next

TST-01, back-end testing, the last step of stage A7.

---

## TST-01: end-to-end journey and a coverage minimum

> Stage A7 of the back-end plan (section 8), the third and last step. Done in `cb61425` (2026-12-26): 3 files, +189 / −2 lines. Full build: 383 tests pass (382 before + 1), then Checkstyle, the coverage check and formatting. Back end only: the front-end tests come with stage B7. **This completes stage A7 and the back-end plan.**

### The problem

When the review was written, the only test needed a live database. By now the earlier tasks had added 382 tests on real PostgreSQL and Redis containers, covering 95.9 % of lines and 80.8 % of branches. Two things were still missing:

- **Nothing tested the session the way a browser lives it.** Every flow test used MockMvc. MockMvc has no context path (`/api/v1`), and each test hands the cookies back by hand, so a wrong cookie `Path` or name would pass every test and break the real app.
- **Nothing kept the coverage up.** The JaCoCo report existed, but a feature arriving without tests didn't fail anything.

### What was already there

| Prompt step | Where |
|---|---|
| Testcontainers, mail | `TestcontainersConfiguration`, GreenMail in `MailServiceTest` |
| Unit tests | `JwtServiceTest`, `RoleTest`, `UserServiceTest`, and the cookie, refresh, throttle and logging tests |
| Endpoint tests | MockMvc tests with the full security chain and real containers: status codes and the Problem Details body |
| Architecture | `ArchitectureTest` (ArchUnit) |

The prompt asked for `@WebMvcTest` slices. They load only the web layer and replace the security chain with mocks, so they would test less than what's there. The existing tests were kept.

### The commit, point by point

#### 1. "A browser's session, end to end"

`UserJourneyTest` starts the real server on a random port and talks to it with Java's HTTP client and a cookie jar. As in a browser, the jar alone decides which cookie goes with which request.

| Step | Checked |
|---|---|
| Before signing in | Profile → 401 |
| Sign in | Two HttpOnly cookies; no token in the JSON |
| Cookie paths | The access cookie goes everywhere; the **refresh cookie only to `/api/v1/auth`** |
| Work | Profile shows the admin's permissions; a new role is created and listed |
| Renew | 204, both cookies replaced, the new access cookie works |
| Sign out | Both cookies removed; profile → 401 |
| Stolen cookie | A refresh cookie copied before sign-out → 401: it's revoked on the server, not only in the browser |

The test runs over plain HTTP, so it uses the local-development cookie names. A browser never sends a `Secure` or `__Host-` cookie without HTTPS, and neither does the test's client.

**Does it catch mistakes?** With the refresh cookie's path temporarily set to `/`, the test failed: `expected "/api/v1/auth" but was "/"`. Then the setting was restored.

#### 2. "Coverage can't silently drop"

`verify` now runs `jacoco:check`: at least **90 % of lines and 75 % of branches** over the whole application. The minimum sits below today's values (95.9 % and 80.8 %), so a new feature has room, but code arriving without tests fails the build. When the same data was checked against a 99 % minimum, the build failed as expected. The README says what to do when a change falls below: add tests, don't lower the minimum.

### Decisions

- **No `@WebMvcTest` slices**, for the reason above.
- **One journey test, not many.** The details (expiry, races between two tabs, Redis outages) are already covered by the focused tests; the journey test proves the pieces fit together through the real server.
- **"An admin creates a user, who then signs in"** can't be tested yet: no endpoint creates users.
- **Logout answers 200, refresh 204.** That's inconsistent, but changing it would change the API the front end calls. The test pins today's behaviour; the front-end auth review in stage B can align them.

### What's next

The back end's plan is done. Stage B1: FE-09, making the front end compile, which must come before any other front-end step.

---

## FE-09: the front end compiles again

> Stage B1 of the plan (section 8), the first front-end step: no other front-end issue can be checked until the app builds. Done in `4eb0b1b` (2026-12-26): 3 files, +13 / −3 lines, no behaviour change. `ng build` passes. **This completes stage B1.**

### The problem

`ng build` failed with 6 errors, so the UI could be neither built nor run. Two earlier cleanup commits had removed imports that were still used:

| Commit | Removed | Effect |
|---|---|---|
| `70fc7f8` (remove signup) | `LoginForm` from `LoginPage.imports` | `<app-login-form>` unknown; `$event` then typed as a DOM `Event` instead of the credentials |
| `97ed947` (SEC-02) | `IconField`, `InputIcon`, `InputPassword`, `InputText` from `LoginForm` | `<p-iconfield>` and `<p-inputicon>` unknown (4 errors). `pInputText` and `pInputPassword` failed **silently**: Angular kept them as plain attributes, so the inputs lost their PrimeNG look and behaviour with no error |

In a standalone Angular component, a template can only use what the component's `imports` lists. Removing an import the template still needs breaks it.

### The commit, point by point

1. **`LoginPage` imports `LoginForm` again.**
2. **`LoginForm` imports the four PrimeNG pieces again.** These are exactly the ones `97ed947` removed, and all four still exist in PrimeNG 22.1.1.
3. **No form inside a form.** The page wrapped `<app-login-form>`, which has its own `<form>`, in a second `<form>`. Nested forms are invalid HTML, and browsers handle them inconsistently. The outer one is now a `<div>` with the same class, so the styling is unchanged.

### Verification

| Check | Result |
|---|---|
| `ng build` | ✅ Passes. Warning: initial bundle 520 kB, 20 kB over the 500 kB budget |
| `api-problem.spec.ts` (ERR-01) | ✅ 3 tests pass |
| `ng test` | ❌ Still fails, not because of this change (below) |

**Why the tests still fail.** The spec files are mostly untouched CLI stubs:
- `permission-guard.spec.ts` doesn't compile. It calls `permissionGuard` as if it were the guard, but the real one is a factory: `permissionGuard('role:read')` returns the guard. One spec that doesn't compile stops the whole run.
- With that file set aside for a single run, 10 tests pass and 7 fail. Each of the 7 creates its component or service with an empty test setup, so Angular can't find `MessageService` or the app configuration.

Rewriting the specs is TST-01's front-end part, stage B7.

### Found, left for later

The prompt says "no behaviour change", so these are recorded, not fixed:
- **The login page never shows `errorMessage`.** A failed login shows a toast but nothing under the form. ERR-01 had already noted this.
- **The input icons have probably never shown.** The `<svg data-p-icon="…">` icons need their own imports, which were never added. Also, `eye-slash` should be `eyeslash`, and PrimeNG has no `user` icon. So the show-password toggle is invisible, though still clickable.
- **The toasts weren't checked in a browser:** that needs the back end running.

### What's next

Stage B2: strict front-end tooling and same-origin development (FE-02, FE-08, FE-06), then front-end CI (OPS-02).

---

## FE-02: strict TypeScript and template checking

> Stage B2 of the plan (section 8), the first step. Done in `0e3452a` (2026-12-26): 3 files, +30 / −5 lines. `tsc` and `ng build` pass.

### The problem

The Angular CLI creates projects with strict checking; here it had been removed. That meant:

| Missing | What could slip through |
|---|---|
| `strict` | `null` or `undefined` reaching code that expects a value; an implicit `any` |
| `noUncheckedIndexedAccess` | `list[0]` assumed to exist when the list is empty |
| `strictTemplates` | Templates not type-checked against their components: FE-09's `Event` passed as credentials was found only because the build broke for another reason |
| `strictStandalone` | A component quietly declared non-standalone |
| Extended diagnostics as errors | Classic template mistakes such as a signal written `{{ mask }}` instead of `{{ mask() }}` |

For a boilerplate, every project built on it would inherit the lower bar.

### The commit, point by point

1. **The flags,** in `tsconfig.json`. `strictInjectionParameters` and `strictInputAccessModifiers` were already on.
2. **Two aliases,** `@features/*` and `@layouts/*`, next to `@core/*` and `@auth/*`. There's no `@shared/*` yet: there's no `shared` folder to point at.
3. **No more `any`.** `ApiService.formatErrors(error: any)` now takes `unknown`, and reads the body only from an `HttpErrorResponse`. It behaves as before: the API's error body is rethrown, or a generic "network error" message when there is none.
4. **`ApiProblem.requestId`.** LOG-01 put the request id on every error the API returns; the front-end type now has it, so a screen can show it for support.

### "Nothing broke": checking the flags are real

Turning everything on produced **no errors**: apart from the explicit `any`, the code was already clean. A clean result can also mean a setting isn't applied, so each check was tested with a deliberate mistake, then removed:

| Mistake | Caught by | Error |
|---|---|---|
| A value that may be `null` used as a string | `strict` | TS18047 |
| `names[0]` stored in a `string` | `noUncheckedIndexedAccess` | TS2322 |
| `$event.email.length` passed to `onLogin` | `strictTemplates` | TS2559 |
| `{{ mask }}` instead of `{{ mask() }}` | Extended diagnostics | NG8109, NG8117 |

The spec files show no new errors, only the two in the `permission-guard.spec.ts` stub that FE-09 already found (TST-01, stage B7).

### Found, left for later

- **`ApiService` doesn't remove a trailing slash.** The pattern `/\/\$/` looks for a literal `/$`, so an API base ending in `/` gives a double slash. Fixed in FE-06 (`7e563b3`).
- **Two files already failed Prettier** before this change; they weren't reformatted here.

### What's next

FE-08: same-origin development, with the Angular dev server forwarding `/api` to the back end.

---

## FE-08: front-end tooling, README and accessibility basics

> Stage B2 of the plan (section 8), the second step. Done in `52c543b` (2026-12-26): 42 files, +2751 / −345 lines. Most of the size is the lock file (new tools) and a one-time formatting pass. `ng lint`, `prettier --check .` and `ng build` pass.

### The problem

| Missing | Consequence |
|---|---|
| A linter | Unused code, `console` calls, `any`, and template accessibility mistakes went unnoticed |
| Prettier scripts | Prettier was installed but nothing ran it, so 32 of the files had drifted |
| A pre-commit check | Nothing stopped unformatted or unlinted code from being committed |
| A README | The CLI's default text: nothing about this app |
| Accessibility basics | After a navigation, focus stayed on the old link; the login error was never displayed |

### The commit, point by point

#### 1. "ESLint, with the rules that matter here"

`ng add angular-eslint` set up ESLint with the recommended TypeScript and Angular rules, and the **template accessibility** rules (alternative text, labels, keyboard support). Two rules were made errors on purpose:
- **`no-console`:** the browser console is not a log. Messages are lost, and they can expose data to whoever opens the developer tools.
- **`no-explicit-any`:** `any` switches the type checker off.

The first run found 13 problems, fixed without changing behaviour:

| Found | Fix |
|---|---|
| Unused imports and parameters (guards, interceptor) | Removed |
| A background image with no alternative text | `alt=""`: decorative, so screen readers skip it |
| An empty interface in `env.d.ts` | Kept with a one-line exception: TypeScript needs an interface to extend `NodeJS.ProcessEnv` |
| Three `console` calls | Each marked with an exception. Two are replaced by a logger in stage B6; the one in `main.ts` stays, because when the app fails to start nothing else can report it |

So any **new** `console` call fails the lint.

#### 2. "One formatting, then kept"

Prettier was run once over the whole front end (32 files). Only whitespace, quotes and line breaks changed, and that was checked. New scripts: `format` and `format:check`. Without this one-time pass, the formatting check in the future front-end CI (OPS-02) would fail from day one.

#### 3. "Checked before each commit"

A git hook (husky) runs lint-staged before each commit. It fixes the **staged** front-end files with ESLint and Prettier, and stops the commit if a problem can't be fixed automatically. The git repository is the parent folder, so the hook is installed with `cd .. && husky assofin-frontend/.husky`.

The hook is **not active yet**: husky has to set `core.hooksPath` in the repository's git config, which changes how every commit runs. That's for the developer to turn on: `npm run prepare`, or simply `npm ci`. `git commit --no-verify` skips it once.

#### 4. "A README for this app"

The front end's README now covers: running the app, the environment variables (and the warning that they end up in the browser, so they're never secrets), the scripts, the structure and path aliases, seven steps to add a feature (folder, lazy route behind `permissionGuard`, `ApiService`, errors, components, accessibility, tests), and the conventions (no token in JavaScript, no `console`, no `any`).

#### 5. "Accessibility basics"

| Change | Who it helps |
|---|---|
| Focus moves to the page's `<main>` after each navigation | Keyboard and screen-reader users start on the new page, not on the link they used |
| The login error is shown under the form, in an `aria-live` region | Everyone sees why the login failed; screen readers announce it |
| Decorative images get `alt=""` | Screen readers don't read "avatar-1" |
| Browser tab title "Assofin" | Instead of "AssofinFrontend" |

The inputs already had labels.

### Not done, found

- **`test:ci`** exists but fails on the old `permission-guard.spec.ts` stub, so there's no coverage report yet. TST-01's front-end part (stage B7) fixes the specs.
- **A wrong password now shows two messages:** the toast (ERR-01's design) and the inline one, so a screen reader announces it twice. Choosing one belongs to the error-contract stage (B4).
- **Not checked in a browser:** the focus move and the inline error. That needs the running stack.

### What's next

FE-06: the `ApiService` defects (including the trailing-slash pattern found in FE-02), and the dev-server proxy that gives the browser a single origin.

---

## FE-06: ApiService, interceptors and a single origin in development

> Stage B2 of the plan (section 8), the third step. Done in `7e563b3` (2026-12-26): 16 files, +463 / −53 lines. Lint, formatting, types and build pass; 24 tests pass, 21 of them new. It unblocks SEC-07 (CSRF).

### The problem

Every API call goes through `ApiService`, and it had six defects:

| Defect | Effect |
|---|---|
| The pattern meant to drop a trailing slash matched a literal `/$` | `http://host/` gave `http://host//api/v1` |
| `api/v1` written inside the service | A second copy of the back end's context path, easy to miss when it changes |
| No `patch()` | The role update (a PATCH) couldn't be called |
| The configured timeout never used | A hanging server kept the user waiting forever |
| `withCredentials: true` copied into every call | Easy to forget in a new method |
| Environment values never checked | A typo showed up later as a strange failure on the first request |

On top of that, in development the app (`localhost:4200`) and the API (`localhost:8080`) were two origins, unlike production. So development needed CORS, and CSRF protection (SEC-07) couldn't be designed for a setup that only existed locally.

### The commit, point by point

#### 1. "URLs built in one place"

`joinApiUrl` joins the base and the path whatever slashes either side has. `API_PATH` (`/api/v1`) is the only place the front end spells the API's path. `NG_APP_API_BASE_URL` now holds only an **origin**, or nothing; `ApiService` also gets `patch()`.

#### 2. "The configuration is checked when the app loads"

| `NG_APP_API_BASE_URL` | Meaning |
|---|---|
| empty (default) | The API is on the app's own origin: the dev proxy, or the reverse proxy in production |
| `https://api.example.org` | The API runs elsewhere; the app adds `/api/v1` |
| `localhost:8080`, `http://host/api/v1`, ... | Refused at load, with a message naming the variable |

The timeout must be a whole number of milliseconds. The prompt asked to refuse an empty base URL, but with the proxy, empty is the normal case.

The check found a real problem straight away: the local `.env` held `localhost:8080/`, with no `http://`. The old code had turned that into a path on the app itself. The fix (leave the value empty) is the developer's to make.

The environment is read only in the root `app.config.ts`. The first version read it inside `core/config`, so every test importing that file failed because of the developer's `.env`.

#### 3. "Interceptors, in a deliberate order"

| Order | Interceptor | Does |
|---|---|---|
| 1 | credentials | Sends the session cookies with API requests only, never to another site |
| 2 | error | One message per failed request (unchanged, plus a 408 case) |
| 3 | timeout | Abandons a slow API call: a 408 whose body is an `ApiProblem` with code `REQUEST_TIMEOUT` |

Responses and errors travel back through interceptors in **reverse** order. If timeout came before error, as the prompt listed them, the error interceptor would never see the timeout and the user would get no message. The list lives in one place, `API_INTERCEPTORS`, which both the app and the tests use, so a wrong order fails a test.

The 408 gets its own message ("The server took too long to answer"). Otherwise it would fall into "network error, check your connection", which isn't what happened.

#### 4. "One origin in development, as in production"

`npm start` now forwards every `/api` request to `localhost:8080` (`proxy.conf.json`). The browser only talks to `localhost:4200`: there are no cross-origin requests, and CORS no longer matters in development. That's what SEC-07 needed.

### Verification

| Check | Result |
|---|---|
| 21 new tests | Configuration rules, what counts as an API request, URL joining, each `ApiService` method, both interceptors through the real list |
| Interceptors in the wrong order (temporarily) | The timeout test fails |
| A looser API-request match (temporarily) | The `/api/v10` test fails |
| Proxy | A stand-in API on 8080 behind `ng serve`: the request arrived with its path, the cookie came back unchanged; both processes stopped afterwards |

### Not done

- **The full test run** still stops on the old `permission-guard.spec.ts` stub (stage B7); the new specs run on their own.
- **Not checked in a browser** against the real back end: login through the proxy, and the timeout message.

### What's next

OPS-02: the front end's CI (lint, formatting, build, tests), the last step of stage B2.

---

## OPS-02: front-end CI

> Stage B2 of the plan (section 8), the fourth and last step. Done in `943be88` (2026-12-26): 19 files, +3157 / −2777 lines, nearly all in `package-lock.json`. **This completes stage B2.** The workflow runs on GitHub from the next push.

### The problem

The back end was checked on every push; the front end wasn't. FE-09 showed the cost: the front end stopped compiling and nobody noticed for weeks. The Node version wasn't declared anywhere either, so a build could use a different Node than a developer did.

### Two things to fix before CI could start

A check that is red from day one teaches people to ignore it. Two would have been red:

| Blocker | Fix |
|---|---|
| **The tests** had never passed: one CLI stub didn't compile, seven lacked the services they need | Minimal fixes: the guard stub calls `permissionGuard('role')` correctly; the others get their providers from one helper, `src/testing/test-providers.ts`. The `App` stub checked for a heading that never existed; it now checks the `<main>` from FE-08. Real tests remain TST-01's front-end part (stage B7) |
| **19 known vulnerabilities** in the installed packages, 2 critical | An earlier "fix frontend audit" had pinned `vite` to 8.3.3, now vulnerable itself: raised to 8.3.7. `npm audit fix`, without `--force`, updated the build tools within their declared ranges. The Angular runtime didn't change |

Three moderate findings were left, in `glob` 11 and `minimatch` 10. Only the `.env` builder uses them, and its newest version requires `glob` 11, while the fixes are in a later major version. None of the three can be reached: the builder only matches its own fixed patterns, never cancels a search, and never calls the affected function. They're recorded as exceptions, each with a reason and an expiry date (2027-03-31), under the same rule as the back end. After that date the scan fails again, so they get reviewed.

### The commit, point by point

#### 1. "The same Node everywhere"

`.nvmrc` holds `22.22.3`, the minimum Angular 22 accepts. CI reads it, and so does `nvm use`. `engines` in `package.json` repeats Angular's range.

#### 2. "The workflow"

`frontend-ci.yml` follows the back end's rules: read-only permissions, Actions pinned by commit hash, no secrets, one run per branch.

| Job | Steps |
|---|---|
| Lint, test and build | `npm ci` (exactly the lock file) → ESLint → Prettier check → tests with coverage → production build |
| Scan dependencies | OSV-Scanner on `package-lock.json`, same image as the back end |

It keeps two artifacts: the coverage report on every run, and the JUnit test results when a run fails. The `.env` value is set explicitly (empty: the API on the same origin). The git hook is switched off on the runner.

#### 3. "Coverage that measures something"

The first coverage report was empty (0 of 0 lines), probably because the `.env` builder's Vitest support is still experimental. Telling coverage which files to measure (`coverageInclude` in `angular.json`) fixed it. Today: 57 % of statements and 53 % of lines. There's no minimum yet; TST-01 front end sets one once real tests exist.

#### 4. "Updates that arrive together"

Dependabot now watches the front end weekly. The Angular packages come in **one** pull request, because they must share a version; updated separately, each would break the build.

### Verification

| Check | Result |
|---|---|
| `actionlint` on both workflows | Clean |
| A fresh copy (no `node_modules`, no `.env`) with an empty npm cache | Every step passes; coverage and test results written |
| A type error | The build fails |
| A `console.log` | The lint fails |
| A wrong test expectation | The tests fail (1 of 38) |
| A known-vulnerable package added | The scan fails |

### Not done

- **The first run on GitHub** happens after the push. Dependabot reads its configuration only from `main`.
- **Bundle size:** 527 kB against a 500 kB budget, a warning for now.

### What's next

Stage B3: SEC-07, CSRF protection for the cookie-based sign-in. FE-06's proxy made it possible.

---

## SEC-07: CSRF protection for the cookie-based sign-in

> Stage B3 of the plan (section 8), its only step. Done in `0ec3be7` (2026-12-26): 29 files, +511 / −57 lines. **This completes stage B3.** The decision is recorded in `docs/adr/0001-csrf-with-cookie-jwt.md`.

### The problem

The sign-in tokens live in HttpOnly cookies, so JavaScript can't steal them. But the browser adds those cookies to **every** request to the API, even one that another website makes it send: a hidden form posting to `/api/v1/roles`, for example. CSRF protection was switched off, so such a request would have run with the victim's rights.

`SameSite=Strict` on the cookies already blocks most of these. It isn't enough on its own: it depends on the browser, "same site" includes other subdomains of the same domain, and a later change to `Lax` would quietly reopen the hole.

### The fix: a token another site can't read

The standard pattern for a single-page app, built into both Spring Security and Angular:

| Step | Who | What |
|---|---|---|
| 1 | API | Every response sets an `XSRF-TOKEN` cookie holding a random value. The app can read it (it's not HttpOnly) |
| 2 | Angular | Copies that value into an `X-XSRF-TOKEN` header on every POST, PUT, PATCH and DELETE |
| 3 | API | Refuses a write request whose header is missing or different from the cookie: **403 `CSRF_TOKEN_INVALID`** |

Another site can make the browser *send* the cookie, but it can't *read* it, so it can't write the header. Reading (GET) needs no token, because it changes nothing.

### The commit, point by point

#### 1. "The cookie the app can read"

`csrf.spa()` turns the protection on. A small factory, `CsrfCookieRepositoryFactory`, shapes the cookie:

- **`Path=/`.** By default the cookie's path would be `/api/v1`, and a page like `/auth` can't read a cookie whose path doesn't cover it. The app would have found no token at all.
- **`Secure`, `SameSite` and domain** copied from the session cookies' settings, so the profiles stay consistent.

The plan included an extra filter to write the cookie on every response. A probe showed Spring Security 7.1 already does it, so the filter was removed. A test guards that behaviour.

#### 2. "Which endpoints are exempt"

| Endpoint | Token | Why |
|---|---|---|
| `POST /auth/login` | Not needed | There's no session yet to abuse, and the throttle limits attempts |
| `POST /auth/refresh` | **Needed** | A forged call would rotate the victim's refresh token |
| `POST /auth/logout` | **Needed** | A forged call would sign the victim out |
| Everything else | **Needed** | |

#### 3. "A refusal the app can recognise"

Before, any 403 meant "you lack the permission". A missing token now has its own code, `CSRF_TOKEN_INVALID`, so the front end can say "reload the page" instead of "access denied". It's written to the audit log too, with the reason `csrf_token_missing_or_invalid`.

#### 4. "Angular sends the header"

`provideApiHttpClient()` groups the interceptors from FE-06 and the CSRF setting in one place. The app uses it, and so do the tests, so they check the real setup.

**One limit:** Angular only sends the header to its own origin; it never hands the token to another site. That's why FE-06's dev proxy had to come first. If `NG_APP_API_BASE_URL` ever pointed to another origin, every write request would be refused. The READMEs, `.env.example` and the ADR say so.

#### 5. "The rest"

- **CORS** allows the `X-XSRF-TOKEN` header.
- **Swagger UI** sends the header itself, so "Try it out" still works after signing in.
- **28 existing test requests** that change data now send a token.

### A trap in the tests

Spring Security has a test helper, `csrf()`, that adds a valid token to a fake request. It also, permanently, replaces how tokens are stored in the test application it runs in. Afterwards, no response in that application carries the cookie any more. The new `CsrfProtectionTest` failed 7 times when it ran after another test class. It now starts its own fresh application. Production isn't affected; the ADR records the trap.

### Verification

| Check | Result |
|---|---|
| Back-end build (`./mvnw clean verify`) | 393 tests pass, Checkstyle and formatting clean, coverage 95.9 % lines and 80.7 % branches |
| Front end | Lint, format check, 40 tests and the build pass |
| `CsrfProtectionTest` (real cookie, no helper) | No header → 403; wrong header → 403; right header → created; PATCH and DELETE protected; login without token works; refresh and logout without token → 403; GET needs nothing |
| The journey test, on a real server | Sends the header the way a browser does; `SameSite=Strict` checked; a forged POST gets 403 `CSRF_TOKEN_INVALID` |
| Cookie path left at its default | The journey test fails |
| Wrong header name in Angular | The front-end test fails |

### Not done

- **Reacting to `CSRF_TOKEN_INVALID` in the app** (reload and retry) belongs to the error-handling work in stage B4 (FE-03).
- **One line isn't covered by tests:** the cookie domain, set only when a domain is configured.

---

## FE-03: one error shape, one place, one message

> Stage B4 of the plan (section 8), the first step. Done in `da60ed9` (2026-12-27): 15 files, +533 / −169 lines.

### The problem

When an API call failed, the app handled it in several places, and not consistently:

| Where | What went wrong |
|---|---|
| `ApiService` | Threw only the response body, so the HTTP status was lost. A network failure became a made-up `{message}` object |
| The error interceptor | Showed a toast, and the component showed its own too: a wrong password was announced twice |
| The interceptor, on any 401 | Cleared the session, even at login, where a 401 just means a wrong password |
| The texts | Hard-coded English sentences spread over several files |

### The fix: one rule for every error

| Step | Who | What |
|---|---|---|
| 1 | `errorInterceptor` | Turns every failed API call into an `ApiProblem`, the back end's Problem Details shape, and passes it to the caller |
| 2 | `errorInterceptor` | Shows a toast only for what no screen can fix |
| 3 | The caller | Shows the rest where it happened: next to a form field, or on the page |

#### 1. "Callers always get the same shape"

A caller now always receives an `ApiProblem` with a `status` and a `code`, whatever went wrong:

- an error from the API keeps the API's own body;
- no answer at all (network down) becomes status 0, code `NETWORK_ERROR`;
- a body that isn't Problem Details (a proxy's HTML error page, say) becomes `UNKNOWN_ERROR`, keeping its status;
- a 429 also carries the `Retry-After` seconds, so the message can say how long to wait.

`ApiService` no longer touches errors at all. Its `console.error` went with it.

#### 2. "A toast only where no screen can help"

| Status | Toast | Why |
|---|---|---|
| 0, network | Yes | No screen can fix a lost connection |
| 401 | Only if someone was signed in: "session expired" | The first visit, not signed in yet, also gets a 401, and that isn't news |
| 403 | Yes; "reload the page" for an outdated CSRF token (SEC-07) | |
| 408, 429 | Yes | Timeout and "too many attempts" |
| 5xx | Yes, with "Reference: …", the request id the server log carries | The user can quote it to support |
| 400, 404, 409, 422 | **No** | The screen shows them where they belong. A helper, `fieldErrors()`, maps validation errors onto form fields |

#### 3. "Opting out: `SKIP_GLOBAL_ERROR`"

A request can carry a flag that tells the interceptor: "I handle every error myself." It then shows no toast, and doesn't clear the session on a 401. Login sets it. The login page now shows every error once, in the message under the form that screen readers announce: a wrong password, too many attempts, or the server being down. This fixes the double announcement noted in FE-08.

The flag lives in its own small file. Otherwise the interceptor and the login code would import each other in a circle.

#### 4. "Every text in one table"

The sentences the user sees are in one file, `core/errors/error-messages.ts`, keyed by the error's `code`. The API's `title`, written for developers, is never shown. FE-07 will turn these sentences into translation keys (Arabic, English, French) without touching anything else.

#### 5. "A small fix from SEC-07"

The front-end README failed the formatting check since the SEC-07 table edit, already committed, so CI would have gone red. It's reformatted, with a new "API errors" convention.

### Verification

| Check | Result |
|---|---|
| Front end | Lint, format check, 71 tests (40 before), build |
| Each status code | The right toast, or none |
| 401 | Signed in: cleared and announced. Anonymous: cleared silently |
| `SKIP_GLOBAL_ERROR` | No toast and no session clear on 401; a 5xx still reaches the caller |
| Login page, through the real interceptors | The flag is sent, one inline message, no toast |
| Login without the flag | 3 tests fail |
| A toast for every 4xx | 4 tests fail |
| "Session expired" on an anonymous visit | 1 test fails |

### A push problem, fixed

The first push of this commit (`f3d1a14`) was missing the `core/errors/` folder, so the code on GitHub didn't build. It was replaced by the complete commit, `da60ed9`. The push could only overwrite that exact commit (`--force-with-lease`), and nothing was lost: the local commit held everything the first one had.

### Not done

- **Translation** of the texts: FE-07 (stage B6).
- **Two `console.*` calls** remain (`main.ts`, `login-page.ts`), for stage B6.

---

## FE-05: a committed API contract, and types generated from it

> Stage B4 of the plan (section 8), the second and last step. Done in `225d4fe` (2026-12-27): 33 files, +2179 / −74 lines, and `d380204`, a fix to the pre-commit hook. **This completes stage B4.**

### The problem

The front end described the API with hand-written TypeScript copies of the back end's classes. They had drifted before: wrong permission format, an `id` typed as text, fields the API never sends. BUG-05 and ARC-01 corrected them by hand, but nothing stopped the next drift, and nothing showed when the API changed.

### The idea: one contract, checked from both sides

| Side | What it does |
|---|---|
| The contract | `docs/api/openapi.json`, the API's OpenAPI description, **committed**: every API change shows as a diff in the pull request |
| The back end | `OpenApiContractTest` fails when the real API no longer matches the file |
| The front end | Its types are **generated** from the file, never written by hand. CI fails if they are out of date |

So a change can't slip through: the back end can't change the API without changing the file, and the front end can't keep old types once the file changes.

### Making the contract accurate first

A generator copies whatever the contract says, so the contract had to be right. It wasn't:

| Gap | Fix |
|---|---|
| No response field was marked *required*, so every generated field would be optional | A converter reads the Java records: a field is required unless it's marked `@Nullable`, which also means it may be `null` |
| The public names were Java class names (`UserProfileResponseDTO`), so renaming a class would break the front end | Each DTO has a deliberate public name: `UserProfile`, `Role`, `LoginRequest`... A test fails if a `...DTO` name appears |
| Permissions were plain text | A `Permission` list, filled from the back end's permission registry, used by every field marked `@PermissionValues`. The marker is explicit: nothing is guessed from a field's name |
| Every endpoint said "200" (found by an external review); creating a role really answers 201, deleting 204 | Handlers declare their status with `@ResponseStatus`: one annotation sets the real status and the documented one. An architecture rule forces the rare handler that builds its own response to document it |

One attempt was reverted: naming the generic page type `Page` dropped the item type from its name, so every paged list would have shared one name. It keeps springdoc's composed name, `PageResponseRole`.

### The commit, point by point

#### 1. "The snapshot only changes with the API"

The file is normalized: keys in alphabetical order, no server address (it depends on where the API runs), and the version set to `0.0.0` (it changes with every release, and OpenAPI requires one). Two runs give an identical file. When a change is intended, one command updates it: `./mvnw test -Dtest=OpenApiContractTest -Dopenapi.update`.

#### 2. "Types generated, and checked"

`npm run generate:api` first **validates** the contract (a broken document is refused with a precise message), then generates the types and formats them. `npm run check:api` does the same without writing, and fails if the committed types differ: CI runs it. Both are plain Node, so they work on Windows too.

The app's own type names are now one-line aliases, e.g. `LoginRequestDto = ApiSchemas['LoginRequest']`. Login fields are required, the login answer is only a message, and `AppPermission` comes from the back end's registry.

#### 3. "Each feature owns its types"

The generated file stays one file: some types belong to no single feature (the error format, permissions, pages), and it's an artifact, like a lock file. What matters is who uses it, and ESLint enforces that:

| File | May import |
|---|---|
| `core/api/api-types.ts` | The generated file |
| A feature's `*.model.ts` (and the session DTOs in `core/auth`) | `api-types` |
| Components and services | Only their feature's model file |

Paths are written once: `api-contract.config.cjs` on the front end, a Maven property on the back end.

#### 4. "The pre-commit hook from an IDE"

Committing from IntelliJ failed with `npx: not found`. An IDE started from the desktop doesn't read `~/.bashrc`, where nvm puts Node on the path. The hook now loads nvm's default Node itself, and otherwise stops with a message saying what to do.

### Verification

| Check | Result |
|---|---|
| Back-end build | 400 tests pass, Checkstyle and formatting clean, coverage gates met; the snapshot equals the live API |
| Front end | `check:api`, lint, format check, 75 tests and the build pass; dependency scan clean |
| A field made non-nullable in Java | The contract test fails |
| The version removed from the contract | `check:api` refuses the document |
| `password` made optional in the contract | The front-end tests fail at compile time |
| A handler's status hidden or removed | The architecture test fails, or `RoleManagementTest` gets 200 instead of 201 |
| A permission field without its marker | The contract test fails |
| A component importing the generated types | ESLint refuses it |
| The hook in IntelliJ's environment | Finds Node; without nvm, prints the message |

### Not done

- **The generated file's header** ("auto-generated, do not edit") is missing since the generator became a script; to restore.
- **Logout answers 200, refresh 204:** an inconsistency, left because changing it changes behaviour.
- **The permission guard** still builds a permission from a feature name with a cast: FE-04 (stage B5).

---

## FE-01: no more login loop, one session state

> Stage B5 of the plan (section 8), the first step. Done in `929696b` (2026-12-27): 12 files, +362 / −183 lines. One file, `src/testing/auth-fixtures.ts`, was left out of the commit and needs a follow-up commit (see the end).

### The problem

A visitor who isn't signed in opens the app. The guard asks the API who is signed in, gets "nobody" (401), and the app **remembers** that answer. The visitor signs in successfully, and the page navigates to the app. But nothing had updated what the app remembered, so the guard still read "nobody" and sent the visitor back to the login page. Only a full page reload let them in.

### The fix: the state is updated where it changes

| Moment | Before | Now |
|---|---|---|
| Sign in | Only the login call; the remembered "nobody" stayed | Login, then load the profile, store it, and only then tell the page. The next navigation sees a signed-in user |
| "Who is signed in?" (the guards) | A failure was thrown at every guard | Never fails: a 401 means "nobody" and is remembered; a server outage gives "nobody" for now but asks again next time |
| Two guards at once | Two identical requests | One request, shared |
| Sign out | The state cleared only if the call succeeded | Cleared whatever happens; the error is still reported |
| The session ends | Nothing left the signed-in pages | The signed-in shell goes to the login page by itself |

#### 1. "Sign in, then know who"

The login answer only says "Login successful": the tokens are cookies, and the user comes from `GET /users/me`. So login now does both, in order, and finishes only when the user is stored.

#### 2. "An outage is not a sign-out"

If the server is down when the app asks who is signed in, the app shows the error (FE-03) and treats the visitor as not signed in **for now**, without remembering it. When the server is back, the next navigation asks again, and a visitor who was signed in stays signed in.

#### 3. "Leaving follows from the state"

Nothing in the app calls sign-out yet. Rather than make every future caller remember to navigate, the signed-in shell watches the state: as soon as nobody is signed in, after a sign-out or when any call answers 401, it goes to the login page.

#### 4. "Smaller cleanups"

The guards no longer catch errors, since there are none. One of them had comments saying the opposite of its code; they now agree. Its wrong target page is FE-04's. The login page no longer logs the old response, so one `console` call is left in the app.

### Verification

| Check | Result |
|---|---|
| Front end | Lint, format and contract checks, 85 tests (75 before) and the build pass |
| The bug itself, through the real router, guard, service and HTTP setup | Anonymous visit → login page → sign in → the app opens, with no extra request |
| The original bug put back | 3 tests fail, the flow test among them |
| Every error treated as a sign-out | A test fails |
| No shared request | A test fails |
| Sign-out clearing the state only on success | A test fails |
| The shell not leaving | A test fails |

### Not done

- **A file missing from the commit:** `src/testing/auth-fixtures.ts`, the test data five specs import, was not committed, so front-end CI fails on `929696b`. A follow-up commit adds it.
- **Not checked in a real browser** against the running back end.
- **The guards' targets and routes** (`/dashboard`, the sign-in pages unguarded): FE-04.

---

## AUTH-01 front end: silent session refresh

> Stage B5 of the plan (section 8), the second step; the front-end half of AUTH-01, whose back end was done in stage A6. Done in `70bb605` (2026-12-27): 10 files, +398 / −24 lines. The back end did not change.

### The problem

The access cookie is meant to last 15 minutes; the refresh cookie lasts up to 8 hours. The back end already renews a session (`POST /auth/refresh`), but the app never asked it to. So when the access cookie expired, the next call answered 401 and the app signed the user out, although their session was still valid. That is why section 8 said to keep a long access-token lifetime until this stage.

### The fix: renew, then retry once

When an API call answers 401, the app now renews the session and replays the call. The user sees only the data.

| Situation | What happens |
|---|---|
| The access cookie expired | Refresh, then the call is retried once; nothing visible |
| Several calls expire together | One refresh for all of them, then each is retried |
| A form was being saved (POST) | Retried too, with its data and its CSRF header: a 401 means nothing was saved |
| The refresh says the session is over (401) | Signed out, with one "session expired" message |
| The refresh can't answer (503, network) or too many attempts (429) | "Try again later", and the user stays signed in |
| The retried call gets 401 again | It stops there: never a loop |
| Login, refresh or logout answers 401 | No refresh: a wrong password, or a session already ending |

#### 1. "One refresh at a time"

Two refreshes in parallel would both present the same refresh token, and the back end renews it only once (AUTH-02). So the first call that fails starts the refresh, and every call that fails meanwhile waits for that same one.

#### 2. "A short wait before the retry"

When two tabs refresh at once, one wins and gets new cookies; the other gets the same "OK" without cookies, and must wait until the browser has stored the winner's. JavaScript can't tell these two answers apart, so every retry waits 150 ms. That happens once per access-token lifetime, not on every call.

#### 3. "Only a 401 is retried"

A 401 means the security filter refused the request before any code ran, so replaying it is safe, even a save. A timeout or a server error may have done something, so they are never replayed.

#### 4. "An outage is not a sign-out"

As in FE-01: if the refresh fails because Redis or the network is down, or because of rate limiting, the call fails with that error, the user sees it, and the session is kept for the next attempt.

#### 5. "Where it sits"

A new interceptor, between the error interceptor and the timeout. It sees the 401 first, and the error interceptor only sees the final result, so a renewed session never shows a message. The session paths are in one file (`auth-endpoints.ts`), used both by the calls and by the list of calls never refreshed.

### Verification

| Check | Result |
|---|---|
| Front end | Lint, format and contract checks, 96 tests (85 before) and the build pass |
| New tests | 11: renew and retry, parallel calls, a retried save, each refresh failure, no loop, the excluded calls, a 500 not retried, reopening the app |
| No retry after the refresh | 5 tests fail |
| One refresh per failed call | A test fails |
| A 503 or 429 treated as a sign-out | 2 tests fail |
| The interceptors in the wrong order | 10 tests fail |
| Login, refresh and logout not excluded | 15 tests fail |

### What it changes for you

- **15-minute access tokens can be used everywhere now**, including your own `.env` (`JWT_EXPIRATION=15m`).
- **Reopening the app** after a break keeps you signed in, as long as the refresh cookie is valid.

### Not done

- **Not watched through a real 15-minute expiry** in a browser against the running back end.
- **Revoking sessions on a password change** (AUTH-01 step 8) still waits for a feature that changes passwords.

---

## FE-04: guards that work, and bring you back

> Stage B5 of the plan (section 8), the last step. Done in `8266daa` (2026-12-27): 29 files, +669 / −95 lines. With it, **stage B5 is complete**.

### The problem

The page guards pointed to pages that didn't exist (`/dashboard`, `/login`). The guard meant for the sign-in page was on no route, so a signed-in user could still open it. The permission guard added `:read` to a word, and on a direct link it refused a user who had the permission, because it decided before the session was known. A mistyped address became a session check, and after signing in you always landed on the home page, not on the page you had asked for.

### The fix

| Situation | Now |
|---|---|
| A signed-out visitor opens `/roles/3?tab=x` | Sign-in page, then back to `/roles/3?tab=x` |
| A crafted link `…/auth?returnUrl=https://evil.example` | Ignored after signing in: home page instead |
| A signed-in user opens the sign-in page | Sent to the home page |
| A page needing `role:read`, opened directly | Waits for the session, then opens (or the 403 page) |
| A route that forgot to list its permissions | Refused: a mistake must not open a page |
| A mistyped address | The 404 page, inside the app (signed-out visitors sign in first, so the list of pages isn't revealed) |
| A button only some users may use | `*appHasPermission="'role:create'"` hides it from the others |

#### "Only our own pages after signing in"

The page to come back to is in the address bar, so anyone can write it. Following it blindly would let a link send a user to another site right after they sign in (an open redirect). Only one of the app's own paths is accepted: a single leading `/`, not `//` or `/\` (which browsers read as another site), and not the sign-in page itself.

#### "Permissions are declared on the route, typed"

A page states what it needs, `data: requirePermissions('role:read')`, using the API's own list of permissions, so a misspelt one doesn't compile.

### Verification

| Check | Result |
|---|---|
| Front end | Lint, format and contract checks, 130 tests (96 before) and the build pass |
| The app's real routes with the real login page | Direct link → sign in → back to it; sign-in page while signed in → home; 403; 404 |
| `returnUrl` accepting `//evil.example` | 2 tests fail |
| Login ignoring `returnUrl` | 2 tests fail |
| The sign-in guard taken off its route | A test fails |
| A route without permissions opening | 3 tests fail |
| Deciding before the session is known (the old bug) | 2 tests fail |
| The directive treating "all" as "any" | A test fails |
| Typos redirected home again | 2 tests fail |

### Not done

- **Not checked in a real browser.**

---

## FE-07: three languages, the signed-in shell, page titles

> Stage B6 of the plan (section 8), the first step. Done in `05ccb50` (54 files, +1049 / −115) and `61142d2` (10 files, +352), 2026-12-27. The second commit adds files the first one missed: on its own, `05ccb50` doesn't compile. Its CI run was cancelled by the second push, and front-end CI passed on `61142d2`.

### The problem

The app had placeholders where an application needs its basics: empty translation files and no translation library, a signed-in page that said "main-layout works!", no way to sign out, no page titles, and a favicon that didn't exist.

### The fix

| Before | Now |
|---|---|
| English only, texts written in templates and code | English, French and Arabic; every text in `public/i18n/` |
| — | Arabic is laid out right to left |
| "main-layout works!" | A header with the user's name, the language and **Sign out**, and a navigation |
| Every tab titled "Assofin" | "Home · Assofin", "Accueil · Assofin", … |
| A favicon that didn't exist | An SVG favicon |

#### 1. "The right language from the first second"

The app starts in the language chosen last time, else the browser's, else English. It loads that file before showing anything, so a message never appears as a raw key, even an error at start-up. English is loaded with it, as the fallback for any text a language lacks. Only the language code is remembered, never anything personal.

#### 2. "Right to left is the same page, mirrored"

Choosing Arabic sets `dir="rtl"` on the page. The new styles say "start" and "end" instead of "left" and "right", so the same rules work in both directions.

#### 3. "Errors are translated when they are shown"

An error message is a key until it is displayed, so it appears in the current language. On the login page the error is kept as the problem itself, so switching language while it's shown translates it too. Texts written by the API (a conflict's detail) stay in English for now.

#### 4. "The navigation follows the permissions"

The menu is a list of entries, each with the permissions it needs. A user only sees the links they may open, and the list updates when the session changes. A new feature adds its entry with the same permissions as its route.

#### 5. "The translation files can't drift apart"

A test reads the three files and fails if one lacks a key, has an empty text, or loses a `{{placeholder}}`. Adding a text to English without French and Arabic fails CI.

#### 6. "The logger is LOG-01's"

The prompt's logger step is the next issue, LOG-01, which has the detailed design. Doing it here would have done it twice.

### Verification

| Check | Result |
|---|---|
| Front end | Lint, format and contract checks, 157 tests (130 before), the build, `npm ci` with npm 10 |
| A clean copy of `61142d2` | Every front-end CI step passes; CI passed on GitHub |
| The real start, through the app's HTTP setup | The language file comes from `/i18n/`, without cookies, before the app starts |
| Arabic left to right | 2 tests fail |
| A key missing in `fr.json` | 3 tests fail |
| Titles not updated on a language change | A test fails |
| The navigation not filtered by permission | A test fails |

One check corrected me: I had claimed a circular dependency in the error interceptor. Putting the old code back broke nothing, so it didn't exist; the comment now says what is true.

### Not done

- **The screens weren't checked in a browser**, Arabic in particular.
- **The French and Arabic texts weren't reviewed by a native speaker.** Arabic plurals are only partly right ("{{minutes}} دقائق" fits 3 to 10).
- **The bundle grew** from 548 to 571 kB; the 500 kB budget was already exceeded (a known follow-up).
- **The logger:** LOG-01, next.

---

## LOG-01 front end: one logger, request ids, no console

> Stage B6 of the plan (section 8), the last step. Done in `5d44610` (2026-12-27): 32 files, +855 / −52 lines. With it, **LOG-01 is done** (the back end was `1687c1b`) and **stage B6 is complete**.

### The problem

The back end logs every request with an id and keeps an audit trail. The front end had an empty `LoggerService` and nothing else. A failed API call or a crash in a screen left no trace anyone could use, and a user reporting a problem had no way to point at the server's log lines for it.

### The fix

| Before | Now |
|---|---|
| An empty `LoggerService` | One logger, with levels and destinations ("sinks"), the console by default |
| A failed API call: a toast, nothing logged | One line per failure: method, path, status, code, request id |
| An error in a screen: Angular's default console message | Logged by `GlobalErrorHandler`, with its stack |
| No link between the browser and the server's logs | Every API call sends an `X-Request-Id`; the back end's lines for it carry the same id |
| `console.*` allowed only by a promise | ESLint refuses it everywhere except the console sink and the failed-start line in `main.ts` |

#### 1. "Log the few fields that help, never what the user typed"

A failed call is logged with its method, its path **without the query** (a search may contain an email), its status, its code and its request id. Never a body: a login error's request holds a password. Whatever else is passed to the logger is cleaned first: a key named like a password, token, secret, authorization or cookie is removed at any depth.

#### 2. "The right amount in production"

`NG_APP_LOG_LEVEL` chooses the least severe level shown: everything in development, warnings and errors in a production build. A wrong value stops the start with a message naming the variable, like the other settings. A 401 is logged as information, not a warning: it's how a session ends, and every first visit while signed out gets one.

#### 3. "Logging never breaks the app"

A destination that fails is ignored and the others still get the entry. The global error handler never throws. Destinations are pluggable: sending errors to Sentry or to the server later is one more provider, and no call site changes.

#### 4. "One id from the browser to the server"

Each API call gets a random id, in the format the back end keeps. A retry after a session refresh keeps it, since it is the same call. Browsers that lack `crypto.randomUUID` (plain HTTP outside localhost) get the same format another way.

#### 5. "A gap found on the back end"

The back end's CORS rules didn't list `X-Request-Id` among the headers a browser may send. On the same origin, the recommended setup, that doesn't matter; with the API on another origin, every call would have been blocked. It is now allowed, and the CORS test sends it.

### Verification

| Check | Result |
|---|---|
| Front end | Lint, format and contract checks, 197 tests (157 before), coverage about 96 %, the build |
| Back end | `clean verify`, 401 tests |
| Console calls left | The console sink and `main.ts` only; a second one in `main.ts` fails lint |
| No request-id interceptor | 6 tests fail |
| Sensitive keys kept | 2 tests fail |
| The error text and the query logged | 2 tests fail |
| The level ignored | 5 tests fail |
| A failing destination not caught | A test fails |
| The error handler not installed | 3 tests fail |
| `console.log` in a component | Lint fails |
| `X-Request-Id` taken out of the CORS headers | The back end's CORS test fails |

### Not done

- **Not checked in a real browser:** the id reaching the back end's log lines. Each side is tested on its own.
- **No remote destination yet:** errors stay in the user's browser console. The sinks make one easy to add when the project picks a service.

---

## TST-01 front end: real tests, a coverage gate, and a browser

> Stage B7 of the plan (section 8), the first step. Done in `ccbb637` (2026-12-27): 18 files, +612 / −59 lines. With it, **TST-01 is done** (the back end was `cb61425`).

### The problem

The issues before this one had already brought the front end to 197 unit tests and about 96 % coverage, and every area the prompt names was tested. Three gaps were left:

- Five specs were still the Angular CLI's "should create" stubs; `LoginForm`, the form every user meets first, had only 42 % of its lines run.
- Nothing stopped coverage from falling: a new feature could arrive without a single test.
- Nothing ran the app in a real browser against the real API. Each part was tested on its own; nobody checked that they work together.

### The fix

| Before | Now |
|---|---|
| Five "should create" stubs | Real tests: the login form's validation and what it emits, each session call's URL and method, the toast settings, the focus after a navigation |
| Coverage could drop silently | `npm run test:ci` fails below 90 % (85 % for branches), like the back end's JaCoCo gate |
| No browser test | Six Playwright tests in Chromium against a real back end, PostgreSQL and Redis, locally and on every push |

#### 1. "The browser found what the unit tests couldn't"

On the first end-to-end run, every test that signs in timed out: Playwright could not click **Sign in**, because something invisible lay on top of it. The password field's eye icon had never rendered (its PrimeNG component wasn't imported, and one name was misspelt). An empty `<svg>` takes a default size of 300 by 150 pixels, invisible, and it covered the button: a click there toggled the password's visibility instead of signing in. The icons are fixed, and a unit test now checks that every icon draws something, so this kind of bug fails without a browser too.

#### 2. "What a real browser checks"

The six tests follow a user: a wrong password, signing in, a direct link that comes back after signing in, a reload, signing out, Arabic. Along the way they check what only a browser shows: the session cookies are `HttpOnly` and `SameSite=Strict`, JavaScript can't read them, nothing about the session is in the browser's storage, and every API call carries a request id that the API sends back and writes on its own log lines.

#### 3. "No secret, anywhere"

The tests sign in as the back end's bootstrap admin, whose credentials come from environment variables only. On CI, the job generates every secret (database and Redis passwords, both JWT keys, the admin password) for that run, masks them in the log, and throws them away: nothing is stored in the repository or in GitHub. The back end starts outside the repository, so it can't read a developer's `.env` by accident.

#### 4. "A minimum, not a target"

The coverage minimum sits below today's figures (about 98 % and 96 %), so new code has room, but a feature without tests fails the build. It is raised when coverage grows, never lowered to let a change through.

### Verification

| Check | Result |
|---|---|
| Unit tests | 209 (197 before), coverage 98.4 % statements, 96.4 % branches |
| Coverage gate | A 99.5 % minimum fails the run, naming the figure |
| End-to-end, locally | 6 passed, against throwaway containers (stopped afterwards) |
| End-to-end, on CI | 6 passed in 12 seconds, the job under 2 minutes; passwords shown as `***` in the log |
| The login page ignoring the page to come back to | The direct-link e2e test fails |
| The icon imports removed | The icon unit test fails |
| Lock file and dependencies | `npm ci` with npm 10, and the vulnerability scan, both pass |

### Not done

- **"An admin creates a user who then signs in"** waits for an endpoint that creates users, in both the back-end and the browser journeys.
- **The end-to-end tests cover signing in only.** Each new feature should add its own journey.
- **Chromium only:** Firefox and WebKit would triple the run for a small app with no browser-specific code yet.

---

## OPS-01 front end: the front end's Docker image

> Stage B7 of the plan (section 8), the last step. Done in `fd0681c` (2026-12-27): 13 files, +282 / −20 lines. With it, **OPS-01 is done** (the back end was `89b6016` and `fb3174a`), and **stage B is complete**.

### The problem

The back end had an image since stage A7; the front end had none. To put the app on a server, someone would have had to pick a web server, write its configuration, decide how the browser reaches the API, and guess the security headers. Every one of those choices is easy to get subtly wrong.

### The fix

| Concern | The image |
|---|---|
| Build | Node 22.22.3 (the `.nvmrc` version), pinned by digest; `NG_APP_*` as build arguments; `.env` never copied in |
| Serving | nginx 1.30.6, unprivileged (uid 101, port 8080), pinned by digest; 62 MB |
| The API | `/api/` forwarded to the back end named by `API_UPSTREAM` at start: one origin for the browser, as the CSRF protection requires |
| Direct links | Any unknown path gets `index.html`, so the Angular router shows the page (or its 404) |
| Caching | Files with a content hash kept a year; everything else checked on each use, so a release shows at once; gzip |
| Security headers | A Content Security Policy, `nosniff`, no framing, referrer, permissions and opener policies; HSTS left to the HTTPS proxy |
| Health | `/healthz` for the container's `HEALTHCHECK`, independent of the back end |

#### 1. "The same image everywhere"

The back end's address is read when the container starts, not when it is built. The container refuses to start without it, or with a path in it, and says why. The `NG_APP_*` values are different: they are written into the JavaScript, so they are build arguments, and none may ever be a secret.

#### 2. "A strict policy, and a test that it doesn't break the app"

Scripts may only come from the app's own origin. Angular's critical-CSS step adds a small inline script, so it is turned off: the stylesheet loads normally. Styles must also be allowed inline, because Angular and PrimeNG insert them as the app runs. To prove the policy blocks nothing the app needs, every end-to-end test now fails if the page reports a policy violation or an uncaught error. Removing the inline-styles allowance made all six tests fail on their first style.

#### 3. "The port matters"

The first end-to-end run through nginx refused every sign-in with a 403. nginx's `$host` drops the port, so the back end compared the browser's `Origin: http://localhost:18090` with plain `localhost`, decided the request came from another site, and refused it. Keeping the port (`$http_host`) fixed it. Behind HTTPS in production the scheme matters the same way: nginx passes the outer proxy's `X-Forwarded-Proto` on, and the back end must run with `SERVER_FORWARD_HEADERS_STRATEGY=native`, which both READMEs now say.

#### 4. "Tested as it will run"

On CI, the end-to-end job now builds the image, fails if it would run as root, starts it in front of the real back end, and runs the six browser tests against it. The tests check the production build behind nginx, not the development server.

### Verification

| Check | Result |
|---|---|
| Start checks | No `API_UPSTREAM`, or one with a path: the container stops with a message |
| User | `nginx`, uid 101 |
| Headers, caching, gzip | As in the table above, checked with `curl` |
| Direct link, missing hashed file, back end down | `index.html`; 404; 502 |
| Health | `healthy` after the start period |
| End-to-end, against the image | 6 passed, with the policy watch on |
| Styles not allowed inline | All 6 tests fail with the policy message |
| `$host` put back | The 4 sign-in tests fail |
| CI's root check | Accepts the image, refuses a root one |

A LOG-01 test also failed once in a full run: it waited for a real 150 ms delay, and a busy machine pushed it past its 1-second limit. It now sets the delay to 0, and three full runs passed.

### Not done

- **This commit's CI run wasn't checked here:** `gh` was logged out by then.
- **Publishing the images and deploying them** are OPS-03 and OPS-04.
- **No HSTS in the image:** the HTTPS proxy in front must send it.

---

## Aligning the review file with the commits

> 2026-12-27, documentation only. Every issue in `issues and resolve prompts-correction.md` was checked against the git history; nothing was removed, only updates appended next to what they update.

### The problem

The review file is updated one issue at a time, as each is closed. Notes written early ("left for later", "still open", "stage B6") stayed as they were after later issues did the work, so the file said less than the code: two issues still showed as partial although nothing was left of them.

### What changed

| Issue | Before | Now |
|---|---|---|
| SEC-02 | Partial: the front end's `console` calls remained | Done: LOG-01's front end (`5d44610`) removed them, and ESLint refuses new ones |
| HYG-01 | Partial: the front-end items remained | Done: each item was finished by a later issue (FE-08, FE-07, FE-01, LOG-01); a table in the sticker says which |
| OPS-01 | Done for the back end | Done: the front-end image (`fd0681c`) |
| FE-01 | The missing test file had no commit named | Its follow-up commit, `92e6c17` |
| FE-07, FE-09, ERR-01, ARC-02, FE-05, OPS-02, SEC-08, CFG-04 | Notes pointing to later work | Each note now says where that work was done |
| TST-01 | Logout's 200 "waits for stage B" | Stage B is done and logout still answers 200: marked **decision pending**, with a ready prompt for the change |
| Section 8 | B5, B6 and B7 without a completion mark | Each marked complete, and **stage B complete** |

Totals: 52 done · 0 partial · 4 open · 2 obsolete · 1 deferred (before: 50 done, 2 partial).

### How it was checked

- Every commit that names an issue was looked up in the file by its hash: only two were missing (`fd0681c` and `92e6c17`).
- Every "left for later", "still open" or stage reference was read in context and checked against the code.
- A script compared the file before and after: of the 26 lines touched, each keeps its old text, with additions; only three status labels changed, each keeping its history ("partial until then", "Back end (date)").

### Still open

- **Logout's status code** (200 or 204): a decision, not a defect.
- **ERR-01's first note** (errors raised before Spring MVC get Spring Boot's body) was not rechecked.

---

## Step 1.6: the administrator creates accounts

> Stage C1 of the plan (section 8). Done in `a98f89e` (2026-12-27): 13 files, +656 / −25 lines. First committed as `8ddb07a` under a copy of the previous docs commit's message, then reworded and force-pushed as `a98f89e`, with the same content.

### The problem

Phase 1 removed self-registration: an administrator creates the accounts. But the endpoint for it was never built, so the bootstrap administrator was the only account the application could ever have. The service method existed, but nothing called it.

### The fix

`POST /users`, for whoever holds `user:create`:

| Request | Answer |
|---|---|
| Valid, role allowed | **201** with the account: id, email, names, role, enabled, creation time. Never the password or its hash |
| Invalid body | **400**, every wrong field named |
| Without `user:create` | **403** |
| A role granting more than the caller holds | **403** |
| Unknown role | **404** |
| Email already used, whatever its case | **409** |

Most of the groundwork was already there from earlier issues: emails stored normalized, one password policy, the 409, the audit event, the creation time filled by the database layer. This step adds the endpoint, the response DTO and the tests.

#### 1. "You can't give what you don't have"

The prompt only asked for `user:create`. That leaves a hole: a role with only `user:create` (an office assistant, say) could create an **ADMIN** account with a password of their choosing, then sign in with it. So the service also checks that every permission of the chosen role is one the caller holds. An administrator holds them all, so they still create other administrators, as the prompt wanted. USER has none, so anyone allowed to create accounts can create members. With the check removed, two tests fail: the escalation really went through (201).

#### 2. "No Location header"

A `201 Created` usually says where the new thing lives. But `GET /users/{id}` was removed earlier as unused, so the header would point to a page that answers 404. Like `POST /roles`, the endpoint returns the account in the body instead.

#### 3. "A space is not a mistake"

The tests found that an email pasted with a space before or after it was refused as "not well formatted", while sign-in accepts the same text. The request now trims the email before checking it, so the two agree.

#### 4. "The journey is complete"

The browser-like journey test now has its second half: the administrator creates a member, the member signs in (with the email typed in another case), sees their own profile, and is refused (403) both account creation and the roles list. The logging test creates its member the same way, and checks the audit line names the administrator as the one who acted, without the password or the email.

### Verification

| Check | Result |
|---|---|
| Full back-end build | **416 tests** pass (15 new), coverage 95.4 % lines / 78.9 % branches, Checkstyle, formatting |
| Escalation check removed | 2 tests fail (201 instead of 403) |
| API contract | Updated; one success status (201); the front end's generated types match (`check:api`) and it builds |

### Not done

- **No screen** to create accounts: the feature freeze holds until Phase 1 is merged. A browser test of a member signing in comes with that screen.
- **Changing or removing accounts** (`user:update`, `user:delete`) is not part of Phase 1.

---

## Step 1.7: Phase 1, checked on the real application

> Stage C2 of the plan (section 8), the last step. The checks ran on 2026-12-27; the one fix they needed is `b223d1f` (1 file, +15 / −6). **Not finished yet:** the pull request to `main` is still to open and merge. *(Update: merged the same day as PR #6, see "Merged" at the end of this section.)*

### The problem

The tests prove each piece. Before merging months of work into `main`, Phase 1's own promise had to be checked once on the application as it will run: the production image, an empty database, a real browser. Tests run with test settings; a production setting can break what every test passes.

### What was checked

The back end's production image, on an empty database, in throwaway containers (removed afterwards, with their random secrets):

| Phase 1 promised | Seen |
|---|---|
| It starts on an empty database and creates the administrator | Yes: the tables, the permissions, the two roles and the admin, in one start |
| It runs without Redis | Yes: people can sign in; their session just can't be renewed. Once Redis started, renewal worked, without restarting anything |
| Nobody can register any more | The old sign-up, activation and LDAP addresses all answer "sign in first" |
| The administrator creates accounts | Yes, and the same email in capitals is refused |
| A new member can't do administration | Signs in, sees their profile, refused account creation and the roles |
| Secrets never reach the logs | In the run without Redis: the passwords, the 9 cookie values, the member's email, none in the log. The run with Redis, which had refresh tokens, wasn't scanned, and no test checks the log for them yet |
| The builds pass | 416 back-end tests, 209 front-end tests, both builds |

The six browser tests then ran through the front end's image, against this production back end and then a development one.

### Found and fixed

The browser tests looked for the session cookies by their development names. In production they're called `__Host-access_token` and `__Secure-refresh_token`, so one test failed. Two checks were worse: they assert that no session cookie is left after signing out, so against production they would have passed however many cookies were left. The tests now recognise both names (`b223d1f`), and all six pass against both profiles.

### The pull request

The branch is 119 commits ahead of `main`, nothing behind, and merges without conflicts. The description is written: Phase 1, the rest of the branch, these checks, notes for deploying. One instruction matters: **merge it with a merge commit**. A squash or rebase gives every commit a new hash, and the review file and this file quote about a hundred of them.

### Left

- ~~**Open the pull request**, check its CI, merge it with a merge commit. Then step 1.7 is done, and so is stage C.~~ Done, see below.
- **A small gap:** no test checks that a refresh token's value stays out of the log; one assertion in the logging test would close it.
- **Stage D:** publishing the images (OPS-03) and deploying them (OPS-04).

### Merged

The pull request was opened as **PR #6** with the prepared description, and merged on 2026-12-27.

| Check | Result |
|---|---|
| Before the merge | GitHub: no conflicts; all 14 checks passed (each workflow ran twice, for the push and for the pull request) |
| How it was merged | A merge commit, `4283ffe`, joining the old `main` and the branch: all 121 commits keep their hashes, so the references in both documents still work |
| After the merge | `main` holds exactly the branch's files; all 11 checks passed on `main`, among them Dependabot's first runs, which only start from `main` |

With this, **Phase 1 is done**: no self-registration, an administrator created on the first start, and accounts created by that administrator, all checked on the production image and now in `main`. What remains of the plan is stage D: publishing the images (OPS-03) and deploying them (OPS-04).
