# Refresh tokens: how they work, why Redis, and how good the design is

> **Scope:** the back end after **AUTH-02** (2026-12-26, in the working tree until committed): the refresh token is a signed JWT with a version, and Redis keeps one record per session.
> The previous design, **AUTH-01** (an opaque random token, every spent token kept until the session ends), is in git: `db3bf4e` and its corrections `6662806`. [Section 10](#10-what-changed-from-auth-01) lists the differences.
> The front end refreshes since `70bb605` (AUTH-01 front end, stage B5): section 13 lists the rules it follows.
> Checked by reading the code and running the full build: 337 tests pass, 93 of them on refresh, JWT, cookies and the Redis outage.

**Contents:** [1. Summary](#1-summary) · [2. The two tokens](#2-the-two-tokens) · [3. What Redis contains](#3-what-redis-contains) · [4. Life cycle](#4-life-cycle) · [5. Time limits](#5-time-limits-and-the-cookies-lifetime) · [6. Why Redis](#6-why-redis) · [7. What is well engineered](#7-what-is-well-engineered) · [8. Limits and weaknesses](#8-limits-and-weaknesses) · [9. Code map](#9-code-map) · [10. What changed from AUTH-01](#10-what-changed-from-auth-01) · [11. The Lua scripts](#11-the-lua-scripts) · [12. Java constructs](#12-the-java-constructs-and-why-they-are-used) · [13. What the client will have to do](#13-what-the-client-will-have-to-do)

---

## 1. Summary

After login, the browser holds two cookies, each with a complete signed JWT: a short **access token** that opens the API, and a **refresh token** whose only job is to get a new pair. Each refresh token works **once**. Using it returns a new pair, with the refresh token's **version** one higher, and the old one becomes spent.

The server keeps **one small record per session** in Redis: the current version and the fingerprints (SHA-256) of the current and previous tokens. That is enough to recognize a stolen copy without keeping any history: if the session is at version 5 and a validly signed version 2 arrives, the server issued it and has replaced it since, so someone kept a copy. The session ends.

A forged or modified token fails its signature **before Redis is read**, so it can't end anyone's session.

**Verdict:** the hard parts (atomic rotation, theft detection, the check that the user may still sign in, behavior during an outage) are done and tested against a real Redis. Storage no longer grows with the number of refreshes: measured, 100 rotations leave **1 record and 1 index entry**. The remaining limits are listed in [section 8](#8-limits-and-weaknesses).

---

## 2. The two tokens

|                       | Access token                                              | Refresh token                                                  |
| --------------------- | --------------------------------------------------------- | -------------------------------------------------------------- |
| Format                | Signed JWT (HS256)                                        | Signed JWT (HS256), header `typ: rt+jwt`                       |
| Key                   | `JWT_SECRET_KEY`                                          | `JWT_REFRESH_SECRET`, must be different (startup fails otherwise) |
| Audience (`aud`)      | `assofin-web`                                             | `assofin-refresh`                                              |
| Lifetime              | `JWT_EXPIRATION`, 15 min in `.env.example`                | 8 h unused, 7 days at most                                     |
| Clock tolerance       | 30 s                                                      | None: its `exp` is the session's hard end                      |
| Sent to               | Every endpoint (`Path=/`)                                 | `/api/v1/auth` only (refresh and logout)                       |
| Checked by            | `JwtAuthenticationFilter`: signature, then the user from PostgreSQL. **No Redis** | `POST /auth/refresh`: signature, user from PostgreSQL, then Redis |
| Stored on the server  | No                                                        | Its SHA-256 fingerprint, in the session's record               |
| Can be revoked        | Not individually: it works until it expires; disabling the user blocks it at once | Yes, the whole session, immediately               |
| Production cookie     | `__Host-access_token`                                     | `__Secure-refresh_token` (`__Host-` would force `Path=/`)      |
| Size                  | about 300 characters                                      | about 380 characters                                           |

**Why two?** With one long-lived JWT, a stolen copy works until it expires and logout can't stop it. With one short JWT, users sign in every 15 minutes. Two tokens give a short exposure and a long session.

Both cookies are `HttpOnly` (JavaScript can't read them), `Secure` (HTTPS only, relaxed in dev) and `SameSite=Strict`. No token is ever in a response body, a log, or Angular storage.

### What each token says

Decoded, as an example (a JWT is signed, **not encrypted**: anyone holding it can read it):

```text
Access token    header  {"alg":"HS256"}
                payload {"jti":"…","iss":"assofin","aud":["assofin-web"],"sub":"jane@example.org",
                         "iat":1798192800,"exp":1798193700}

Refresh token   header  {"typ":"rt+jwt","alg":"HS256"}
                payload {"jti":"…","iss":"assofin","aud":["assofin-refresh"],"sub":"jane@example.org",
                         "sid":"8f1c…","version":5,"iat":1798210800,"exp":1798797600}
```

| Refresh claim | Meaning |
| --- | --- |
| `sub` | The email. Users are loaded by email, then their **id** is compared with the session's owner in Redis |
| `sid` | The session (one login on one device). Random, stable across rotations |
| `version` | 1 at login, +1 at each accepted rotation |
| `jti` | Random, unique per token |
| `exp` | The session's **fixed** absolute end, copied unchanged at each rotation |

### Why can neither token be used as the other?

Each is read only by its own parser, chosen by the server (the filter, or the refresh flow), never by what the token says about itself. A refresh token sent to the API fails the access parser **on its signature** (another key); an access token sent to `/auth/refresh` fails the same way. The different audience and the `typ` header are a second and third barrier. Tests try both swaps.

### Why a signed refresh token, when AUTH-01 used a random one?

The random token could only be recognized by looking it up, so recognizing a *spent* one meant keeping every spent token. A signed token proves by itself that the server issued it, with which version. Redis then only needs the current version: anything older is a reuse. See the decision record, section 9 of `issues and resolve prompts-correction.md`.

---

## 3. What Redis contains

Every key starts with `assofin:refresh:v2:`. The `v2` is a new namespace: AUTH-01's keys (`assofin:refresh:token:…`, `family:…`, and a plain **set** at `user:<id>`) can't collide. Reusing `user:<id>` for a sorted set would have caused a Redis type error on old local data, which would have looked like an outage.

| Key | Type | Content | Expires |
| --- | --- | --- | --- |
| `session:<sid>` | hash | `userId`, `version`, `currentHash`, `previousHash`, `rotatedAt`, `absoluteExpiresAt` | 8 h after the last refresh, never past the absolute end |
| `user:<id>` | sorted set | The user's session ids, each scored by its absolute end | With the user's latest session |

The same session, after three refreshes:

```text
assofin:refresh:v2:session:8f1c…   (TTL 7h59m)
  userId             42
  version            4
  currentHash        3b9e…   SHA-256 of the exact version-4 token
  previousHash       a07d…   SHA-256 of the exact version-3 token
  rotatedAt          1798221600000   epoch milliseconds
  absoluteExpiresAt  1798797600      epoch seconds, equal to the JWT's exp

assofin:refresh:v2:user:42          (TTL until the latest session's end)
  8f1c…  score 1798797600
  c2aa…  score 1798801200
```

- **No token, no email, no decoded payload**: only fingerprints and session metadata. A test scans every key and value.
- **The record is the authority.** If it's missing (logout, reuse, 8 h unused), no token can renew the session, and nothing recreates it.
- **Exactly one previous fingerprint** is kept, for the two-tab case ([section 4](#why-the-10-second-grace)). Nothing older.
- **The index never grants anything.** It only serves "revoke all sessions of a user". A session that idled out may leave its id there until the next login drops it, at most until its own absolute end. Its size depends on how often the user logs in, never on how often they refresh.

---

## 4. Life cycle

### Step 1: login, `POST /auth/login`

1. Spring Security checks the email and password.
2. The server creates the access JWT.
3. It creates refresh token version 1: a new random `sid`, a new `jti`, and `exp` = now + 7 days, **cut to whole seconds**.
4. `refresh-create.lua` stores the record and adds the session to the user's index, in one step. It never overwrites an existing session.
5. Only after Redis confirms are the cookies sent. A failure before leaves no usable refresh token anywhere.

### Step 2: normal requests

Only the access token is used, checked by the filter. **Redis isn't contacted**, so it adds no latency and an outage doesn't affect signed-in users. The user and permissions are still read from PostgreSQL on each request.

### Step 3: refresh, `POST /auth/refresh`

When the access token has expired, the API answers 401 and the client calls this endpoint. No access token is needed, even an expired one.

```mermaid
sequenceDiagram
    participant C as Client
    participant A as Back end
    participant P as PostgreSQL
    participant R as Redis
    C->>A: POST /auth/refresh (cookie: refresh v4)
    A->>A: verify the JWT (refresh key, typ, aud, claims)
    Note over A: invalid: 401 at once, Redis isn't read
    A->>P: load the user by the verified email
    P-->>A: exists, enabled, not locked
    A->>A: sign the new access token and refresh v5
    A->>R: refresh-rotate.lua (sid, owner id, v4 + its hash, end, hash of v5)
    R-->>A: ROTATED 5
    A-->>C: 204 + new access cookie + refresh v5
```

The order matters:

- **The user is checked before the rotation.** A database failure stops the request (500) and the token stays usable. A user who is disabled, locked or deleted has the session ended.
- **The new tokens are signed before Redis is called.** If signing failed, nothing would be spent.
- **Only the successor Redis confirmed is sent.** When two requests race, the loser's prepared tokens are thrown away unseen.

### The answers (`v` = version presented, `c` = version in Redis)

| Case | Session | Answer |
| --- | --- | --- |
| Bad signature, wrong kind, malformed, expired | Untouched, Redis isn't read | 401 |
| No session (logged out, revoked, 8 h unused) | Never recreated | 401 |
| Past the absolute end | Over | 401 |
| `v = c`, current fingerprint | Rotated to `c + 1`, idle time restarts | **204 with two new cookies** |
| `v = c - 1`, previous fingerprint, less than 10 s after the rotation | Untouched, not even its TTL | **204 without `Set-Cookie`** |
| `v = c - 1`, previous fingerprint, 10 s or more after | **Ended** (reuse), WARN + event | 401 |
| `v < c - 1` | **Ended** (reuse), WARN + event | 401 |
| Mismatch: other owner id, other end, `v > c`, or the right version with another fingerprint | Untouched, WARN | 401 |
| Redis can't be reached or doesn't answer in 2 s | Unknown, no retry | 503, no new cookies |

**Why is a mismatch not a reuse?** A mismatch can't come from a token the server delivered, as long as the server only delivers committed tokens. Ending the session on a mismatch would let a strange request end a session that a valid token still controls. It is refused and logged instead.

### Theft detection, by example

1. A thief copies the laptop's refresh token, version 2.
2. The user keeps working: versions 3, 4 and 5 are issued over the next 9 hours.
3. The thief sends version 2. Its signature is valid, so the server issued it; Redis says version 5. **Reuse:** the session ends, and version 5 stops working too.

The theft is recognized even though version 2 is older than the 8 h idle limit, because its `exp` is the session's 7-day end, not an idle end. With an 8 h `exp`, the stolen token would have looked merely expired.

If the thief refreshes **first**, the user is the one who then sends an old token, with the same result: the server can't know who is legitimate, so it ends the session for both, and only the real user can sign in again.

### Why the 10-second grace?

Two tabs can refresh at the same moment with the same token. That isn't theft. Redis rotates for the first; the second presents what is now the **exact previous** token, less than 10 s after the rotation, and gets **204 without any `Set-Cookie`**. It neither replaces nor clears the cookies the browser is receiving from the winner, and changes nothing in Redis. The grace **never issues a second token**.

The boundary is exact: at 9.999 s it's a race, at 10 s it's a reuse (both tested). Only the immediate predecessor is covered; an older version is a reuse at once.

### Step 4: the end

| Event | What happens |
| --- | --- |
| Logout | A genuine refresh token (any version) ends its session; both cookies are cleared. Other devices stay signed in |
| 8 h unused | Redis deletes the record by itself |
| 7 days since login | The record expires; a token presented at that moment is refused |
| Theft detected | The session ends, a WARN is logged, `RefreshTokenReuseDetectedEvent` is published |
| User disabled, locked or deleted | Blocked at the next request by the filter; the session ends at the next refresh |
| `revokeAllForUser` | Every session of the user ends. **Not called anywhere yet** (no password change or user disabling exists) |

### When Redis is down

| Action | Result |
| --- | --- |
| Request with a valid access token | Works |
| Login | Works with an access token only (error logged); any old refresh cookie is cleared. The session ends with that token |
| Refresh | 503 `SESSION_STORE_UNAVAILABLE`, cookies kept so the client can retry |
| Logout | Cookies cleared, then 503 `SESSION_REVOCATION_UNAVAILABLE`: the server says it couldn't end the session |

Only a connection failure or a timeout counts as "Redis down". A script error or a wrong key type is a **bug**: it becomes a 500, and login does **not** silently fall back to access-only sessions (tested).

---

## 5. Time limits, and the cookie's lifetime

| Mechanism | Rule |
| --- | --- |
| Access token and cookie | 15 min (`JWT_EXPIRATION`), unchanged |
| Refresh token `exp` | Login + 7 days, cut to whole seconds once, then copied unchanged |
| Redis record TTL | 8 h, restarted at each rotation, never past the absolute end |
| Refresh cookie `Max-Age` | **The time left** until the absolute end, rounded down to whole seconds |
| Grace answer | No cookie, no TTL change |

Example: a refresh on day six gets a cookie of about one day, even though the idle limit is 8 h. The idle limit is enforced by Redis, the absolute end by both Redis and the JWT. In AUTH-01, every refresh set a new 7-day cookie.

**Why cut to whole seconds?** JWT dates have no milliseconds. Without the cut, the token's `exp` and Redis's end would differ by up to a second, and Redis compares them exactly. A login at `10:00:00.700` therefore gets an end of `10:00:00` seven days later, and a cookie of 7 days minus one second (tested).

Units: `absoluteExpiresAt` and the index scores are epoch **seconds** (like `exp`); `rotatedAt` and the grace are **milliseconds**. The scripts convert once.

---

## 6. Why Redis

The server must remember something: revocation, one-time use and theft detection are impossible with a purely stateless refresh token.

| Benefit | Here |
| --- | --- |
| Automatic expiry | Each key has its own lifetime: no cleanup job |
| Atomic scripts | A Lua script runs without any other command in between: of 16 simultaneous refreshes, exactly one wins (tested) |
| Shared by all instances | Several back-end servers see the same sessions |
| Survives a deployment | Restarting the application logs nobody out |
| Separate from business data | Session writes don't go to the financial database |
| Reused soon | SEC-06 (login rate limiting) needs the same kind of expiring counters |

**What it costs:** one more service to run, secure and monitor; one more failure mode, handled explicitly; and weaker durability than PostgreSQL ([section 8](#8-limits-and-weaknesses)).

**Could PostgreSQL do it?** Yes: one row per session with a conditional `UPDATE` would also give exactly one winner. Redis wins on automatic expiry, simple atomic scripts, and reuse for rate limiting. The choice stays reversible: the rest of the code only knows the `RefreshTokenStore` interface.

---

## 7. What is well engineered

- **Constant storage per session.** One record, rewritten in place. 100 rotations: 1 key, 6 fields, 1 index entry (measured).
- **Theft detection without history**, thanks to the signature and the version.
- **Nothing untrusted reaches Redis.** The token is verified first, the owner is the id of the user just loaded, and the successor was prepared by the server.
- **The user is checked before the rotation**, so a database failure no longer spends the token.
- **Atomic decisions.** Each script reads and writes in one step: no window between "check" and "change".
- **Only fingerprints are stored.** Plain SHA-256 is right: slow hashing protects guessable passwords, not signed tokens.
- **Two token kinds that can't be swapped**: different keys, audiences and `typ`; the parser is chosen by the server.
- **Outage and bug are told apart**: 503 only for a real outage, 500 for a defect.
- **Honest answers**: the losing tab gets 204 without cookies; logout says when it couldn't revoke.
- **Settings checked at startup**: a missing, weak or reused refresh key, an equal audience, an idle limit longer than the absolute one.
- **Realistic tests**: a real Redis, a movable clock, 16 concurrent threads, logout racing refresh, a simulated outage, two mutation checks.

---

## 8. Limits and weaknesses

| # | Limit | Severity | When to act |
| -- | --- | --- | --- |
| 1 | A lost response makes the user sign in again | Low | Accept (same as any rotating design) |
| 2 | `revokeAllForUser` is never called | Medium | With password change and user disabling |
| 3 | The theft event has no listener | Low | LOG-01 |
| 4 | An access token works until it expires, even after logout | Low | Accept (15 min) |
| 5 | A user disabled between the check and the rotation gets one more renewal | Low | Accept |
| 6 | Changing `JWT_REFRESH_SECRET` ends every session | Low | Document for operations |
| 7 | Redis durability and settings | Low | Before production |

**1. A lost response.** The old token is spent before the client receives the new one. If the response is lost (network, or a Redis reply slower than 2 s), the client still holds the old token. Retried within 10 s it gets 204 without cookies, after that it is treated as a reuse. Safe, but the user signs in again, and a `REUSE` event is a suspicion, not proof. The database case of AUTH-01 is gone: the user is now checked before the rotation.

**2. `revokeAllForUser` is never called.** It works and is tested, but the application has no password change or user disabling yet. **Password change is the important case:** without this call, a thief's session would survive it.

**3. The theft event has no listener.** Today the only trace is a WARN in the log. Planned for LOG-01.

**4. Access tokens can't be revoked.** Logout and reuse end the refresh session, not access tokens already issued: a copied one works until its 15 minutes are over. Checking Redis on every request would fix this, but a Redis outage would then block everyone (rejected in the decision record).

**5. Two stores, no shared transaction.** PostgreSQL is checked, then Redis rotates. A user disabled in between gets one more renewal, and is refused at the next request by the filter.

**6. Key rotation.** A new `JWT_REFRESH_SECRET` makes every existing refresh token invalid: everyone signs in again. Keeping the old key for verification until its tokens expire would avoid that; not implemented, because nothing needs it yet. After a key **leak**, rotating the key and ending all sessions is the right response anyway: with the key, an attacker could sign tokens of any version.

**7. Redis in production.**
- **Durability:** atomic isn't durable. With `appendonly yes`, a crash can lose about the last second of writes; restoring a backup brings back the sessions it contains.
- **Eviction:** keep `noeviction` (the default). If Redis deletes keys when memory is full, users are logged out.
- **Encryption:** use TLS if Redis is on another machine; nothing configures it today.
- **Redis Cluster:** not supported. The revoke scripts build a key from a stored field, which needs a single server. One server is enough here.

**Also worth knowing**
- The refresh cookie grows from 43 characters (AUTH-01) to about 380: well under browser limits (about 4 KB per cookie). The server refuses refresh tokens over 4,096 characters before parsing them.
- A thief who refreshes before the user gets new tokens. The theft is noticed when the user's old token comes back ([section 4](#theft-detection-by-example)).
- The 10 s grace is a trade-off: a thief replaying the exact previous token within 10 s gets nothing (204, no cookies), but isn't detected either.

---

## 9. Code map

Paths are relative to `assofin/src/main/`; Java files are under `java/com/association/assofin/`.

| File | Role |
| --- | --- |
| `auth/controller/AuthenticationController.java` | Endpoints; sets and clears the cookies |
| `auth/service/AuthenticationService.java` | Verify → load the user → prepare → rotate; login fallback; logout |
| `auth/service/IssuedTokens.java` | The access token and the refresh token, for the controller |
| `shared/security/jwt/JwtService.java` | Both token kinds: `generateToken`/`extractUsername` (access), `generateRefreshToken`/`validateRefreshToken` (refresh) |
| `shared/security/jwt/JwtProperties.java` | Keys, audiences, lifetimes; checked at startup |
| `shared/security/jwt/RefreshTokenClaims.java` | A verified refresh token's claims; `successor()` gives the next version |
| `shared/security/refresh/RefreshTokenService.java` | Issue, verify, rotate, revoke; logs and announces reuse |
| `shared/security/refresh/IssuedRefreshToken.java` | A refresh token and its cookie's `Max-Age` |
| `shared/security/refresh/RefreshTokenStore.java` | The storage contract |
| `shared/security/refresh/RotationResult.java` | The store's answers: `Rotated`, or `Rejected` with a reason |
| `shared/security/refresh/redis/RedisRefreshTokenStore.java` | The Redis implementation; outage vs bug |
| `shared/security/cookie/AuthCookieService.java` | Both cookies |
| `resources/redis/refresh-*.lua` | The four scripts ([section 11](#11-the-lua-scripts)) |

### The calls

```text
Login
AuthenticationController.authenticate
 └ AuthenticationService.authenticate
    ├ AuthenticationManager.authenticate      email + password
    ├ JwtService.generateToken                access token
    └ RefreshTokenService.issue               version 1
       ├ JwtService.generateRefreshToken
       └ RefreshTokenStore.create             refresh-create.lua
          └ Redis down: access-only login

Refresh
AuthenticationController.refresh
 └ AuthenticationService.refresh
    ├ RefreshTokenService.verify              JwtService.validateRefreshToken; invalid: 401
    ├ activeUser                              PostgreSQL; disabled/locked/deleted: revoke + 401
    ├ JwtService.generateToken                new access token
    └ RefreshTokenService.rotate
       ├ JwtService.generateRefreshToken      version + 1
       └ RefreshTokenStore.rotate             refresh-rotate.lua
 └ Renewed: both cookies + 204 · race: 204, no cookies · refused: clear both + 401

Logout
AuthenticationController.logout
 ├ clear both cookies                         always first
 └ AuthenticationService.logout
    ├ RefreshTokenService.verify              invalid: nothing to revoke, 200
    └ RefreshTokenService.revoke              refresh-revoke-session.lua
       └ Redis down: 503 SESSION_REVOCATION_UNAVAILABLE
```

---

## 10. What changed from AUTH-01

| Topic | AUTH-01 (`db3bf4e`, `6662806`) | AUTH-02 |
| --- | --- | --- |
| Refresh token | 256 random bits | Signed JWT: `sub`, `sid`, `version`, `jti`, `exp` |
| Key | – | `JWT_REFRESH_SECRET`, distinct from the access key |
| Redis records per session | One per token ever issued, kept until the end | **One**, rewritten in place |
| Reuse detection | Look up the spent token | Signature + version older than the current one |
| User's sessions | Plain set, `assofin:refresh:user:<id>`, never pruned | Sorted set by end, `assofin:refresh:v2:user:<id>`, pruned at login |
| Email in Redis | Yes | No |
| User check | After the rotation (a DB failure spent the token) | **Before** the rotation |
| Refresh cookie `Max-Age` | A new 7 days at every refresh | The time left in the session |
| Grace | Any token rotated less than 10 s ago | Only the exact previous token |
| Mismatch | – | Its own answer: 401 without ending the session |
| Redis errors | Every Redis error became a 503 | Only connection failures and timeouts; the rest is a 500 |
| Logout with an invalid token | Looked it up in Redis | Nothing trusted, nothing revoked, 200 |
| Access token, filter, permissions, cookie names, time limits | – | **Unchanged** |

AUTH-01's keys are left alone: they expire by themselves within 7 days. No migration was needed, because no real session existed (checked before starting).

---

## 11. The Lua scripts

A Lua script runs inside Redis without any other command in between, so "read the state, decide, write" can't be interrupted. Each script receives the keys it works on (`KEYS`) and values (`ARGV`); every value comes from a verified token, the verified user, or the server.

**`refresh-create.lua` (login).** Refuses if the session already exists. Writes the record at version 1 with an idle TTL capped by the end. In the user's index: drops sessions past their end, adds this one, and sets the index's lifetime to its latest session's end (so it is never shortened below a live session).

**`refresh-rotate.lua` (refresh).** Reads the record once and applies [the answer table](#the-answers-v--version-presented-c--version-in-redis): missing → `UNKNOWN`; other owner or end → `MISMATCH`; past the end → `EXPIRED`; `v = c` with the current fingerprint → rotate (version + 1, current becomes previous, new fingerprint, `rotatedAt`, TTL restarted) and answer `ROTATED`; `v = c - 1` with the previous fingerprint within the grace → `RACE`, nothing changed; any other older genuine version → delete the record and the index entry, `REUSE`. The new version is written with `string.format('%d')`, because `tostring` writes large numbers in exponent form. Versions stay below 2^53, where Lua's numbers are exact.

**`refresh-revoke-session.lua` (logout, user can't sign in).** Deletes the record if it has the token's end, and removes the session from its owner's index (deleting an empty index).

**`refresh-revoke-user.lua` (revoke all).** Deletes every session listed in the user's index, skipping those already gone, then the index.

### See it yourself

With the local Redis running (`docker compose up -d redis`) and after a login:

```bash
docker exec -it assofin.redis redis-cli    # the password comes from REDISCLI_AUTH
SCAN 0 MATCH assofin:refresh:v2:* COUNT 100
HGETALL assofin:refresh:v2:session:<sid>
TTL assofin:refresh:v2:session:<sid>
ZRANGE assofin:refresh:v2:user:<id> 0 -1 WITHSCORES
```

Refresh twice and `HGETALL` again: `version` grows, there is still one key.

---

## 12. The Java constructs, and why they are used

**A contract and its implementation (port and adapter).** `RefreshTokenStore` says *what* the service needs; `RedisRefreshTokenStore` says *how*. `ArchitectureTest` forbids Redis classes outside a `..redis..` package, which is why the adapter has its own sub-package. Moving to PostgreSQL would mean one new class.

**Closed lists of answers (`sealed interface` + `record`).** `RotationResult` (store → service), `RefreshTokenService.Rotation` (service → authentication) and `AuthenticationService.RefreshResult` (authentication → controller) each mean "the answer is one of these cases":

```java
public sealed interface Rotation {
    record Renewed(IssuedRefreshToken refreshToken) implements Rotation {}
    record Refused(boolean concurrent) implements Rotation {}
}
```

- `sealed`: no other case can exist, so a `switch` that forgets one doesn't compile.
- `record`: a small immutable data class.
- Each case carries only its own data: a `Refused` has no token, so nobody can send one by mistake.
- Each layer passes on only what the next needs: the store's exact reason is logged by the service and reduced to `concurrent` or not.

**Why not exceptions?** A refused refresh is an expected answer (two tabs do it every day). Exceptions are kept for the abnormal: Redis down (`SessionStoreUnavailableException`, `SessionRevocationUnavailableException`), a bug, an invalid token inside `JwtService`.

**A value that can only come from verification.** `RefreshTokenClaims` is created by `JwtService.validateRefreshToken` from a token, or by the server for a new token. Its constructor refuses an invalid version or an `exp` with milliseconds. Holding one means the values are genuine.

**Records that hide secrets.** `IssuedTokens` and `IssuedRefreshToken` override `toString()`, so logging them shows `***`, never a token.

---

## 13. What the client will have to do

> Done in `70bb605`: `sessionRefreshInterceptor` and `AuthService.refreshSession()` in the front end follow these four rules (150 ms wait before the retry).

For stage B5 (Angular):

1. On a 401 (except from `/auth/login`, `/auth/refresh`, `/auth/logout`), call `/auth/refresh` **once**, shared between all requests that fail together, then retry each original request once.
2. Treat both 204s the same way: JavaScript can't see `Set-Cookie`, and doesn't need to. If the losing 204 arrives before the winner's cookies are stored, wait briefly before retrying.
3. A 401 from `/auth/refresh` means "sign in again". A 503 means "try again later", not a logout.
   A 429 (too many requests from this address, SEC-06) is not a logout either: keep the cookies and
   wait for the `Retry-After` header's seconds.
4. Never loop: one refresh attempt per failed request, and never replay a state-changing request blindly.
