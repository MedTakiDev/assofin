import { Component, computed, inject, signal } from '@angular/core';
import { AuthService } from '@auth/services/auth.service';
import { ActivatedRoute, Router } from '@angular/router';
import { LoginRequestDto } from '@auth/dto/login-request.dto';
import { GENERIC_ERROR_KEY, userMessage } from '@core/errors/error-messages';
import { LanguageService } from '@core/i18n/language.service';
import { injectTranslate } from '@core/i18n/translate';
import { ApiProblem, toApiProblem } from '@core/models/api-problem';
import { APP_PATHS, RETURN_URL_PARAM, safeReturnUrl } from '@core/routing/app-paths';
import { LoginForm } from '../../components/login-form/login-form';

@Component({
  imports: [LoginForm],
  selector: 'app-login-page',
  styleUrl: './login-page.css',
  templateUrl: './login-page.html',
})
export class LoginPage {
  // View state signals
  isLoading = signal<boolean>(false);
  /** The last failure: the problem, or 'unknown' when it isn't one. Translated by errorMessage. */
  private readonly failure = signal<ApiProblem | 'unknown' | null>(null);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly language = inject(LanguageService);
  private readonly t = injectTranslate();

  /** The message under the form, in the current language: switching language translates it too. */
  readonly errorMessage = computed(() => {
    this.language.current();
    const failure = this.failure();
    if (failure === null) {
      return null;
    }
    return failure === 'unknown' ? this.t(GENERIC_ERROR_KEY) : userMessage(failure, this.t);
  });

  /**
   * Receives credentials from LoginForm child and executes auth request
   */
  onLogin(credentials: LoginRequestDto): void {
    this.isLoading.set(true);
    this.failure.set(null);

    this.authService.login(credentials).subscribe({
      next: () => {
        this.isLoading.set(false);
        // AuthService already holds the user (FE-01), so the guard lets this navigation through.
        // Back to the page asked for, if it is one of the app's own (FE-04), else home.
        const returnUrl = this.route.snapshot.queryParamMap.get(RETURN_URL_PARAM);
        void this.router.navigateByUrl(safeReturnUrl(returnUrl) ?? APP_PATHS.home);
      },
      error: (err: unknown) => {
        this.isLoading.set(false);
        // An ApiProblem (errorInterceptor). Login sets SKIP_GLOBAL_ERROR, so no toast comes from
        // there: every error, wrong password or server down alike, is shown here, once, in the
        // aria-live message under the form (FE-03).
        this.failure.set(toApiProblem(err) ?? 'unknown');
      },
    });
  }
}
