# Refresh tokens: how they work, why Redis, and how good the design is

> Scope: the back end of AUTH-01, committed in `db3bf4e`, with the corrections of `6662806` (2026-12-26): the losing tab gets 204, and logout answers 503 when Redis can't confirm. AUTH-02 will replace the token format; this file describes AUTH-01.
> The front end doesn't use it yet, so it appears here only as "the client".
> Checked by reading the code and running the 41 refresh-token, Redis-outage and cookie tests: all pass.
> The weaknesses in section 6 come from reading the code; no test reproduces them yet.

**Contents:** [1. Summary](#1-summary) · [2. The two tokens](#2-the-two-tokens) · [3. Life cycle](#3-life-cycle) · [4. Why Redis](#4-why-redis) · [5. What is well engineered](#5-what-is-well-engineered) · [6. Weaknesses](#6-weaknesses) · [7. Code map](#7-code-map) · [8. New authentication flow](#8-the-new-authentication-flow) · [9. Every change](#9-every-change-why-and-what-it-is-linked-to) · [10. Java constructs](#10-the-java-constructs-and-why-they-are-used) · [11. How Redis works here](#11-how-redis-works-here) · [12. Methods and names](#12-the-methods-and-their-names) · [13. Before committing](#13-two-small-things-to-fix-before-committing)

---

## 1. Summary

After login, the browser holds two cookies: a short-lived **access token** that opens the API, and a longer-lived **refresh token** whose only job is to get a new access token. Each refresh token works **once**. Using it returns a new pair and marks the old one as spent. If a spent token comes back later, the server assumes that it was stolen and ends the whole session.

**Verdict: a solid design, and safe when it fails.** The hard parts (atomic rotation, theft detection, hashed storage, behavior during an outage) are done correctly and tested. No weakness I found lets an attacker in directly. The main ones are:

1. A refresh whose response gets lost logs the user out and raises a false theft alert.
2. The client can't tell "another tab just refreshed" from "your session is over".
3. "Revoke all sessions" exists, but nothing calls it yet.

Redis is a good fit, but not the only possible one: PostgreSQL could also do this job at your scale ([section 4](#4-why-redis)).

---

## 2. The two tokens

|                       | Access token                                                  | Refresh token                                 |
| --------------------- | ------------------------------------------------------------- | --------------------------------------------- |
| Format                | Signed JWT                                                    | 256 random bits, no meaning by itself         |
| Lifetime              | `JWT_EXPIRATION`, 15 min in `.env.example`                    | 8 h unused, 7 days at most                    |
| Sent to               | Every endpoint                                                | `/api/v1/auth/*` only                         |
| Checked with          | The signature, then the user is loaded from PostgreSQL        | Redis, then the user is loaded from PostgreSQL |
| Stored on the server  | No                                                            | Yes, as a SHA-256 hash                        |
| Can be revoked        | Not individually; disabling or locking the user blocks it     | Yes, immediately                              |
| Production cookie     | `__Host-access_token`                                         | `__Secure-refresh_token`                      |

**Why two?** With a single long-lived JWT, a stolen copy works until it expires and logout can't stop it. With a single short one, users must log in every 15 minutes. Two tokens give a short exposure and a long session.

Both cookies are `HttpOnly` (JavaScript can't read them), `Secure` (HTTPS only, relaxed in dev) and `SameSite=Strict` (not sent on requests coming from other sites).

### What a "family" is

A **family** is one login on one device. All tokens obtained by successive refreshes belong to it. Ending the family makes all of them useless at once.

```text
Login on the laptop  ->  family A:  token 1 (spent) -> token 2 (spent) -> token 3 (active)
Login on the phone   ->  family B:  token 1 (active)
```

### What Redis contains

Every key starts with `assofin:refresh:`.

| Key              | Content                                                          | Expires                                                    |
| ---------------- | ---------------------------------------------------------------- | ---------------------------------------------------------- |
| `token:<sha256>` | family, user, email, absolute end, `active` or `rotated`, rotation time | Active: after 8 h. Rotated: at the session's absolute end |
| `family:<uuid>`  | user, email, absolute end                                        | At the session's absolute end                              |
| `user:<id>`      | The set of the user's family ids                                 | With the user's longest session                            |

Two ideas make this work:

- **The family key is the switch.** A token is valid only while its family key exists, so deleting that one key ends the session without searching for its tokens.
- **Spent tokens are kept, not deleted.** Otherwise a stolen, already used token would look merely unknown, and the theft would go unnoticed.

---

## 3. Life cycle

### State of one refresh token

```mermaid
stateDiagram-v2
    [*] --> Active: login, or a previous refresh
    Active --> Rotated: used for a refresh
    Active --> Dead: 8 h unused, 7 days since login, or family ended
    Rotated --> Rotated: sent again within 10 s (refused, session lives)
    Rotated --> Dead: sent again after 10 s (theft, family ended)
    Rotated --> Dead: 7 days since login, or family ended
    Dead --> [*]
```

### Step 1: login, `POST /auth/login`

1. Spring Security checks the email and password.
2. The server creates the JWT.
3. It generates a random refresh token and a new family id.
4. `refresh-create.lua` stores the token's hash, the family and the user's family set in one step.
5. Both tokens are sent as cookies, never in the response body.

### Step 2: normal requests

Only the access token is used. **Redis isn't contacted**, so it adds no latency and its outage doesn't affect signed-in users.

### Step 3: refresh, `POST /auth/refresh`

When the access token has expired, the API answers 401 and the client calls this endpoint.

```mermaid
sequenceDiagram
    participant C as Client
    participant A as Back end
    participant R as Redis
    participant P as PostgreSQL
    C->>A: POST /auth/refresh (cookie: token 1)
    A->>A: generate token 2, hash both
    A->>R: refresh-rotate.lua (hash 1, hash 2)
    R->>R: token 1 = rotated, token 2 = active
    R-->>A: ROTATED, user, email
    A->>P: reload the user
    P-->>A: exists, enabled, not locked
    A-->>C: 204 + new access cookie + token 2
```

The user is reloaded on purpose: someone disabled, locked or deleted since login can't renew, and that session is revoked.

The script can answer:

| Result    | Meaning                                     | HTTP | Cookies cleared? | Session        |
| --------- | ------------------------------------------- | ---- | ---------------- | -------------- |
| `ROTATED` | Success                                     | 204  | Replaced         | Continues      |
| `RACE`    | Already used, 10 s ago or less              | 204, no `Set-Cookie` | **No**  | Continues      |
| `REUSE`   | Already used, more than 10 s ago            | 401  | Yes              | **Ended**, with an event |
| `UNKNOWN` | Never existed, or expired                   | 401  | Yes              | Over           |
| `REVOKED` | The family was ended                        | 401  | Yes              | Over           |
| `EXPIRED` | 7 days since login                          | 401  | Yes              | Over           |

### Two time limits

- **Idle, 8 h:** each refresh starts a new 8 h period. An abandoned session dies by itself.
- **Absolute, 7 days:** set at login and never extended. Even a very active session, or a thief who keeps refreshing, stops there.

### Theft detection, by example

1. A thief copies token 1.
2. The user refreshes: token 1 is spent, token 2 is active.
3. The thief sends token 1 more than 10 s later: `REUSE`. The family is deleted, so token 2 stops working too.

If the thief refreshes first, the user is the one who sends the spent token, with the same result. The server can't know who is legitimate, so it ends the session for both, and only the real user can log in again.

Two limits come with any design of this type:

- Detection needs **both** parties to use the token. If the user never comes back, the thief can continue until the 7-day limit.
- An access token already issued keeps working until it expires (15 min, plus 30 s of clock tolerance).

### Why the 10-second grace?

Two tabs can refresh at the same moment with the same token. That isn't theft. The first wins; the second gets **204 without any `Set-Cookie`** (since `6662806`; it was 401 before), so it neither replaces nor clears the cookies the browser is receiving from the winner. The client treats both 204s the same way and retries its request. The grace **never issues a second token**, so it gives a thief nothing.

### Step 4: the end

| Event                      | What happens                                                            |
| -------------------------- | ----------------------------------------------------------------------- |
| Logout                     | The family is deleted and both cookies are cleared. Other devices stay signed in |
| 8 h unused, or 7 days      | Redis expires the keys by itself                                        |
| Theft detected             | The family is deleted, a warning is logged, an event is published       |
| User disabled or locked    | Blocked at the next request; the session is revoked at the next refresh |
| `revokeAllForUser`         | Every device is signed out. **Not called anywhere yet**                 |

### When Redis is down

| Action                          | Result                                                                |
| ------------------------------- | --------------------------------------------------------------------- |
| Request with a valid access token | Works                                                               |
| Login                           | Works, without a refresh token: the session ends with the access token |
| Refresh                         | 503, and the cookies are kept so the client can retry                 |
| Logout                          | Cookies cleared, then **503 `SESSION_REVOCATION_UNAVAILABLE`**: the session isn't revoked on the server, and the answer says so (since `6662806`) |

---

## 4. Why Redis

First, **why store anything?** Because revocation, one-time use and theft detection all need the server to remember something. A purely stateless refresh token can't offer them.

### What Redis brings here

| Benefit                    | In this implementation                                                                 |
| -------------------------- | -------------------------------------------------------------------------------------- |
| **Automatic expiry**       | Each key has its own lifetime. No cleanup job and no table that keeps growing           |
| **Atomic operations**      | A Lua script runs without any other command in between, so of 16 simultaneous refreshes exactly one wins (tested) |
| **Shared by all instances** | Several back-end servers would see the same sessions, unlike a Java `Map` in memory   |
| **Survives an application restart** | Deploying a new version doesn't log anyone out                                |
| **Fast, simple access**    | One lookup by key, held in memory                                                      |
| **Separate from business data** | Temporary session writes don't go to the financial database                       |
| **Useful again soon**      | SEC-06 (login rate limiting) needs the same kind of expiring counters                  |

### What it costs

- One more service to run, secure, monitor and back up.
- One more thing that can fail, which is why the code handles outages explicitly.
- Weaker durability than PostgreSQL. With `appendonly yes` and Redis's default settings, a crash can lose about the last second of writes: a logout or a rotation from that second could be undone.

### Could PostgreSQL have done it?

**Yes.** A `refresh_token` table with `UPDATE ... WHERE state = 'active'` would also give exactly one winner, with stronger durability and no new service. You would write a cleanup job and accept more writes in the main database.

Speed isn't the deciding argument here: a refresh happens about every 15 minutes per user, and each API request already runs a PostgreSQL query to load the user. The real arguments for Redis are **automatic expiry, simple atomic scripts, and reuse for rate limiting**. If SEC-06 goes ahead with Redis, the choice is well justified. If refresh tokens remained its only use, PostgreSQL would be the simpler system.

The choice is also reversible: the rest of the code only knows the `RefreshTokenStore` interface.

---

## 5. What is well engineered

- **Atomic rotation.** Reading the state and changing it happen in one script. Done in separate Java calls, two requests could both see "active" and both win.
- **Only hashes are stored.** Reading Redis doesn't give usable tokens. Plain SHA-256 is right here: slow hashing such as bcrypt protects guessable passwords, not 256 random bits.
- **An opaque token, not a JWT.** The server looks it up anyway, so a JWT would only add size and readable content.
- **A narrow cookie path.** The refresh token travels only to `/auth/*`, so it is exposed far less often.
- **Clean separation.** The service holds the rules, `RefreshTokenStore` is the contract, and Redis stays in one class.
- **Explicit results.** Sealed types (`Rotated`/`Rejected`, `Renewed`/`Refused`) make the compiler check that every case is handled.
- **Considered failure behavior.** 2 s timeouts, a 503 that isn't confused with a 401, and no internal details in the response.
- **Configuration checked at startup.** An idle limit longer than the absolute one, for example, stops the application.
- **Realistic tests.** They use a real Redis, a movable clock, 16 concurrent threads and a simulated outage.

---

## 6. Weaknesses

| #  | Weakness                                             | Severity | When to act                        |
| -- | ---------------------------------------------------- | -------- | ---------------------------------- |
| 1  | A lost response becomes a false theft                | Medium   | Before the client uses refresh     |
| 2  | ~~A race and a finished session look the same~~      | Fixed    | `6662806`: the race gets 204       |
| 3  | `revokeAllForUser` is never called                   | Medium   | With password change / user disabling |
| 4  | The theft event has no listener                      | Low      | LOG-01                             |
| 5  | A user's family set can grow without limit           | Low      | Any time, small fix                |
| 6  | Logout during an outage doesn't revoke               | Low      | `6662806`: now reported as a 503   |
| 7  | The session is tied to the email                     | Low      | Before emails can be changed       |
| 8  | Production Redis settings aren't documented          | Low      | Before production                  |

### 1. A lost response becomes a false theft

The old token is spent **before** the client receives the new one. If something fails in between, the client still has only the old token. Retrying after 10 s gives `REUSE`: the user is logged out and a theft is logged.

It can happen when:
- the network drops while the response is on its way;
- Redis runs the script but its reply exceeds the 2 s timeout, so the client gets a 503 and retries later;
- PostgreSQL fails while the user is being reloaded, which happens after the rotation.

The result is safe, but annoying for users, and false alerts teach people to ignore real ones.

**Options:** accept it and document that a `REUSE` event is a suspicion, not proof (simplest); or check the user *before* rotating, which removes the PostgreSQL case at the cost of one more Redis read.

### 2. A race and a finished session look the same to the client

Both return 401 with the code `SESSION_EXPIRED` and "Your session has ended". The only difference is whether cookies are cleared, and JavaScript can't see that. A client that trusts the code would show the login page to a user whose session is fine.

**Fixed in `6662806`:** the race answers **204 without `Set-Cookie`**, like a success. A 409 was considered, but a 204 needs nothing special from the client: either way it retries the original request, with whatever cookies the browser now has.

### 3. `revokeAllForUser` is never called

It works and is tested, but no production code uses it, because the application has no password-change or user-disabling feature yet. Step 8 of the AUTH-01 prompt is therefore still open. Disabled users are already blocked by the check on each request. **Password change is the important case:** without this call, a thief's session would survive it.

### 4. The theft event has no listener

`RefreshTokenReuseDetectedEvent` is published, but nothing receives it. Today the only trace is a warning in the log. This is planned for LOG-01.

### 5. A user's family set can grow without limit

Logout and theft remove a family from `user:<id>`, but a session that simply expires leaves its id there. Each login also extends the set's lifetime, so for someone who logs in at least once a week it never expires. The ids are small, so this is slow growth rather than a danger. There is also no limit on sessions per user.

**Fix:** use a sorted set scored by expiry date, and remove the expired entries at each login.

### 6. Logout during a Redis outage doesn't revoke

The user's cookies are cleared, but the family stays alive. The old code comment said the session "ends by itself after the idle lifetime". That is true only if nobody else holds the token: a thief could keep refreshing until the 7-day limit.

**Changed in `6662806`:** the limit stays (nothing can be revoked without Redis), but logout no longer pretends. It answers **503 `SESSION_REVOCATION_UNAVAILABLE`** with a message about logout ("You are signed out on this device, but the server could not confirm…"), after clearing both cookies. Logout without a refresh cookie has nothing to revoke and still answers 200.

### 7. The session is tied to the email

The user is reloaded by the email saved at login, then the id is compared. That is safe, but changing an email would end the user's sessions. Loading by id would avoid this and keep personal data out of Redis.

### 8. Production Redis settings aren't documented

- **Eviction:** keep `noeviction` (the default). If Redis deletes keys when memory is full, users get logged out, or a spent token is forgotten and its theft is missed.
- **Encryption:** use TLS if Redis is on another machine; nothing configures it today.
- **Redis Cluster:** not supported by these scripts. The code says so, and a single server is enough here.

### Also worth knowing

- **15 minutes is already the documented value, but no client refreshes yet.** Until one does, users must log in again every 15 minutes. Your own plan says to keep `JWT_EXPIRATION` long until then.
- A comment in `AuthenticationService` says the access token is "checked without any store". More exactly, it is checked without **Redis**: PostgreSQL is queried on each request.

### What the client will have to do

1. On a 401, call `/auth/refresh` **once**, then retry the original request.
2. Share a single refresh between requests that fail together.
3. Treat a 503 as "try again later", not as a logout.

---

## 7. Code map

Paths are relative to `assofin/src/main/`; Java files are under `java/com/association/assofin/`.

| File                                                  | Role                                             |
| ----------------------------------------------------- | ------------------------------------------------ |
| `auth/controller/AuthenticationController.java`       | Endpoints, sets and clears the cookies           |
| `auth/service/AuthenticationService.java`             | Combines both tokens, reloads the user           |
| `shared/security/refresh/RefreshTokenService.java`    | Generates, hashes, rotates and revokes           |
| `shared/security/refresh/RefreshTokenStore.java`      | The storage contract                             |
| `shared/security/refresh/redis/RedisRefreshTokenStore.java` | The Redis implementation                   |
| `shared/security/refresh/RefreshTokenProperties.java` | Settings and their startup checks                |
| `shared/security/cookie/AuthCookieService.java`       | Cookie attributes                                |
| `resources/redis/refresh-create.lua`                  | Login                                            |
| `resources/redis/refresh-rotate.lua`                  | Refresh: **the heart of the mechanism**          |
| `resources/redis/refresh-revoke-family.lua`           | Logout                                           |
| `resources/redis/refresh-revoke-user.lua`             | Sign out everywhere                              |

To study it, start with `refresh-rotate.lua`, then `RefreshTokenService`, then `RefreshTokenRotationTest`, whose test names read like a specification.

---

## 8. The new authentication flow

### Before and after

| | Before AUTH-01 | After AUTH-01 |
| --- | --- | --- |
| Cookies | One: the JWT | Two: the JWT and the refresh token |
| Example JWT lifetime | 24 h | 15 min |
| When the JWT expires | Log in again | `POST /auth/refresh` gives a new pair |
| Logout | Only clears the cookie: a copied JWT keeps working for up to 24 h | Also ends the session in Redis: a copied JWT works for 15 min at most |
| Stolen token | Not detected | Detected when a spent refresh token comes back |
| Sign out every device | Impossible | `revokeAllForUser` (ready, not called yet) |
| Server memory of sessions | None | Redis |

**The chain of reasons:** a stolen JWT must be short-lived → so sessions need a renewal → so a second token is needed → it lives longer, so it must be revocable and usable once → so the server must remember it → so a store is needed: Redis. Every change in section 9 follows from this chain.

### Which class calls which

```mermaid
flowchart TD
    C[Client] -->|cookies| AC[AuthenticationController]
    AC -->|read and write cookies| CS[AuthCookieService]
    AC -->|login, refresh, logout| AS[AuthenticationService]
    AS -->|check the password| AM[AuthenticationManager]
    AS -->|create the access token| JS[JwtService]
    AS -->|issue, rotate, revoke| RS[RefreshTokenService]
    AS -->|reload the user| UD[UserDetailsService]
    RS -->|knows only the interface| ST[RefreshTokenStore]
    RR[RedisRefreshTokenStore] -.->|implements| ST
    RR -->|runs the Lua scripts| R[(Redis)]
```

Each layer has one job: the **controller** speaks HTTP and cookies, **`AuthenticationService`** combines the two tokens, **`RefreshTokenService`** holds the refresh-token rules, and the **store** speaks to Redis.

### The calls, method by method

**Login**
```text
AuthenticationController.authenticate
 └ AuthenticationService.authenticate
    ├ AuthenticationManager.authenticate    password correct? account usable?
    ├ JwtService.generateToken              access token
    └ issueRefreshToken
       └ RefreshTokenService.issue          random token + new family id
          └ RefreshTokenStore.create        refresh-create.lua
 └ setSessionCookies                        two Set-Cookie headers
```

**Refresh**
```text
AuthenticationController.refresh
 ├ AuthCookieService.extractRefreshToken
 └ AuthenticationService.refresh
    ├ RefreshTokenService.rotate
    │  └ RefreshTokenStore.rotate           refresh-rotate.lua
    ├ activeUser                            user still exists, enabled, not locked?
    │  └ if not: RefreshTokenService.revoke
    └ JwtService.generateToken              new access token
 └ Renewed: setSessionCookies + 204
   race:    204, no cookies
   refused: clearSessionCookies + 401
```

**Logout**
```text
AuthenticationController.logout
 ├ clearSessionCookies                      always, even when Redis is down
 └ AuthenticationService.logout
    └ RefreshTokenService.revoke
       └ RefreshTokenStore.revokeFamilyOf   refresh-revoke-family.lua
    └ Redis down: SessionRevocationUnavailableException  →  503 (cookies already cleared)
```

---

## 9. Every change, why, and what it is linked to

### Infrastructure and configuration

| File | Change | Why | Linked to |
| --- | --- | --- | --- |
| `compose.yaml` | A `redis` service | Developers need a Redis locally. Password: token hashes and emails are inside. `127.0.0.1`: not reachable from the network. `appendonly yes` + volume: sessions survive a restart | `.env.example` gives its values |
| `.env.example` | `REDIS_*` variables; `JWT_EXPIRATION` from `24h` to `15m` | Settings for the new service; the JWT can be short now that it is renewable | `application.yml` reads them |
| `README.md` | The same variables in the production table | Production has no `.env`, so whoever deploys needs the list | `application.yml` |
| `pom.xml` | `spring-boot-starter-data-redis` and its test starter | Gives the Redis client and a ready `StringRedisTemplate` | `RedisRefreshTokenStore` receives that template |
| `application.yml`, `spring.data.redis` | Host, port, password, 2 s timeouts, repositories off | A Redis outage must fail quickly, not hang. Repositories are unused, and leaving them on makes Spring inspect every JPA repository | The timeout leads to `SessionStoreUnavailableException` |
| `application.yml`, `refresh-token` | Cookie name and path, 8 h, 7 d, 10 s | Security values are visible in one place, not buried in code | Bound to `RefreshTokenProperties` |
| `application-dev.yml` | Cookie named `refresh_token` | Browsers refuse the `__Secure-` prefix without `Secure`, which dev turns off for HTTP | `AuthCookieService` |

### Existing classes that changed

**`PublicEndpoints`**: adds `/auth/refresh`.
The endpoint is called when the access token has *expired*, so requiring a valid one would make it useless. "Public" doesn't mean unprotected: the refresh cookie is the credential. `SecurityConfig` and `JwtAuthenticationFilter` both read this list, which is why neither needed a change.

**`AuthCookieService`**: adds `createRefreshTokenCookie`, `createClearingRefreshCookie`, `extractRefreshToken`.
It was already the only class that knows cookie details, so the second cookie belongs there. The private `refreshCookie(...)` builds both the real and the clearing cookie, because a browser deletes a cookie only if name, path and domain match. `Secure`, `SameSite` and `Domain` are taken from the existing `AuthCookieProperties`, so the two cookies can't disagree.

**`AuthenticationService`**: `authenticate` now returns `IssuedTokens`; `refresh` and `logout` are new.
- It used to return `AuthenticationResponseDTO`, a *response body* type carrying a secret. An internal type makes leaking it by accident harder.
- `issueRefreshToken` catches the Redis failure so that login still works without a refresh token.
- `logout` turns it into `SessionRevocationUnavailableException` (since `6662806`; it used to swallow it). The cookies are already cleared, so the user is signed out of the browser, and the 503 says the server couldn't confirm.
- `refresh` does **not** catch it: without Redis nothing can be verified, so the client gets a 503.

**`AuthenticationController`**: adds `/refresh`; login sets two cookies; logout now also ends the session on the server.
Logout receives the `HttpServletRequest` because it must read the refresh cookie to know *which* session to end. Before, it only cleared a cookie and needed nothing from the request.

**`BusinessErrorCodes`**: two new codes, for two different situations.
- `SESSION_EXPIRED` (401): your session is over, sign in again.
- `SESSION_STORE_UNAVAILABLE` (503): the server has a problem, try again later.
- `SESSION_REVOCATION_UNAVAILABLE` (503, added in `6662806`): logout cleared the cookies but couldn't end the session on the server. Its own code, so a failed logout never reads like a failed renewal. `GlobalExceptionHandler` handles both 503s in one method.

**`GlobalExceptionHandler`**: a handler for `SessionStoreUnavailableException`.
The exception is also a `BusinessException`, which already has a handler, but Spring picks the most specific one. The dedicated handler logs the technical cause with an `errorId` and sends the client only that id.

### New classes

| Class | Why it exists | Used by |
| --- | --- | --- |
| `IssuedTokens` | Carries both tokens from service to controller. Its `toString()` hides them, so logging it leaks nothing. `refreshToken` may be `null` (login during an outage) | `AuthenticationService`, controller |
| `RefreshTokenProperties` | Typed, validated settings: a wrong value stops the startup with a clear message | `RefreshTokenService`, `AuthCookieService` |
| `RefreshTokenService` | The rules: generate, hash, interpret the result, log and announce a theft. No HTTP, no Redis | `AuthenticationService` |
| `RefreshTokenStore` | The contract: what a store must do, without saying how | `RefreshTokenService` |
| `RedisRefreshTokenStore` | The Redis version of that contract | Injected by Spring as the `RefreshTokenStore` |
| `RotationResult` | The possible answers of the store's `rotate` | Store and `RefreshTokenService` |
| `RefreshTokenReuseDetectedEvent` | Announces a theft. An audit log or an email alert can listen later without changing the token code | Published by `RefreshTokenService`, no listener yet |
| `SessionStoreUnavailableException` | Turns technical Redis errors into one the application understands, so no other class handles Redis exceptions | Thrown by the store |

The `Clock` that `RefreshTokenService` receives is the existing bean from `JpaAuditingConfig`. Tests replace it with a movable clock, so "7 days later" takes no time.

### Tests

| File | What it protects |
| --- | --- |
| `TestcontainersConfiguration` | Starts a real Redis for tests. `@ServiceConnection(name = "redis")` needs the name because `GenericContainer` doesn't say what it contains |
| `application-test.yml`, `ProductionProfileStartupTest` | Supply the Redis settings that are now required at startup |
| `LocalEnvironmentContractTest` | Dev and tests use the same Redis image; the password is required |
| `RefreshTokenRotationTest` | The rules: rotation, grace, theft, limits, 16 simultaneous refreshes, no raw token in Redis |
| `RefreshTokenFlowTest` | The same mechanism through the real endpoints and cookies |
| `RedisOutageTest` | What still works when Redis is down |
| `RefreshTokenPropertiesTest`, `AuthCookieServiceTest` | Invalid settings are refused; cookie attributes are right |

`ArchitectureTest` didn't change, but it matters: it already forbade Redis classes outside a `..redis..` package. That is why the adapter has its own `redis` sub-package.

---

## 10. The Java constructs, and why they are used

### Interface or `@interface`?

They look alike but are unrelated:

| | `interface` | `@interface` |
| --- | --- | --- |
| Declares | A type that classes implement | An **annotation**, a label you put on code |
| Used as | `class A implements MyInterface` | `@MyAnnotation` above a method, class or field |
| In this project | `RefreshTokenStore`, `Rotation`, `RefreshResult` | `@RequiresPermission`, `@ValidPassword` |

**The refresh-token work adds no `@interface`.** The two in the project are older:
- `@RequiresPermission(...)` is a readable shortcut for `@PreAuthorize("hasAuthority('...')")`.
- `@ValidPassword` attaches the password rules to a field.

An annotation does nothing alone: a framework (here Spring Security or Bean Validation) reads it and acts.

The new work does *use* existing annotations: `@Service` and `@Component` (Spring creates the object), `@ConfigurationProperties` (fills it from YAML), `@DefaultValue` (when YAML is silent), `@ExceptionHandler`, and `@Nullable` (this can be `null`, so check it).

### Two different uses of `interface`

**1. A contract: `RefreshTokenStore`.** The service says *what* it needs and the Redis class says *how*. This is called **port and adapter**. Moving to PostgreSQL would mean writing one new class.

**2. A closed list of answers: `RotationResult`, `Rotation`, `RefreshResult`.** Nobody implements these to add behavior. They mean "the answer is one of these cases":

```java
public sealed interface Rotation {
    record Renewed(String refreshToken, long userId, String email) implements Rotation {}
    record Refused(boolean concurrent) implements Rotation {}
}
```

- **`sealed`**: no other type can implement it. The list is complete.
- **`record`**: a small immutable data class; Java writes the constructor and accessors.
- **Each case has its own data.** A `Refused` has no token at all, so nobody can use one by mistake. With a single class there would be nullable fields and an "is it valid?" question everywhere.
- **`switch` is checked.** If a third case is added, `switch` expressions that don't handle it stop compiling.

**Why not an exception?** A refused refresh is an expected answer, not a failure: two tabs do it every day. Exceptions are kept for what is truly abnormal, such as Redis being down.

### Why put the interface *inside* the class?

`Rotation` is the answer of `RefreshTokenService.rotate` and means little elsewhere. Nesting it shows that link, gives the full name `RefreshTokenService.Rotation`, and avoids small separate files. It is only a matter of organization: a nested interface is automatically `static`, so it needs no instance of the outer class.

`RotationResult` has its **own file** because it belongs to the contract between two packages: the store creates it and the service reads it.

### Why three result types that look similar?

Each layer passes on only what the next one needs:

| Type | From → to | Contains | Hides |
| --- | --- | --- | --- |
| `RotationResult` | Store → `RefreshTokenService` | The exact reason, family id, user | – |
| `Rotation` | `RefreshTokenService` → `AuthenticationService` | The new token and user, or `concurrent` | The exact reason, already logged |
| `RefreshResult` | `AuthenticationService` → controller | Both tokens, or `concurrent` | The user |

So the controller can't tell the client "your token was detected as stolen": it doesn't know. The cost is some repetition, mostly between the last two.

---

## 11. How Redis works here

### The basics

Redis is a very large dictionary kept in memory: a **key** (text) gives a **value**. Two kinds of value are used here:

- **Hash**: named fields, like a small row. Used for `token:` and `family:`.
- **Set**: a list without duplicates. Used for `user:`.

(A Redis *hash* has nothing to do with a SHA-256 *hash*. Same word, two meanings.)

Each key can have a **TTL** (time to live). When it reaches zero, Redis deletes the key.

### How to read a key name

```text
assofin : refresh : token : 9f86d081884c7d65...
   |         |        |            |
   |         |        |            which one (here the SHA-256 of the token)
   |         |        what kind of data: token, family or user
   |         which feature
   which application
```

The `:` is only a naming convention: Redis sees one plain string. The prefix prevents collisions, for example with future rate-limiting keys.

### What "family" means

A family is **all the refresh tokens descended from one login**. The word is the usual one for this technique, because each token is the "child" of the previous one:

```text
login ──> token 1 ──> token 2 ──> token 3        one family = one login = one device or browser
           spent       spent       active
```

At any moment **at most one** member is active. "Session" would be nearly a synonym here; "family" stresses that the tokens are related, which is what matters when one is stolen: you can't tell which copy is the thief's, so you end the whole family.

| Id | Identifies | Changes when |
| --- | --- | --- |
| User id | The person | Never |
| Family id (UUID) | One login of that person | At each login |
| Token hash | One single-use token | At each refresh |

### The same session, seen in Redis

**10:00, login:**
```text
token:H1   { family: F1, user: 42, email: jane@..., abs: <7 days later>, state: active }    TTL 8 h
family:F1  { user: 42, email: jane@..., abs: <7 days later> }                               TTL 7 d
user:42    { F1 }                                                                           TTL 7 d
```
**10:15, refresh:** token 1 is spent and token 2 appears; the family doesn't change.
```text
token:H1   { ..., state: rotated, rotated: <10:15> }    TTL: what remains of the 7 days
token:H2   { family: F1, ..., state: active }           TTL 8 h
```
**10:20, logout:** the switch is removed.
```text
family:F1  deleted                 user:42  F1 removed
token:H1, token:H2                 still there but useless, deleted later by their TTL
```

`abs` is the absolute end in milliseconds. It is copied from token to token without change: that is how the 7-day limit can't be extended.

### Why Lua scripts?

A refresh reads the token, decides, then writes. If Java sent these as separate commands, another request could slip in between:

```text
Tab A: read token 1 -> active
Tab B: read token 1 -> active          (A hasn't written yet)
Tab A: mark it spent, create token 2
Tab B: mark it spent, create token 3   two valid tokens from a single-use one
```

Redis runs a whole script without interleaving other commands, so B can only read *after* A has written, and sees `rotated`. In a script, `KEYS[...]` are the keys and `ARGV[...]` the other values, both sent by Java.

### The commands used

| Command | Meaning |
| --- | --- |
| `HSET` / `HGET` / `HGETALL` | Write fields / read one field / read all fields of a hash |
| `SADD` / `SREM` / `SMEMBERS` | Add to / remove from / list a set |
| `PEXPIRE` / `PTTL` | Set / read the remaining life, in milliseconds |
| `EXISTS` / `DEL` | Does the key exist? / Delete it |

### What each script does

**`refresh-create.lua` (login)**: writes the token, the family and the user's set, each with its TTL. The set's TTL is only ever lengthened, so a new login can't shorten what an older session needs.

**`refresh-rotate.lua` (refresh)**: asks questions in this order and stops at the first match:
1. No such token? → `UNKNOWN`
2. Past the 7 days? → `EXPIRED`
3. Family gone? → `REVOKED`
4. Already spent, 10 s ago or less? → `RACE`
5. Already spent, longer ago? → delete the family → `REUSE`
6. Otherwise: mark it spent, create the successor → `ROTATED`

The successor's TTL is the *smaller* of 8 h and what remains of the 7 days, so it never outlives the session.

**`refresh-revoke-family.lua` (logout)**: finds the family through the token, deletes it, and removes it from the user's set. An already spent token works too.

**`refresh-revoke-user.lua` (sign out everywhere)**: reads the user's set and deletes each family. This is the only reason why the `user:` set exists.

### See it yourself

With the compose stack running (adapt the name if you changed `REDIS_CONTAINER_NAME`):

```bash
docker exec -it assofin.redis redis-cli --scan --pattern 'assofin:refresh:*'
docker exec -it assofin.redis redis-cli HGETALL 'assofin:refresh:family:<id>'
docker exec -it assofin.redis redis-cli TTL 'assofin:refresh:family:<id>'
```

Log in, look, refresh, look again: it is the quickest way to understand the mechanism.

---

## 12. The methods and their names

The same action has a different verb at each level, because each level sees it differently.

| Action | `AuthenticationService` | `RefreshTokenService` | `RefreshTokenStore` |
| --- | --- | --- | --- |
| Start a session | `authenticate` | `issue` | `create` |
| Renew it | `refresh` | `rotate` | `rotate` |
| End it | `logout` | `revoke` | `revokeFamilyOf` |
| End all of a user's | – | `revokeAllForUser` | `revokeAllForUser` |

**The vocabulary**
- **Issue**: give someone a new token, as an office issues a passport.
- **Rotate**: replace a token by its successor and make the old one unusable.
- **Revoke**: cancel before the normal end. *Expire* is different: that is time running out.
- **Reuse**: a spent token is presented again.
- **Grace**: the 10 s during which a reuse is considered innocent.
- **Idle / absolute**: limit since the last refresh / since the login.

**`RefreshTokenService`**

| Method | Role |
| --- | --- |
| `issue(userId, email)` | Creates token and family, returns the raw token. The only copy goes to the browser |
| `rotate(token)` | Spends the token. Returns `Renewed` or `Refused` |
| `revoke(token)` | Ends this token's family |
| `revokeAllForUser(userId)` | Ends all the user's families |
| `refuse(rejected)` | Private. Logs according to the reason; for `REUSE`, also publishes the event |
| `newToken()` | Private. 32 random bytes as cookie-safe text |
| `hash(token)` | SHA-256: the only form that the store sees |

**`RedisRefreshTokenStore`** (private helpers)

| Method | Role |
| --- | --- |
| `tokenKey`, `userKey` | Build the key names |
| `call(...)` | Runs a command and turns any Redis failure into `SessionStoreUnavailableException`. Written once, so no operation can forget it |
| `script(...)` | Loads a Lua file |

**`AuthenticationService`** (private helpers)

| Method | Role |
| --- | --- |
| `issueRefreshToken` | Calls `issue`, and returns `null` if Redis is down |
| `activeUser` | Reloads the user; empty if deleted, disabled, locked, or if the email now belongs to someone else |

**`AuthenticationController`** (private helpers)

| Method | Role |
| --- | --- |
| `setSessionCookies` | Writes both cookies, or clears the refresh one if there is no refresh token |
| `clearSessionCookies` | Deletes both |

`concurrent`, in `Refused(boolean concurrent)`, means "another request has just renewed this session". It answers one question for the controller: *should I leave the cookies alone?*

---

## 13. Two small things to fix before committing

> **Both done in `6662806`.**

- ~~**Formatting:** `spotless:check` fails on `AuthenticationService` and `AuthCookieService` (import order and braces, typical of an IDE reformat). The behavior isn't affected. `./mvnw spotless:apply` in `assofin/` fixes it.~~ Fixed.
- ~~**Leftover field:** `AuthenticationResponseDTO.token` is never filled any more, now that login returns `IssuedTokens` internally. It can be removed.~~ Removed, from the Angular `AuthResponseDto` type too.
