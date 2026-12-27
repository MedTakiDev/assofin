# Assofin

Association financial management: a Spring Boot 4 / Java 21 API (`assofin/`) and an Angular 22 front end (`assofin-frontend/`).

## Architecture

```text
Browser ── HTTPS ──> reverse proxy ──> Angular app (assofin-frontend/)
                                  └──> /api/v1 ──> Spring Boot API (assofin/, port 8080)
                                                     ├─ PostgreSQL: all business data (Flyway migrations)
                                                     ├─ Redis: refresh-token sessions, login limits
                                                     └─ SMTP: emails
                    internal network ──> Actuator (port 8081): probes, metrics, Prometheus
```

- **Sign-in:** a short access token and a rotated refresh token, both in HttpOnly cookies; never in JavaScript. See `refresh token explained.md`.
- **CSRF:** every POST, PUT, PATCH and DELETE except login needs an `X-XSRF-TOKEN` header copied from the `XSRF-TOKEN` cookie; Angular sends it. So the app and the API must share one origin. See `docs/adr/0001-csrf-with-cookie-jwt.md`.
- **Authorization:** permissions (`role:read`, ...) granted to roles; every endpoint is denied unless it names one.
- **Accounts:** no self-registration. The administrator created at first start creates the other accounts with `POST /users` (`user:create`), choosing their role and first password. Nobody can give an account a permission they don't hold themselves, so `user:create` alone can't create an administrator.
- **Errors:** one format everywhere, RFC 9457 Problem Details, with a stable `code` and the request's `requestId`.
- **Back-end layout:** `shared/` holds what every feature uses (security, errors, logging, persistence, mail) and never depends on a feature; each feature (`auth`, `user`, `role`, `permission`) has its `controller`, `service`, `repository`, `entity`, `dto` packages. `bootstrap/` seeds the database at startup. `ArchitectureTest` enforces this.

## Run the back end locally

**Prerequisites:** Java 21 and Docker.

```bash
# 1. Create your local settings
cp .env.example .env

# 2. Generate two different JWT keys: one for JWT_SECRET_KEY, one for JWT_REFRESH_SECRET in .env
openssl rand -base64 32
openssl rand -base64 32

# 3. Start PostgreSQL, Redis and MailDev and wait until they are healthy (they keep running until "docker compose stop")
docker compose up -d --wait
```

**4. Start the application in IntelliJ:** in the `AssofinApplication` run configuration, set the repository's `.env` as the env file. It provides `SPRING_PROFILES_ACTIVE=dev`, and the `dev` profile reads the rest.

From a terminal instead: `cd assofin && SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run`

The API runs on `http://localhost:8080/api/v1`, and Swagger UI on `http://localhost:8080/api/v1/swagger-ui.html`.

The first start creates the administrator from `ADMIN_EMAIL` and `ADMIN_PASSWORD`. Sign in with them; other accounts are created with `POST /users` (Swagger UI shows the body).

## Profiles

| Where | Profile | Set by |
|---|---|---|
| Your machine | `dev` | `.env` through IntelliJ, or the terminal command above |
| Every server (staging, production) | `prod` | The deployment platform |
| Tests and CI | `test` | `@ActiveProfiles` in the tests, no variable needed |

There is no fallback. **If startup stops with `Profile '${SPRING_PROFILES_ACTIVE}' must contain a letter…`, the variable isn't set.** Locally, check that the IntelliJ run configuration uses the repository `.env` as its env file. On a server, set `SPRING_PROFILES_ACTIVE=prod`.

`application.yml` holds the production values. Only `application-dev.yml` relaxes them for local HTTP: a plain `access_token` cookie without `Secure`, Swagger UI and SQL logging. So an empty or misspelled profile still runs with production-safe settings. **Every server must use HTTPS:** the production cookie (`__Host-access_token`, `Secure`) is never sent over plain HTTP.

## How configuration works

`application.yml` holds every shared setting, each read from one environment variable. The profile files only hold what differs.

`.env` is for local development only. Spring Boot reads it in the `dev` profile, and Docker Compose reads it automatically. It holds real secrets and is ignored by git. Never commit it.

**Order of precedence, strongest first:**

1. Real environment variables
2. `.env` (`dev` profile only)
3. `application-dev.yml` or `application-prod.yml`
4. `application.yml`

Production has no `.env`. Its secrets are injected as real environment variables by the deployment platform.

**`.env` format rules.** Several tools read this file, and they parse it differently. Every setting must look exactly like this, with no spaces around `=` and no quotes:

```bash
KEY=value
```

