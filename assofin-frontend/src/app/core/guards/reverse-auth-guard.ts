import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { map } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';

/**
 * The signed-out pages: a signed-in user is sent away. checkSession() never errors (FE-01), so no
 * catchError. The target, '/dashboard', doesn't exist yet and the guard isn't on any route: FE-04.
 */
export const reverseAuthGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService
    .checkSession()
    .pipe(map((user) => (user ? router.createUrlTree(['/dashboard']) : true)));
};
