import { Component, inject, signal } from '@angular/core';
import { AuthService } from '@auth/services/auth.service';
import { Router } from '@angular/router';
import { LoginRequestDto } from '@auth/dto/login-request.dto';
import { toApiProblem } from '@core/models/api-problem';
import { messageSeverity, NotificationService } from '@core/services/notification.service';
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
  private readonly notificationService = inject(NotificationService);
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
        // ApiService rethrows the response body: an ApiProblem. Branch on its code, never on the text.
        const problem = toApiProblem(err);
        const message =
          problem === null || problem.code === 'BAD_CREDENTIALS'
            ? 'Invalid email or password. Please try again.'
            : problem.detail;
        this.errorMessage.set(message);

        // The error interceptor already shows a toast for 400, 403, 5xx and network errors, but not
        // for 401: a wrong email or password (BAD_CREDENTIALS) is notified here, once.
        if (problem?.code === 'BAD_CREDENTIALS') {
          this.notificationService.show({
            severity: messageSeverity.error,
            summary: 'Login failed',
            detail: message,
          });
        }
      },
    });
  }
}
