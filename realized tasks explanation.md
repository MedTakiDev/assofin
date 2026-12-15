# Realized tasks: explanations

This file explains what was done for each completed task, and why. The issue list and fix prompts are in `issues and resolve prompts-correction.md`. Tasks are listed in the order they were done.

| Task | Stage | Commit | Status |
|---|---|---|---|
| [CFG-04](#cfg-04-hard-coded-values-from-another-project-and-placeholders) | A1 | `10a38c5`, closed on paper in `09736d5` | ✅ DONE |
| [HYG-01](#hyg-01-code-hygiene-back-end) | A2 | `6e699df` | 🟡 PARTIAL (back end done) |
| [ARC-02](#arc-02-package-layout-and-architecture-tests) | A2 | `47b3f2e` | ✅ DONE |
| [HYG-01, part 2](#hyg-01-part-2-spotless-formatting-and-line-endings) | A2 | `6d4f8de`, `b61269c` | ✅ back end done; front end in stage B6 |

With HYG-01 part 2, **stage A2 is complete**. Next is stage A3 (persistence).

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
