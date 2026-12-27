import { Directive, effect, inject, input, TemplateRef, ViewContainerRef } from '@angular/core';
import { AppPermission } from '../dto/auth-user-profile.dto';
import { AuthService } from '../services/auth.service';

/**
 * Shows its element only to a user with the permission(s) (FE-04):
 *
 * ```html
 * <button *appHasPermission="'role:create'">New role</button>
 * <section *appHasPermission="['role:update', 'role:delete']; match: 'any'">...</section>
 * ```
 *
 * Several permissions: all of them by default, `match: 'any'` for at least one. It follows the
 * session: the element appears or disappears when the user signs in, out, or changes. Hiding is
 * for comfort only; the back end refuses the call anyway.
 */
@Directive({ selector: '[appHasPermission]' })
export class HasPermissionDirective {
  readonly appHasPermission = input.required<AppPermission | readonly AppPermission[]>();
  readonly appHasPermissionMatch = input<'all' | 'any'>('all');

  private readonly authService = inject(AuthService);
  private readonly template = inject(TemplateRef<unknown>);
  private readonly container = inject(ViewContainerRef);
  private shown = false;

  constructor() {
    effect(() => {
      const required = this.appHasPermission();
      const permissions: AppPermission[] =
        typeof required === 'string' ? [required] : [...required];
      // Reads currentUser through the service, so the effect runs again when the session changes.
      const allowed =
        this.appHasPermissionMatch() === 'any'
          ? this.authService.hasAnyPermission(permissions)
          : this.authService.hasAllPermissions(permissions);

      if (allowed && !this.shown) {
        this.container.createEmbeddedView(this.template);
        this.shown = true;
      } else if (!allowed && this.shown) {
        this.container.clear();
        this.shown = false;
      }
    });
  }
}
