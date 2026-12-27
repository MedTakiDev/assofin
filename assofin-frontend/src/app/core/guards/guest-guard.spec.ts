import { TestBed } from '@angular/core/testing';
import { PartialMatchRouteSnapshot, provideRouter, Router, UrlTree } from '@angular/router';
import { firstValueFrom, Observable, of } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { ADMIN_PROFILE } from '../../../testing/auth-fixtures';
import { guestGuard } from './guest-guard';

describe('guestGuard (FE-04)', () => {
  function run(user: typeof ADMIN_PROFILE | null): Promise<boolean | UrlTree> {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { checkSession: () => of(user) } },
      ],
    });
    const result = TestBed.runInInjectionContext(() =>
      guestGuard({}, [], {} as PartialMatchRouteSnapshot),
    ) as Observable<boolean | UrlTree>;
    return firstValueFrom(result);
  }

  it('lets a signed-out visitor see the sign-in page', async () => {
    expect(await run(null)).toBe(true);
  });

  it('sends a signed-in user home', async () => {
    const result = await run(ADMIN_PROFILE);
    expect(TestBed.inject(Router).serializeUrl(result as UrlTree)).toBe('/');
  });
});
