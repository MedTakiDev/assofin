import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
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

  it('goes to /auth when the session ends (logout, or a 401)', () => {
    isAuthenticated.set(false);
    TestBed.tick();
    expect(navigate).toHaveBeenCalledWith('/auth');
  });
});
