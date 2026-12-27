import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideTestI18n } from '../../../testing/i18n';
import { AuthLayout } from './auth-layout';

/** The signed-out frame: the page, the language choice, a decorative background. */
describe('AuthLayout', () => {
  it('holds the routed page, the language switcher, and an image screen readers skip', async () => {
    await TestBed.configureTestingModule({
      imports: [AuthLayout],
      providers: [provideTestI18n(), provideRouter([])],
    }).compileComponents();
    const fixture = TestBed.createComponent(AuthLayout);
    await fixture.whenStable();
    const root = fixture.nativeElement as HTMLElement;

    expect(root.querySelector('router-outlet')).not.toBeNull();
    expect(root.querySelector('app-language-switcher select')).not.toBeNull();
    expect(root.querySelector('img.bg-image')?.getAttribute('alt')).toBe('');
  });
});
