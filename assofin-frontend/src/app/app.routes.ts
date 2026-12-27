import { Routes } from '@angular/router';
import { authGuard } from '@core/guards/auth-guard';
import { guestGuard } from '@core/guards/guest-guard';

/**
 * The app's pages (FE-04). A route's `title` is a translation key (TranslatedTitleStrategy, FE-07).
 * Fixed paths are in APP_PATHS (core/routing/app-paths.ts); a feature
 * adds its own routes file under MainLayout's children.
 *
 * A page that needs permissions:
 * ```ts
 * {
 *   path: 'roles',
 *   canMatch: [permissionGuard],
 *   data: requirePermissions('role:read'),
 *   loadChildren: () => import('./features/roles/roles.routes').then((m) => m.ROLES_ROUTES),
 * },
 * ```
 */
export const routes: Routes = [
  // Signed out only: a signed-in user goes home.
  {
    path: 'auth',
    canMatch: [guestGuard],
    loadComponent: () => import('./layouts/auth-layout/auth-layout').then((m) => m.AuthLayout),
    loadChildren: () => import('./features/auth/auth.routes').then((m) => m.AUTH_ROUTES),
  },

  // Signed in only: anyone else signs in first, then comes back here (returnUrl).
  {
    path: '',
    canMatch: [authGuard],
    loadComponent: () => import('./layouts/main-layout/main-layout').then((m) => m.MainLayout),
    children: [
      {
        path: '',
        pathMatch: 'full',
        title: 'titles.home',
        loadComponent: () =>
          import('./features/home/pages/home-page/home-page').then((m) => m.HomePage),
      },
      {
        path: '403',
        title: 'titles.forbidden',
        loadComponent: () =>
          import('./features/errors/pages/forbidden-page/forbidden-page').then(
            (m) => m.ForbiddenPage,
          ),
      },
      // Feature routes go here, before the 404.

      // A mistyped address. Inside the signed-in shell: a visitor who isn't signed in signs in
      // first, so the list of pages isn't revealed to them.
      {
        path: '**',
        title: 'titles.notFound',
        loadComponent: () =>
          import('./features/errors/pages/not-found-page/not-found-page').then(
            (m) => m.NotFoundPage,
          ),
      },
    ],
  },
];
