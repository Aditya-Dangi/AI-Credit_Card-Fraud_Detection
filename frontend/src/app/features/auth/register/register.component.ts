import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { finalize } from 'rxjs';
import { MessageResponse } from '../../../shared/models/message-response.model';
import { AuthService } from '../../../core/services/auth.service';

import { RegisterRequest } from '../../../shared/models/auth-request.model';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css',
})
export class RegisterComponent {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);
  private snackBar = inject(MatSnackBar);

  loading = signal(false);

  hidePassword = true;
  hideConfirmPassword = true;

  registerForm = this.fb.group({
    username: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    confirmPassword: ['', Validators.required],
  });

  get passwordMismatch(): boolean {
    const password = this.registerForm.value.password;
    const confirm = this.registerForm.value.confirmPassword;

    return !!password && !!confirm && password !== confirm;
  }

  register(): void {
    if (this.registerForm.invalid || this.passwordMismatch) {
      this.registerForm.markAllAsTouched();

      return;
    }

    this.loading.set(true);

    const request: RegisterRequest = {
      username: this.registerForm.value.username!,

      email: this.registerForm.value.email!,

      password: this.registerForm.value.password!,
    };

    this.authService
      .register(request)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
      next: (response: MessageResponse) => {
        this.snackBar.open(response.message, 'Close', {
          duration: 3000,
        });

        this.router.navigate(['/login']);
      },

      error: (err) => {
        this.snackBar.open(
          err.error?.message ?? 'Registration failed',

          'Close',

          {
            duration: 3500,
          },
        );
      },
    });
  }
}
