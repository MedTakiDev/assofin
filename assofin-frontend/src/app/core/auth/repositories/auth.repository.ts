import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { LoginRequestDto } from '../dto/login-request.dto';
import { AuthUserProfileDto } from '../dto/auth-user-profile.dto';
import { HttpContext } from '@angular/common/http';
import { SKIP_GLOBAL_ERROR } from '@core/errors/skip-global-error';
import { ApiService } from '@core/services/api.service';
import { AuthResponseDto } from '@auth/dto/auth-response.dto';

export interface TempTokenResponse {
  token: string;
}

@Injectable({ providedIn: 'root' })
export class AuthRepository {
  //--------------------------- the above implementation is used to avoid eager api call by httpresource each time the service initialised
  private readonly api = inject(ApiService);

  /**
   * Retrieves current active user session profile.
   */
  getSession(): Observable<AuthUserProfileDto> {
    // Relative path clean of version prefixing
    return this.api.get<AuthUserProfileDto>('users/me');
  }

  /**
   * Submits credentials for authentication. The login page shows every error itself (FE-03): a 401
   * here is a wrong password, not an expired session, so no toast and no session clear.
   */
  login(credentials: LoginRequestDto): Observable<AuthResponseDto> {
    return this.api.post<AuthResponseDto>('auth/login', credentials, {
      context: new HttpContext().set(SKIP_GLOBAL_ERROR, true),
    });
  }

  /**
   * Terminates active session on the backend.
   */
  logout(): Observable<void> {
    return this.api.post<void>('auth/logout', {});
  }
}
