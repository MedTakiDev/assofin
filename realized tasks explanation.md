# Realized tasks: explanations

This file explains what was done for each completed task, and why. The issue list and fix prompts are in `issues and resolve prompts-correction.md`.

---

## ARC-02: Package layout and architecture tests

> Stage A2 of the back-end plan (section 8). Done 2026-12-13, on branch `admin-bootstrap-user-provisioning`. Full build: 114 tests pass (105 earlier + 9 architecture rules).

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
- **Not Spotless formatting:** that's left over from HYG-01, and goes in its own commit.

### In short

ARC-02 gives every piece of code an obvious place, makes dependencies go one way only, and turns that into a build check. Stage A3 (persistence) and everything after it can move code without the structure drifting again.