Comments go on their own line. A comment after a value becomes part of the value: `POSTGRES_PASSWORD=secret #old` makes the password `secret #old`.

## Production environment variables

Production has no `.env`. The deployment platform injects these as real environment variables. A missing required variable stops the application at startup.

| Variable | Required | Example |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Yes | `prod` (exactly) |
| `POSTGRES_HOST` | Yes | `db.internal` |
| `POSTGRES_PORT` | No, default `5432` | `5432` |
| `POSTGRES_DB` | Yes | `assofin` |
| `POSTGRES_USER` | Yes | `assofin` |
| `POSTGRES_PASSWORD` | Yes | (secret) |
| `JWT_SECRET_KEY` | Yes | (secret, `openssl rand -base64 32`) |
| `JWT_REFRESH_SECRET` | Yes | (secret, another `openssl rand -base64 32`; not the same as `JWT_SECRET_KEY`) |
| `JWT_EXPIRATION` | Yes | `15m` (the refresh token renews it) |
| `REDIS_HOST` | Yes | `redis.internal` |
| `REDIS_PORT` | No, default `6379` | `6379` |
| `REDIS_PASSWORD` | Yes | (secret) |
| `CORS_ALLOWED_ORIGINS` | Yes | `https://app.example.org` |
| `MAIL_HOST` | Yes | `smtp.example.org` |
| `MAIL_PORT` | Yes | `587` |
| `MAIL_FROM` | Yes | `no-reply@assofin.org` (a domain the SMTP server may send for) |
| `MAIL_USERNAME` | No | `assofin` |
| `MAIL_PASSWORD` | No | (secret) |
| `MAIL_SMTP_AUTH` | No, default `true` | `true` |
| `MAIL_SMTP_STARTTLS` | No, default `true` | `true` |
| `ADMIN_EMAIL` | First start only | `admin@example.org` |
| `ADMIN_PASSWORD` | First start only | (secret, 12+ characters) |
| `ADMIN_FIRSTNAME`, `ADMIN_LASTNAME` | No | `System`, `Administrator` |
| `MANAGEMENT_PORT` | No, default `8081` | `8081` (Actuator; keep it off the public network) |
| `DB_POOL_SIZE` | No, default `10` | `10` (per instance) |

`ProductionProfileStartupTest` starts the application with exactly the required variables, so this table and the code can't drift apart.

**Behind a reverse proxy**, set `SERVER_FORWARD_HEADERS_STRATEGY=native`. Login and refresh limits (SEC-06) count per client address, and without this setting every client has the proxy's address: one guesser would block everyone. Tomcat then takes the client address from `X-Forwarded-For`, trusting the header only from private addresses; if the proxy has a public one, list it in `SERVER_TOMCAT_REMOTEIP_INTERNAL_PROXIES`. Never enable it without a proxy: clients could then choose their own address.

## Deploy the back end

```bash
cd assofin
docker build -t assofin-backend .
docker run -d --name assofin -p 8080:8080 --env-file prod.env assofin-backend
```

- **The image** runs as an unprivileged user (uid 10001) on a Java 21 runtime, from base images pinned by digest. It holds no configuration: every setting comes from the environment (table above). CI builds it on every push; publishing it to a registry comes later (OPS-03, OPS-04).
- **Ports:** publish only 8080, behind the reverse proxy that terminates HTTPS. Port 8081 (Actuator) is for the orchestrator and Prometheus on the internal network.
- **Probes** (port 8081, no login):

  | Path | Meaning | Use it for |
  |---|---|---|
  | `/actuator/health/liveness` | The process works | Restart when it fails |
  | `/actuator/health/readiness` | It can serve: the database answers | Send traffic only when it passes; the image's `HEALTHCHECK` uses it |
  | `/actuator/health` | Every component, Redis and mail included | Dashboards and alerts. Redis or mail being down shows here without stopping traffic: logins still work without Redis, and only some requests need mail |
  | `/actuator/prometheus` | Metrics (JVM, HTTP, database pool) | Prometheus scraping |

