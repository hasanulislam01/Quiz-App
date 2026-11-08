import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-reset-password',
  imports: [FormsModule, RouterLink],
  templateUrl: './reset-password.html',
  styleUrl: './reset-password.css',
})
export class ResetPassword {
  private auth = inject(AuthService);
  private route = inject(ActivatedRoute);

  private token = this.route.snapshot.queryParamMap.get('token') ?? '';
  password = '';
  confirm = '';
  error = signal('');
  message = signal('');
  loading = signal(false);
  done = signal(false);

  submit() {
    this.error.set('');
    if (!this.token) {
      this.error.set('The reset link is incomplete. Please request a new one.');
      return;
    }
    if (this.password.length < 6) {
      this.error.set('The password must be at least 6 characters.');
      return;
    }
    if (this.password !== this.confirm) {
      this.error.set('The two passwords do not match.');
      return;
    }
    this.loading.set(true);
    this.auth.resetPassword(this.token, this.password).subscribe({
      next: r => {
        this.message.set(r.message);
        this.done.set(true);
        this.loading.set(false);
      },
      error: e => {
        this.error.set(e.error?.message ?? 'Could not change the password');
        this.loading.set(false);
      }
    });
  }
}
