import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-forgot-password',
  imports: [FormsModule, RouterLink],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css',
})
export class ForgotPassword {
  private auth = inject(AuthService);

  email = '';
  message = signal('');
  error = signal('');
  loading = signal(false);

  submit() {
    this.message.set('');
    this.error.set('');
    if (!this.email.trim()) {
      this.error.set('Please enter your email address.');
      return;
    }
    this.loading.set(true);
    this.auth.forgotPassword(this.email).subscribe({
      next: r => {
        this.message.set(r.message);
        this.loading.set(false);
      },
      error: e => {
        this.error.set(e.error?.message ?? 'Something went wrong. Please try again.');
        this.loading.set(false);
      }
    });
  }
}
