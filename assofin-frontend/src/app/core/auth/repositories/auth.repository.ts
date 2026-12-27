import { HttpContext } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AuthResponseDto } from '@auth/dto/auth-response.dto';
import { SKIP_GLOBAL_ERROR } from '@core/errors/skip-global-error';
import { ApiService } from '@core/services/api.service';
import { AUTH_ENDPOINTS } from '../auth-endpoints';
import { AuthUserProfileDto } from '../dto/auth-user-profile.dto';
import { LoginRequestDto } from '../dto/login-request.dto';

/** The session calls. State lives in AuthService; this class only talks to the API. */
@Injectable({ providedIn: 'root' })
export class AuthRepository {
  private readonly api = inject(ApiService);

  /** The signed-in user's profile; 401 when nobody is signed in. */
  getSession(): Observable<AuthUserProfileDto> {
    return this.api.get<AuthUserProfileDto>(AUTH_ENDPOINTS.session);
  }

  /**
   * Submits credentials for authentication. The login page shows every error itself (FE-03): a 401
   * here is a wrong password, not an expired session, so no toast and no session clear.
   */
  login(credentials: LoginRequestDto): Observable<AuthResponseDto> {
    return this.api.post<AuthResponseDto>(AUTH_ENDPOINTS.login, credentials, {
      context: new HttpContext().set(SKIP_GLOBAL_ERROR, true),
    });
  }

  /**
   * Renews the session with the refresh cookie (AUTH-01): 204 and new cookies, which JavaScript
   * never sees. sessionRefreshInterceptor decides what a failure means, so no global handling here.
   */
  refresh(): Observable<void> {
    return this.api.post<void>(
      AUTH_ENDPOINTS.refresh,
      {},
      {
        context: new HttpContext().set(SKIP_GLOBAL_ERROR, true),
      },
    );
  }

  /** Ends the session on the server and clears both cookies. */
  logout(): Observable<void> {
    return this.api.post<void>(AUTH_ENDPOINTS.logout, {});
  }
}
