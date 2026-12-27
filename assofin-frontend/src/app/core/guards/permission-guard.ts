import { inject } from '@angular/core';
import { CanMatchFn, Data, Router } from '@angular/router';
import { map } from 'rxjs';
import { AppPermission } from '@auth/dto/auth-user-profile.dto';
import { AuthService } from '@auth/services/auth.service';
import { APP_PATHS } from '@core/routing/app-paths';
import { requestedUrl, signInFirst } from './auth-guard';

/**
 * What a route requires (FE-04), in its `data`. The permissions are the API's own list
 * (AppPermission), so a misspelt one doesn't compile.
 *
 * - `permissions`: required, at least one.
 * - `match`: 'all' (the default) or 'any' of them.
 */
export interface RoutePermissions {
  permissions: readonly [AppPermission, ...AppPermission[]];
  match?: 'all' | 'any';
}

/**
 * The route `data` for a permission-protected page, typed:
 * `{ path: 'roles', canMatch: [permissionGuard], data: requirePermissions('role:read'), ... }`.
 */
export function requirePermissions(
  ...permissions: [AppPermission, ...AppPermission[]]
): RoutePermissions {
  return { permissions };
}

/** Like requirePermissions, but any one of them is enough. */
export function requireAnyPermission(
  ...permissions: [AppPermission, ...AppPermission[]]
): RoutePermissions {
  return { permissions, match: 'any' };
}

/**
 * The pages that need permissions, read from the route's data (FE-04). Waits for the session
 * first, so a direct link works: nobody signed in → the sign-in page (and back here after),
 * signed in without the permissions → the 403 page.
 *
 * A route with this guard but no permissions in its data is refused: a mistake must not open a
 * page. The back end checks the permission again on every call; this guard only spares the user a
 * page they couldn't use.
 */
export const permissionGuard: CanMatchFn = (route, segments) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const required = routePermissions(route.data);

  return authService.checkSession().pipe(
    map((user) => {
      if (!user) {
        return signInFirst(router, requestedUrl(router, segments));
      }
      if (required === null) {
        return router.createUrlTree([APP_PATHS.forbidden]);
      }
      const permissions = [...required.permissions];
      const allowed =
        required.match === 'any'
          ? authService.hasAnyPermission(permissions)
          : authService.hasAllPermissions(permissions);
      return allowed ? true : router.createUrlTree([APP_PATHS.forbidden]);
    }),
  );
};

function routePermissions(data: Data | undefined): RoutePermissions | null {
  const permissions: unknown = data?.['permissions'];
  if (!Array.isArray(permissions) || permissions.length === 0) {
    return null;
  }
  return data as RoutePermissions;
}
