import { inject } from '@angular/core';
import { CanMatchFn, Router, UrlSegment, UrlTree } from '@angular/router';
import { map } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { APP_PATHS, RETURN_URL_PARAM } from '@core/routing/app-paths';

/**
 * The signed-in pages. Anyone else goes to the sign-in page, which brings them back to the page
 * they asked for once signed in (FE-04). checkSession() never errors (FE-01).
 */
export const authGuard: CanMatchFn = (_route, segments) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService
    .checkSession()
    .pipe(map((user) => (user ? true : signInFirst(router, requestedUrl(router, segments)))));
};

/** The sign-in page, with the page to come back to (none for the home page). */
export function signInFirst(router: Router, returnUrl: string): UrlTree {
  if (returnUrl === APP_PATHS.home) {
    return router.createUrlTree([APP_PATHS.auth]);
  }
  return router.createUrlTree([APP_PATHS.auth], { queryParams: { [RETURN_URL_PARAM]: returnUrl } });
}

/**
 * The URL being navigated to, query and fragment included. A canMatch guard isn't given it, so it
 * comes from the navigation in progress, or else from the segments being matched.
 */
export function requestedUrl(router: Router, segments: UrlSegment[]): string {
  const navigation = router.currentNavigation();
  if (navigation) {
    return router.serializeUrl(navigation.extractedUrl);
  }
  return '/' + segments.map((segment) => segment.path).join('/');
}
