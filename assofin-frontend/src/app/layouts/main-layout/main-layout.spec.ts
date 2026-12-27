import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router, UrlTree } from '@angular/router';
import { of } from 'rxjs';
import { AppPermission, AuthUserProfileDto } from '@auth/dto/auth-user-profile.dto';
import { AuthService } from '@auth/services/auth.service';
import { APP_NAV_ITEMS, NAV_ITEMS } from '@core/navigation/navigation';
import { ADMIN_PROFILE } from '../../../testing/auth-fixtures';
import { provideTestI18n } from '../../../testing/i18n';
import { MainLayout } from './main-layout';

/** FE-01 (leaves on session end), FE-04 (keeps the page), FE-07 (header, navigation, sign-out). */
describe('MainLayout', () => {
  const isInitialized = signal(true);
  const isAuthenticated = signal(true);
  const currentUser = signal<AuthUserProfileDto | null>(ADMIN_PROFILE);
  const logout = vi.fn(() => of(undefined));
  let navigate: ReturnType<typeof vi.spyOn>;
  let fixture: ComponentFixture<MainLayout>;

  const authService = {
    isInitialized,
    isAuthenticated,
    currentUser,
    logout,
    hasAllPermissions: (required: AppPermission[]) =>
      required.every((p) => currentUser()?.role.permissions.includes(p) ?? false),
  };

  const text = (): string => (fixture.nativeElement as HTMLElement).textContent ?? '';
  const navLabels = (): string[] =>
    [...(fixture.nativeElement as HTMLElement).querySelectorAll('nav a')].map(
      (a) => a.textContent?.trim() ?? '',
    );

  beforeEach(async () => {
    isInitialized.set(true);
    isAuthenticated.set(true);
    currentUser.set(ADMIN_PROFILE);
    logout.mockClear();
    await TestBed.configureTestingModule({
      imports: [MainLayout],
      providers: [
        provideRouter([]),
        provideTestI18n(),
        { provide: AuthService, useValue: authService },
        {
          provide: NAV_ITEMS,
          useValue: [
            ...APP_NAV_ITEMS,
            { labelKey: 'titles.forbidden', path: '/needs-role-read', permissions: ['role:read'] },
            {
              labelKey: 'titles.notFound',
              path: '/needs-user-delete',
              permissions: ['user:delete'],
            },
          ],
        },
      ],
    }).compileComponents();
    navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    fixture = TestBed.createComponent(MainLayout);
    fixture.detectChanges();
  });

  const target = (): string =>
    TestBed.inject(Router).serializeUrl(navigate.mock.calls[0][0] as UrlTree);

  it('stays while someone is signed in', () => {
    expect(navigate).not.toHaveBeenCalled();
  });

  it('goes to /auth when the session ends (logout, or a 401)', () => {
    isAuthenticated.set(false);
    TestBed.tick();
    expect(target()).toBe('/auth');
  });

  it('keeps the page the user was on, to come back after signing in (FE-04)', () => {
    vi.spyOn(TestBed.inject(Router), 'url', 'get').mockReturnValue('/roles/3?tab=permissions');
    isAuthenticated.set(false);
    TestBed.tick();
    expect(target()).toBe('/auth?returnUrl=%2Froles%2F3%3Ftab%3Dpermissions');
  });

  it('the header names the user: their name, or their email without one', () => {
    expect(text()).toContain('Signed in as admin@example.org');
    currentUser.set({ ...ADMIN_PROFILE, firstname: 'Amina', lastname: 'Haddad' });
    fixture.detectChanges();
    expect(text()).toContain('Signed in as Amina Haddad');
  });

  it('sign-out calls logout (the state, then the effect, do the rest)', () => {
    const button = [...(fixture.nativeElement as HTMLElement).querySelectorAll('button')].find(
      (b) => b.textContent?.trim() === 'Sign out',
    );
    button!.click();
    expect(logout).toHaveBeenCalledTimes(1);
  });

  it('the navigation shows only what the user may open, and follows the session', () => {
    // ADMIN_PROFILE has role:read and role:create, not user:delete.
    expect(navLabels()).toEqual(['Home', 'Access denied']);

    currentUser.set({ ...ADMIN_PROFILE, role: { name: 'AUDITOR', permissions: ['user:delete'] } });
    fixture.detectChanges();
    expect(navLabels()).toEqual(['Home', 'Page not found']);
  });
});
