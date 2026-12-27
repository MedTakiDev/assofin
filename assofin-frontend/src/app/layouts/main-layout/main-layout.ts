import { Component, effect, inject } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { AuthService } from '@auth/services/auth.service';
import { signInFirst } from '@core/guards/auth-guard';

@Component({
  imports: [RouterOutlet],
  selector: 'app-main-layout',
  styleUrl: './main-layout.css',
  templateUrl: './main-layout.html',
})
export class MainLayout {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  constructor() {
    /*
     * The signed-in shell leaves as soon as the session is over (FE-01): after logout(), or when
     * the API answers 401 to any call (errorInterceptor clears the session and says it expired).
     * Navigation follows from the state, so no caller has to remember it. The page the user was
     * on goes with it, so signing in again brings them back (FE-04).
     */
    effect(() => {
      if (this.authService.isInitialized() && !this.authService.isAuthenticated()) {
        void this.router.navigateByUrl(signInFirst(this.router, this.router.url));
      }
    });
  }
}