- **Stopping:** on SIGTERM the API stops taking requests and lets those in progress finish, for at most 20 seconds. Give it longer than that: `docker stop -t 30` (Docker's default is 10 s).
- **Database pool:** 10 connections per instance by default, and a request waits at most 5 s for one. With several instances, check that their total stays under PostgreSQL's `max_connections`.

## Deploy the front end

```bash
cd assofin-frontend
docker build -t assofin-frontend .
docker run -d --name assofin-web -p 8080:8080 -e API_UPSTREAM=http://assofin:8080 assofin-frontend
```

The image serves the app with nginx and forwards `/api/` to the back end, so the browser sees one origin, as the CSRF protection requires. Put the HTTPS proxy in front of this container only; the back end's port 8080 then needs no outside access. Set `SERVER_FORWARD_HEADERS_STRATEGY=native` on the back end (see above): nginx passes on the browser's address, host and scheme. Build arguments, headers and caching: `assofin-frontend/README.md`, "Docker image".

## Add a feature

Take `role/` as the model:

1. **Package** `com.association.assofin.<feature>` with `controller`, `service`, `repository`, `entity`, `dto` (`request`, `response`) and `mapper`. A feature may use `shared/`; `shared/` never uses a feature.
2. **Table:** a new Flyway migration `assofin/src/main/resources/db/migration/V<n>__<description>.sql`. Never edit one that has already run.
3. **Permissions:** an enum implementing `PermissionDefinition` (`<feature>:create`, `<feature>:read`, ...) with a `Names` class of constants, and a `@Component` implementing `PermissionProvider` that returns them. At startup they are created in the database and granted to `ADMIN`.
4. **Endpoints:** annotate each controller method with `@RequiresPermission(<Feature>Permissions.Names.READ)`. A method without it can only be reached when signed in, and nothing is public unless listed in `PublicEndpoints`.
5. **Errors:** throw a `BusinessException` subclass (`ResourceNotFoundException`, `ResourceAlreadyExistsException`, `BusinessRuleException`) with a code from `BusinessErrorCodes`; the error format follows.
6. **Audit:** for a security-relevant change, add an `AuditEvent` and call `AuditLogger` in the service.
7. **Tests:** an integration test with Testcontainers next to the existing ones (`role/controller/RoleManagementTest`), and `./mvnw clean verify`.
8. **Contract:** a new endpoint or DTO changes the API contract, so `OpenApiContractTest` fails until you update it (see [API contract](#api-contract)). DTOs are records with a public `@Schema(name = ...)`; a field is required unless it is `@Nullable`; permission lists carry `@PermissionValues`.

## Logs

- **Format:** readable text locally; one JSON object per line in production (`prod` profile, Elastic Common Schema), for a log aggregator.
- **Request id:** every response has an `X-Request-Id` header (a valid one sent by the client is kept; the front end sends one with every call, and its console lines quote it). Every log line of the request carries it, plus the user's id once signed in, and every error body has it as `requestId`. To investigate an error a user reports, search the logs for that id.
- **Audit trail:** security events go to the logger named `AUDIT` (login success, failure and throttling, logout, access denied, stolen refresh token, user and role changes). Its fields are under `audit.` in the JSON. Emails are masked (`j***@domain.com`); passwords, tokens and request bodies are never logged. Route this logger to a store kept longer if your rules require it.
- **Guardrails:** the build fails on a print to the standard streams or a `printStackTrace` call, even commented out (Checkstyle), and ArchitectureTest checks the same in the compiled code.

## Database migrations

The schema is managed by **Flyway**, in every profile. The migrations are in `assofin/src/main/resources/db/migration` and run automatically at startup, in version order. Hibernate only validates (`ddl-auto: validate`): if the entities don't match the tables, the application stops at startup.

- **To change the schema**, add a new file `V<next number>__<what_it_does>.sql` (two underscores), for example `V2__add_member_table.sql`, and change the entity in the same commit. The tests run every migration on a fresh PostgreSQL, so a mismatch fails the build.
- **Never edit a migration that has run anywhere.** Flyway stores a checksum of each applied file and refuses to start if it changed.
- **Seed data isn't in migrations.** Permissions, roles and the first admin come from the code at startup (`bootstrap/`).
- **A local database created before Flyway** (by Hibernate's `ddl-auto: update`) makes startup fail with "Found non-empty schema(s) without schema history table". Recreate it once: `docker compose down -v`, then `docker compose up -d --wait`. This deletes the local data.

## Tests

```bash
cd assofin
./mvnw verify
```

Tests need Docker (Testcontainers) but not `.env`. They start real PostgreSQL and Redis containers and run against them; nothing is mocked except where a test says so.

- **Most tests** call the API through MockMvc with the full security chain, and assert the status code and the Problem Details body.
- **`UserJourneyTest`** runs the real server and a client that keeps cookies like a browser: sign in, use the API, renew the session, sign out.
- **`ArchitectureTest`** checks the package rules (ArchUnit).
- **Coverage:** `verify` fails below 90 % of lines or 75 % of branches (`jacoco.minimum.*` in `pom.xml`). The report is in `assofin/target/site/jacoco/index.html`. If a change falls below, add tests rather than lowering the minimum.

One class: `./mvnw test -Dtest=RoleManagementTest`.

## API contract

`docs/api/openapi.json` is the API's OpenAPI document, committed, so every API change shows as a diff in the pull request (FE-05). The front end generates its TypeScript types from it.

- **`OpenApiContractTest`** fails when the running API no longer matches the file. The file is normalized so it changes only with the API: keys sorted, no server URL, version `0.0.0`. Its path is the `openapi.contract` property in `assofin/pom.xml`; the front end's is in `assofin-frontend/api-contract.config.cjs`.
- **Names are public:** every DTO record has `@Schema(name = "...")` (`UserProfile`, `Role`, `LoginRequest`...), so renaming a Java class doesn't change the contract. The test fails if a `...DTO` name leaks in. Generic wrappers keep springdoc's composed name (`PageResponseRole`).
- **Fields:** a record field is required unless annotated `@Nullable`, which also allows `null` (`RecordNullabilityModelConverter`). A field of permission values is marked `@PermissionValues` and typed as the `Permission` enum, every permission of `PermissionRegistry`.
- **Status codes:** a handler declares a status other than 200 with `@ResponseStatus`, which sets the real status and the documented one. A handler that builds its own `ResponseEntity` must document it with `@ApiResponse` (`ArchitectureTest`).
- **When the change is intended:**

  ```bash
  cd assofin && ./mvnw test -Dtest=OpenApiContractTest -Dopenapi.update   # updates docs/api/openapi.json
  cd ../assofin-frontend && npm run generate:api                         # updates the TypeScript types
  ```

  Commit both. Front-end CI (`npm run check:api`) fails if the contract isn't a valid OpenAPI document or the generated types don't match it.

## Code formatting

Java code is formatted by [Spotless](https://github.com/diffplug/spotless) with the Palantir Java Format style (120 columns, 4-space indents, unused imports removed). `./mvnw verify` fails on unformatted code, so format before committing:

```bash
cd assofin
./mvnw spotless:apply
```

To format the same way in IntelliJ IDEA, install the `palantir-java-format` plugin and enable it in *Settings → palantir-java-format*.

Line endings are LF everywhere, on Windows too, set by `.gitattributes`. Only Windows scripts (`*.cmd`, `*.bat`, `*.ps1`) keep CRLF.

The commit that first formatted the whole code base is listed in `.git-blame-ignore-revs`, so blame shows who really wrote each line. GitHub uses it automatically; for a local `git blame`, run once:

```bash
git config blame.ignoreRevsFile .git-blame-ignore-revs
```

## Continuous integration

GitHub Actions runs `.github/workflows/backend-ci.yml` and `.github/workflows/frontend-ci.yml` on every push and on pull requests to `main`:

| Job | What it does | When it fails, locally run |
|---|---|---|
| Build and test | `./mvnw verify`: compile, build rules (Maven Enforcer), all tests (including the ArchUnit architecture rules) and the formatting check | `cd assofin && ./mvnw -B -ntp verify`; for a formatting failure, `./mvnw spotless:apply` |
| Dependency scan | OSV-Scanner on the SBOM of the build | See the vulnerability id in the job log |
| Docker image | Builds the back-end image and checks it doesn't run as root (not published) | `cd assofin && docker build -t assofin-backend .` |
| Front end: lint, test and build | `npm ci`, ESLint, the Prettier check, the unit tests with coverage, the production build | `cd assofin-frontend && npm ci && npm run lint && npm run format:check && npm run test:ci && npm run build`; for formatting, `npm run format` |
| Front end: dependency scan | OSV-Scanner on `assofin-frontend/package-lock.json` | See the vulnerability id in the job log |
| Secret scan | gitleaks over the whole git history | `docker run --rm -v "$PWD:/repo:ro" ghcr.io/gitleaks/gitleaks:v8.30.1 git /repo --config /repo/.gitleaks.toml --redact` |

A failed build keeps its test reports as an artifact on the run's page: `test-reports` (back end), `frontend-test-results` (front end).

**A reported vulnerability:** update the dependency. Only if no fixed version exists, or the vulnerable code can't be reached, add it to `assofin/osv-scanner.toml` (back end) or `assofin-frontend/osv-scanner.toml` (front end) with a reason and an expiry date.

**A reported secret:** treat it as compromised and change it wherever it is used. Deleting it from git is not enough, because it stays in the history.
