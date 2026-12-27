import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import {
  PartialMatchRouteSnapshot,
  provideRouter,
  Route,
  Router,
  UrlSegment,
  UrlTree,
} from '@angular/router';
import { firstValueFrom, Observable } from 'rxjs';
import { APP_CONFIG } from '@core/config/app.config';
import { provideApiHttpClient } from '@core/interceptors/api-interceptors';
import { TEST_APP_CONFIG } from '../../../testing/test-providers';
import { provideTestI18n } from '../../../testing/i18n';
import {
  ADMIN_PROFILE,
  mockNotifications,
  problemBody,
  signInAs,
} from '../../../testing/auth-fixtures';
import { permissionGuard, requireAnyPermission, requirePermissions } from './permission-guard';

/** FE-04. ADMIN_PROFILE has role:read and role:create only. The real AuthService, fake server. */
describe('permissionGuard (FE-04)', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideApiHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: APP_CONFIG, useValue: TEST_APP_CONFIG },
        provideTestI18n(),
        mockNotifications(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  function run(data: Route['data'], path = ['roles']): Promise<boolean | UrlTree> {
    const segments = path.map((p) => new UrlSegment(p, {}));
    const result = TestBed.runInInjectionContext(() =>
      permissionGuard({ data }, segments, {} as PartialMatchRouteSnapshot),
    ) as Observable<boolean | UrlTree>;
    return firstValueFrom(result);
  }

  const url = (tree: boolean | UrlTree) => TestBed.inject(Router).serializeUrl(tree as UrlTree);

  describe('signed in', () => {
    beforeEach(() => signInAs(ADMIN_PROFILE));

    it('every required permission held: in', async () => {
      expect(await run(requirePermissions('role:read', 'role:create'))).toBe(true);
    });

    it('one of them missing: the 403 page', async () => {
      expect(url(await run(requirePermissions('role:read', 'role:delete')))).toBe('/403');
    });

    it("'any': one of them is enough", async () => {
      expect(await run(requireAnyPermission('role:delete', 'role:read'))).toBe(true);
      expect(url(await run(requireAnyPermission('user:read', 'user:delete')))).toBe('/403');
    });

    it.each([
      ['no data', undefined],
      ['no permissions', {}],
      ['an empty list', { permissions: [] }],
    ])('%s: refused, a mistake must not open a page', async (_case, data) => {
      expect(url(await run(data))).toBe('/403');
    });
  });

  it('a direct link: waits for the session before deciding (no false 403)', async () => {
    const result = run(requirePermissions('role:read'));
    http.expectOne('/api/v1/users/me').flush(ADMIN_PROFILE);
    expect(await result).toBe(true);
  });

  it('nobody signed in: sign in first, then back to this page', async () => {
    const result = run(requirePermissions('role:read'), ['roles', '2']);
    const unauthorized = { status: 401, statusText: 'Unauthorized' };
    http
      .expectOne('/api/v1/users/me')
      .flush(problemBody(401, 'AUTHENTICATION_REQUIRED'), unauthorized);
    http.expectOne('/api/v1/auth/refresh').flush(problemBody(401, 'SESSION_EXPIRED'), unauthorized);
    expect(url(await result)).toBe('/auth?returnUrl=%2Froles%2F2');
  });
});
