import { Component, inject, signal } from '@angular/core';
import { AuthService } from '@auth/services/auth.service';
import { Router } from '@angular/router';
import { LoginRequestDto } from '@auth/dto/login-request.dto';
import { GENERIC_ERROR, userMessage } from '@core/errors/error-messages';
import { toApiProblem } from '@core/models/api-problem';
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
  errorMessage = signal<string | null>(null);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  /**
   * Receives credentials from LoginForm child and executes auth request
   */
  onLogin(credentials: LoginRequestDto): void {
    this.isLoading.set(true);
    this.errorMessage.set(null);

    this.authService.login(credentials).subscribe({
      next: (data) => {
        this.isLoading.set(false);
        // eslint-disable-next-line no-console -- LOG-01 front end (stage B6) replaces this with the app's logger.
        console.log(data.message);
        this.router.navigateByUrl('/'); //navigate user to the main view
      },
      error: (err: unknown) => {
        this.isLoading.set(false);
        // An ApiProblem (errorInterceptor). Login sets SKIP_GLOBAL_ERROR, so no toast comes from
        // there: every error, wrong password or server down alike, is shown here, once, in the
        // aria-live message under the form (FE-03).
        const problem = toApiProblem(err);
        this.errorMessage.set(problem === null ? GENERIC_ERROR : userMessage(problem));
      },
    });
  }
}
