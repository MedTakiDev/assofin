import { Component, inject, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { EyeIcon } from 'primeng/icons/eye';
import { EyeSlashIcon } from 'primeng/icons/eyeslash';
import { IconField } from 'primeng/iconfield';
import { InputIcon } from 'primeng/inputicon';
import { InputPassword } from 'primeng/inputpassword';
import { InputText } from 'primeng/inputtext';
import { LoginRequestDto } from '@auth/dto/login-request.dto';
import { TranslocoPipe } from '@jsverse/transloco';

@Component({
  selector: 'app-login-form',
  imports: [
    ReactiveFormsModule, // <-- Added ReactiveFormsModule (Removed FormsModule)
    ButtonModule,
    EyeIcon,
    EyeSlashIcon,
    IconField,
    InputIcon,
    InputPassword,
    InputText,
    TranslocoPipe,
  ],
  styleUrl: './login-form.css',
  templateUrl: './login-form.html',
})
export class LoginForm {
  // UI state signals
  mask = signal<boolean>(true);
  submitLogin = output<LoginRequestDto>();
  private readonly fb = inject(FormBuilder);
  // Reactive Form Definition
  loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]],
  });

  toggleMask(): void {
    this.mask.update((v) => !v);
  }

  public signIn(event: Event): void {
    // Explicitly prevent standard browser GET navigation
    event.preventDefault();

    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    const authCredentials: LoginRequestDto = this.loginForm.getRawValue();
    this.submitLogin.emit(authCredentials);
  }
}
