import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LoginRequestDto } from '@auth/dto/login-request.dto';
import { provideTestI18n } from '../../../../../testing/i18n';
import { LoginForm } from './login-form';

/** TST-01: the form checks what it can, and emits only valid credentials. */
describe('LoginForm', () => {
  let fixture: ComponentFixture<LoginForm>;
  let emitted: LoginRequestDto[];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LoginForm],
      providers: [provideTestI18n()],
    }).compileComponents();
    fixture = TestBed.createComponent(LoginForm);
    emitted = [];
    fixture.componentInstance.submitLogin.subscribe((value) => emitted.push(value));
    await fixture.whenStable();
  });

  const root = (): HTMLElement => fixture.nativeElement as HTMLElement;
  const input = (id: string): HTMLInputElement => root().querySelector(`#${id}`)!;
  const submitButton = (): HTMLButtonElement => root().querySelector('button[type="submit"]')!;
  const toggle = (): HTMLButtonElement => root().querySelector('button.mask-toggle')!;

  function type(id: string, value: string): void {
    input(id).value = value;
    input(id).dispatchEvent(new Event('input'));
    fixture.detectChanges();
  }

  function submit(): void {
    root().querySelector('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  it('labels each field, with what browsers need to fill them', () => {
    expect(root().querySelector('label[for="email"]')?.textContent?.trim()).toBe('Email');
    expect(root().querySelector('label[for="password"]')?.textContent?.trim()).toBe('Password');
    expect(input('email').autocomplete).toBe('username');
    expect(input('password').autocomplete).toBe('current-password');
  });

  it('valid credentials: emitted once, exactly as typed', () => {
    type('email', 'admin@example.org');
    type('password', 'correct horse');
    expect(submitButton().disabled).toBe(false);
    submit();
    expect(emitted).toEqual([{ email: 'admin@example.org', password: 'correct horse' }]);
  });

  it.each([
    ['', 'secret', 'no email'],
    ['not-an-email', 'secret', 'an invalid email'],
    ['admin@example.org', '', 'no password'],
  ])('nothing emitted with %j / %j (%s), and the fields marked touched', (email, password) => {
    type('email', email);
    type('password', password);
    expect(submitButton().disabled).toBe(true);
    submit();
    expect(emitted).toEqual([]);
    expect(fixture.componentInstance.loginForm.touched).toBe(true);
  });

  it('a submit never reloads the page (no browser GET with the password in the URL)', () => {
    const event = new Event('submit', { cancelable: true });
    root().querySelector('form')!.dispatchEvent(event);
    expect(event.defaultPrevented).toBe(true);
  });

  it('every PrimeNG icon draws something: an empty <svg> is invisible and catches clicks', () => {
    const icons = () => [...root().querySelectorAll('svg[data-p-icon]')];
    const drawn = () => icons().every((svg) => svg.querySelector('path') !== null);
    expect(icons().length).toBeGreaterThan(0);
    expect(drawn()).toBe(true);
    toggle().click();
    fixture.detectChanges();
    expect(root().querySelector('svg[data-p-icon="eyeslash"]')).not.toBeNull();
    expect(drawn()).toBe(true);
  });

  it('the eye button shows and hides the password, and says which it does', () => {
    expect(input('password').type).toBe('password');
    expect(toggle().getAttribute('aria-label')).toBe('Show the password');
    expect(toggle().getAttribute('aria-pressed')).toBe('false');

    toggle().click();
    fixture.detectChanges();
    expect(input('password').type).toBe('text');
    expect(toggle().getAttribute('aria-label')).toBe('Hide the password');
    expect(toggle().getAttribute('aria-pressed')).toBe('true');
    expect(emitted).toEqual([]); // type="button": it never submits the form
  });
});
