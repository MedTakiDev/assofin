import { inject } from '@angular/core';
import { CanMatchFn, Router } from '@angular/router';
import { map } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { APP_PATHS } from '@core/routing/app-paths';

/**
 * The signed-out pages (the sign-in page): a signed-in user goes to the home page instead
 * (FE-04, was reverseAuthGuard). Nobody signed in, or the session can't be checked: the page
 * opens. checkSession() never errors (FE-01).
 */
export const guestGuard: CanMatchFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService
    .checkSession()
    .pipe(map((user) => (user ? router.createUrlTree([APP_PATHS.home]) : true)));
};
