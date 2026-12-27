import { TestBed } from '@angular/core/testing';
import {
  ActivatedRouteSnapshot,
  provideRouter,
  RouterStateSnapshot,
  UrlTree,
} from '@angular/router';
import { firstValueFrom, Observable, of } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { ADMIN_PROFILE } from '../../../testing/auth-fixtures';
import { reverseAuthGuard } from './reverse-auth-guard';

describe('reverseAuthGuard (FE-01)', () => {
  function run(user: typeof ADMIN_PROFILE | null): Promise<boolean | UrlTree> {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { checkSession: () => of(user) } },
      ],
    });
    const result = TestBed.runInInjectionContext(() =>
      reverseAuthGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot),
    ) as Observable<boolean | UrlTree>;
    return firstValueFrom(result);
  }

  it('lets a signed-out visitor see the page', async () => {
    expect(await run(null)).toBe(true);
  });

  it('sends a signed-in user away (target fixed in FE-04)', async () => {
    expect(await run(ADMIN_PROFILE)).toBeInstanceOf(UrlTree);
  });
});
