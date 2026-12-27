import { TestBed } from '@angular/core/testing';
import { PartialMatchRouteSnapshot, provideRouter, Router, UrlTree } from '@angular/router';
import { firstValueFrom, Observable, of } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { ADMIN_PROFILE } from '../../../testing/auth-fixtures';
import { authGuard } from './auth-guard';

describe('authGuard (FE-01)', () => {
  function run(user: typeof ADMIN_PROFILE | null): Promise<boolean | UrlTree> {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { checkSession: () => of(user) } },
      ],
    });
    const result = TestBed.runInInjectionContext(() =>
      authGuard({}, [], {} as PartialMatchRouteSnapshot),
    ) as Observable<boolean | UrlTree>;
    return firstValueFrom(result);
  }

  it('lets a signed-in user in', async () => {
    expect(await run(ADMIN_PROFILE)).toBe(true);
  });

  it('sends anyone else to /auth', async () => {
    const result = await run(null);
    expect(TestBed.inject(Router).serializeUrl(result as UrlTree)).toBe('/auth');
  });
});
