import { Component, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { AppPermission } from '@auth/dto/auth-user-profile.dto';
import { AuthService } from '@auth/services/auth.service';
import { APP_CONFIG } from '@core/config/app.config';
import { provideApiHttpClient } from '@core/interceptors/api-interceptors';
import { TEST_APP_CONFIG } from '../../../../testing/test-providers';
import { provideTestI18n } from '../../../../testing/i18n';
import { ADMIN_PROFILE, mockNotifications, signInAs } from '../../../../testing/auth-fixtures';
import { HasPermissionDirective } from './has-permission.directive';

@Component({
  imports: [HasPermissionDirective],
  template: `
    <button id="create" *appHasPermission="'role:create'">New role</button>
    <button id="delete" *appHasPermission="'role:delete'">Delete</button>
    <p id="all" *appHasPermission="both()">Read and create</p>
    <p id="any" *appHasPermission="['role:delete', 'role:read']; match: 'any'">Any</p>
  `,
})
class Host {
  readonly both = signal<AppPermission[]>(['role:read', 'role:create']);
}

/** FE-04: parts of a page shown only to who may use them, following the session. */
describe('HasPermissionDirective', () => {
  let host: ReturnType<typeof TestBed.createComponent<Host>>;

  const shown = (id: string): boolean =>
    (host.nativeElement as HTMLElement).querySelector(`#${id}`) !== null;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [Host],
      providers: [
        provideApiHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
        { provide: APP_CONFIG, useValue: TEST_APP_CONFIG },
        provideTestI18n(),
        mockNotifications(),
      ],
    });
    await signInAs(ADMIN_PROFILE);
    host = TestBed.createComponent(Host);
    host.detectChanges();
  });

  afterEach(() => TestBed.inject(HttpTestingController).verify());

  it('shows what the user may do, hides the rest', () => {
    expect(shown('create')).toBe(true);
    expect(shown('delete')).toBe(false);
    expect(shown('all')).toBe(true);
    expect(shown('any')).toBe(true);
  });

  it('several permissions: all of them by default', () => {
    host.componentInstance.both.set(['role:read', 'role:delete']);
    host.detectChanges();
    expect(shown('all')).toBe(false);
  });

  it('follows the session: hidden on sign-out, shown again for the next user', async () => {
    TestBed.inject(AuthService).clearSession();
    host.detectChanges();
    expect(['create', 'all', 'any'].some(shown)).toBe(false);

    await signInAs({ ...ADMIN_PROFILE, role: { name: 'AUDITOR', permissions: ['role:delete'] } });
    host.detectChanges();
    expect(shown('delete')).toBe(true);
    expect(shown('create')).toBe(false);
  });
});
