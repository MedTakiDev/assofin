import { computed, inject, Injectable, signal } from '@angular/core';
import { catchError, finalize, map, Observable, of, shareReplay, switchMap, tap } from 'rxjs';
import { isApiProblem } from '@core/models/api-problem';
import { AuthRepository } from '../repositories/auth.repository';
import { AppPermission, AuthUserProfileDto } from '../dto/auth-user-profile.dto';
import { LoginRequestDto } from '../dto/login-request.dto';

/**
 * The signed-in user, as the whole app sees it (FE-01).
 *
 * The state is resolved once and then kept: `isInitialized` says whether it is known,
 * `currentUser` who it is (null: nobody). The guards read it through checkSession(); login() and
 * logout() keep it up to date, so a navigation right after either sees the new state.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly authRepository = inject(AuthRepository);

  private readonly currentUserSignal = signal<AuthUserProfileDto | null>(null);
  private readonly isInitializedSignal = signal<boolean>(false);

  readonly currentUser = this.currentUserSignal.asReadonly();
  readonly isAuthenticated = computed(() => this.currentUserSignal() !== null);
  readonly isInitialized = this.isInitializedSignal.asReadonly();

  /** The GET /users/me in flight, shared by every caller until it answers. */
  private pendingSession: Observable<AuthUserProfileDto | null> | null = null;

  /** The POST /auth/refresh in flight, shared by every request that failed with 401 meanwhile. */
  private pendingRefresh: Observable<void> | null = null;

  /** True if the signed-in user has the permission. The back end checks it again on every call. */
  hasPermission(requiredPermission: AppPermission): boolean {
    return this.currentUser()?.role.permissions.includes(requiredPermission) ?? false;
  }

  /** True if the signed-in user has at least one of the permissions. */
  hasAnyPermission(requiredPermissions: AppPermission[]): boolean {
    return requiredPermissions.some((permission) => this.hasPermission(permission));
  }

  /** True if the signed-in user has every one of the permissions (and is signed in). */
  hasAllPermissions(requiredPermissions: AppPermission[]): boolean {
    return (
      this.currentUser() !== null &&
      requiredPermissions.every((permission) => this.hasPermission(permission))
    );
  }

  // ============================================================
  // Session
  // ============================================================

  /**
   * The signed-in user, or null. Never errors, so guards need no catchError.
   *
   * - Known already: answered from memory, no request.
   * - Otherwise one GET /users/me, shared by parallel callers (two guards on one navigation).
   * - 401: nobody is signed in. Remembered.
   * - Any other failure (server down, network): null for now, but NOT remembered, so the next
   *   navigation asks again instead of treating an outage as a sign-out. errorInterceptor has
   *   already told the user.
   */
  checkSession(): Observable<AuthUserProfileDto | null> {
    if (this.isInitialized()) {
      return of(this.currentUser());
    }
    this.pendingSession ??= this.authRepository.getSession().pipe(
      tap((user) => this.setUser(user)),
      catchError((error: unknown) => {
        if (isApiProblem(error) && error.status === 401) {
          this.clearSession();
        }
        return of(null);
      }),
      finalize(() => (this.pendingSession = null)),
      shareReplay({ bufferSize: 1, refCount: false }),
    );
    return this.pendingSession;
  }

  // ============================================================
  // Sign in and out
  // ============================================================

  /**
   * Signs in, then loads the profile, and only then emits it: a navigation right after sees a
   * signed-in user (the login loop of FE-01). The cookies are set by the API; the body only says
   * "Login successful", so the profile comes from GET /users/me.
   */
  login(credentials: LoginRequestDto): Observable<AuthUserProfileDto> {
    return this.authRepository.login(credentials).pipe(
      switchMap(() => this.authRepository.getSession()),
      tap((user) => this.setUser(user)),
    );
  }

  /**
   * Ends the session on the server, and clears it here whatever happens: even if the call fails,
   * the app no longer shows a signed-in user. Navigation to /auth follows from the state
   * (MainLayout), so every caller gets it.
   */
  logout(): Observable<void> {
    return this.authRepository.logout().pipe(finalize(() => this.clearSession()));
  }

  /**
   * Renews the session with the refresh cookie (AUTH-01), for sessionRefreshInterceptor.
   *
   * One refresh at a time: every request that fails with 401 while one is in flight waits for that
   * same one. Two in parallel would both present the same refresh token, and the back end only
   * renews it once (the other gets 204 without cookies, AUTH-02). Errors come out as an
   * ApiProblem; the caller decides what they mean.
   */
  refreshSession(): Observable<void> {
    this.pendingRefresh ??= this.authRepository.refresh().pipe(
      map(() => undefined),
      finalize(() => (this.pendingRefresh = null)),
      shareReplay({ bufferSize: 1, refCount: false }),
    );
    return this.pendingRefresh;
  }

  /**
   * Clears only the Angular state, no HTTP call: the back end said the session is over (a 401),
   * or the user signed out.
   */
  clearSession(): void {
    this.currentUserSignal.set(null);
    this.isInitializedSignal.set(true);
  }

  private setUser(user: AuthUserProfileDto): void {
    this.currentUserSignal.set(user);
    this.isInitializedSignal.set(true);
  }
}
