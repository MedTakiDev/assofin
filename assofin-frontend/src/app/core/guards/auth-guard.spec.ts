import { TestBed } from '@angular/core/testing';
import {
  PartialMatchRouteSnapshot,
  provideRouter,
  Router,
  UrlSegment,
  UrlTree,
} from '@angular/router';
import { firstValueFrom, Observable, of } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { ADMIN_PROFILE } from '../../../testing/auth-fixtures';
import { authGuard } from './auth-guard';

describe('authGuard (FE-01, FE-04)', () => {
  function run(user: typeof ADMIN_PROFILE | null, path: string[]): Promise<boolean | UrlTree> {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { checkSession: () => of(user) } },
      ],
    });
    const segments = path.map((p) => new UrlSegment(p, {}));
    const result = TestBed.runInInjectionContext(() =>
      authGuard({}, segments, {} as PartialMatchRouteSnapshot),
    ) as Observable<boolean | UrlTree>;
    return firstValueFrom(result);
  }

  const url = (tree: boolean | UrlTree) => TestBed.inject(Router).serializeUrl(tree as UrlTree);

  it('lets a signed-in user in', async () => {
    expect(await run(ADMIN_PROFILE, ['roles'])).toBe(true);
  });

  it('sends anyone else to sign in, remembering the page', async () => {
    expect(url(await run(null, ['roles', '1']))).toBe('/auth?returnUrl=%2Froles%2F1');
  });

  it('no returnUrl for the home page', async () => {
    expect(url(await run(null, []))).toBe('/auth');
  });
});
