import { InjectionToken } from '@angular/core';
import { AppPermission } from '@auth/dto/auth-user-profile.dto';
import { APP_PATHS } from '@core/routing/app-paths';

/** An entry of the main navigation (FE-07). */
export interface NavItem {
  /** Translation key of its label. */
  labelKey: string;
  path: string;
  /** Shown only to a user with all of them; none means every signed-in user. */
  permissions?: readonly AppPermission[];
}

/**
 * The main navigation, in order. A feature adds its entry here, with the same permissions as its
 * route (`requirePermissions(...)` in app.routes.ts), so nobody sees a link to a page they can't
 * open. Example: `{ labelKey: 'nav.roles', path: '/roles', permissions: ['role:read'] }`.
 */
export const APP_NAV_ITEMS: readonly NavItem[] = [{ labelKey: 'nav.home', path: APP_PATHS.home }];

/** What MainLayout shows: APP_NAV_ITEMS, unless a test provides another list. */
export const NAV_ITEMS = new InjectionToken<readonly NavItem[]>('NAV_ITEMS', {
  providedIn: 'root',
  factory: () => APP_NAV_ITEMS,
});
