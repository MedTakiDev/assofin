import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, UrlTree } from '@angular/router';
import { AuthService } from '@auth/services/auth.service';
import { MainLayout } from './main-layout';

/** FE-01: the signed-in shell goes to /auth as soon as the session is over. */
describe('MainLayout', () => {
  const isInitialized = signal(true);
  const isAuthenticated = signal(true);
  let navigate: ReturnType<typeof vi.spyOn>;

  beforeEach(async () => {
    isInitialized.set(true);
    isAuthenticated.set(true);
    await TestBed.configureTestingModule({
      imports: [MainLayout],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: { isInitialized, isAuthenticated } },
      ],
    }).compileComponents();
    navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    TestBed.createComponent(MainLayout);
    TestBed.tick();
  });

  it('stays while someone is signed in', () => {
    expect(navigate).not.toHaveBeenCalled();
  });

  const target = (): string =>
    TestBed.inject(Router).serializeUrl(navigate.mock.calls[0][0] as UrlTree);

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
});
