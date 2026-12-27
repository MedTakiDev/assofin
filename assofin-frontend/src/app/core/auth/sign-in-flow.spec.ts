import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '@auth/services/auth.service';
import { APP_CONFIG } from '@core/config/app.config';
import { authGuard } from '@core/guards/auth-guard';
import { provideApiHttpClient } from '@core/interceptors/api-interceptors';
import { TEST_APP_CONFIG } from '../../../testing/test-providers';
import { provideTestI18n } from '../../../testing/i18n';
import { ADMIN_PROFILE, mockNotifications, problemBody } from '../../../testing/auth-fixtures';

@Component({ template: 'sign-in page' })
class SignInPage {}

@Component({ template: 'signed-in app' })
class SignedInApp {}

/**
 * FE-01, the bug itself: an anonymous visit, then a login, then the app opens, with no page
 * reload. Through the real router, guard, service and interceptors; only the server is fake.
 */
describe('Sign-in flow (FE-01)', () => {
  it('guard -> 401 -> login -> navigating to / opens the app', async () => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'auth', component: SignInPage },
          { path: '', canMatch: [authGuard], component: SignedInApp },
        ]),
        provideApiHttpClient(),
        provideHttpClientTesting(),
        { provide: APP_CONFIG, useValue: TEST_APP_CONFIG },
        provideTestI18n(),
        mockNotifications(),
      ],
    });
    const http = TestBed.inject(HttpTestingController);
    const router = TestBed.inject(Router);
    const auth = TestBed.inject(AuthService);
    const harness = await RouterTestingHarness.create();

    // 1. Not signed in: the guard asks the API, gets 401, sends the visitor to /auth.
    const firstVisit = harness.navigateByUrl('/');
    const session = await vi.waitFor(() => http.expectOne('/api/v1/users/me'));
    session.flush(problemBody(401, 'AUTHENTICATION_REQUIRED'), {
      status: 401,
      statusText: 'Unauthorized',
    });
    // AUTH-01 tries the refresh cookie first; there is none either.
    http.expectOne('/api/v1/auth/refresh').flush(problemBody(401, 'SESSION_EXPIRED'), {
      status: 401,
      statusText: 'Unauthorized',
    });
    await firstVisit;
    expect(router.url).toBe('/auth');

    // 2. Signing in.
    const signedIn = firstValueFrom(auth.login({ email: 'admin@example.org', password: 'x' }));
    http.expectOne('/api/v1/auth/login').flush({ message: 'Login successful' });
    http.expectOne('/api/v1/users/me').flush(ADMIN_PROFILE);
    await signedIn;

    // 3. What the login page does next. Before FE-01, this went back to /auth.
    await harness.navigateByUrl('/');
    expect(router.url).toBe('/');
    expect(harness.routeNativeElement?.textContent).toContain('signed-in app');
    http.verify(); // the guard answered from memory: no extra request
  });
});
