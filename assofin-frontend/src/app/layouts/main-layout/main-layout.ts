import { Component, computed, effect, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { TranslocoPipe } from '@jsverse/transloco';
import { ButtonModule } from 'primeng/button';
import { AuthService } from '@auth/services/auth.service';
import { signInFirst } from '@core/guards/auth-guard';
import { LanguageSwitcher } from '@core/i18n/language-switcher/language-switcher';
import { NAV_ITEMS } from '@core/navigation/navigation';

/** The signed-in shell (FE-07): a header with the user and sign-out, the navigation, the page. */
@Component({
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    TranslocoPipe,
    ButtonModule,
    LanguageSwitcher,
  ],
  selector: 'app-main-layout',
  styleUrl: './main-layout.css',
  templateUrl: './main-layout.html',
})
export class MainLayout {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly allNavItems = inject(NAV_ITEMS);

  /** First and last name, or the email when the profile has no name. */
  protected readonly userName = computed(() => {
    const user = this.authService.currentUser();
    const name = [user?.firstname, user?.lastname].filter(Boolean).join(' ');
    return name || user?.email || '';
  });

  /** The entries this user may open; the list follows the session. */
  protected readonly navItems = computed(() => {
    this.authService.currentUser();
    return this.allNavItems.filter(
      (item) => !item.permissions || this.authService.hasAllPermissions([...item.permissions]),
    );
  });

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

  /**
   * Ends the session. The state is cleared even if the call fails (FE-01), so the effect above
   * leaves the page either way; a failure is shown by errorInterceptor.
   */
  protected signOut(): void {
    this.authService.logout().subscribe({ error: () => undefined });
  }
}
