import { HttpTestingController } from '@angular/common/http/testing';
import { Provider } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { AuthUserProfileDto } from '@auth/dto/auth-user-profile.dto';
import { NotificationService } from '@core/services/notification.service';

/** A signed-in administrator, as GET /users/me returns it. */
export const ADMIN_PROFILE: AuthUserProfileDto = {
  id: 1,
  email: 'admin@example.org',
  firstname: null,
  lastname: null,
  role: { name: 'ADMIN', permissions: ['role:read', 'role:create'] },
};

/** A Problem Details body, as the API sends it with an error status. */
export function problemBody(status: number, code: string) {
  return {
    type: 'about:blank',
    title: code,
    status,
    detail: code,
    code,
    timestamp: '2026-12-27T12:00:00Z',
  };
}

/** Toasts captured instead of shown. */
export function mockNotifications(): Provider {
  return { provide: NotificationService, useValue: { show: vi.fn() } };
}

/**
 * Signs in through the real AuthService, answering POST /auth/login and GET /users/me from the
 * HTTP testing backend. Needs provideApiHttpClient() + provideHttpClientTesting() (FE-04).
 */
export async function signInAs(user: AuthUserProfileDto): Promise<void> {
  const auth = TestBed.inject(AuthService);
  const http = TestBed.inject(HttpTestingController);
  const done = firstValueFrom(auth.login({ email: user.email, password: 'test-password' }));
  http.expectOne('/api/v1/auth/login').flush({ message: 'Login successful' });
  http.expectOne('/api/v1/users/me').flush(user);
  await done;
}
