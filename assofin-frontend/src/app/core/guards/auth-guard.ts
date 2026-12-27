import { CanMatchFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { map } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';

/** The signed-in part of the app: anyone else goes to /auth. checkSession() never errors (FE-01). */
export const authGuard: CanMatchFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  return authService
    .checkSession()
    .pipe(map((user) => (user ? true : router.createUrlTree(['/auth']))));
};
