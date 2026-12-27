import { Component, computed, inject } from '@angular/core';
import { AuthService } from '@auth/services/auth.service';

/** The signed-in home page (FE-04): the first page after signing in. */
@Component({
  selector: 'app-home-page',
  styleUrl: './home-page.css',
  templateUrl: './home-page.html',
})
export class HomePage {
  private readonly authService = inject(AuthService);
  protected readonly name = computed(() => {
    const user = this.authService.currentUser();
    return user?.firstname ?? user?.email ?? '';
  });
}
