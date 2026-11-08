import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-verify-email',
  imports: [RouterLink],
  templateUrl: './verify-email.html',
  styleUrl: './verify-email.css',
})
export class VerifyEmail {
  private auth = inject(AuthService);
  private route = inject(ActivatedRoute);

  loading = signal(true);
  message = signal('');
  error = signal('');

  constructor() {
    const token = this.route.snapshot.queryParamMap.get('token');
    if (!token) {
      this.error.set('The verification link is incomplete.');
      this.loading.set(false);
      return;
    }
    this.auth.verifyEmail(token).subscribe({
      next: r => {
        this.message.set(r.message);
        this.loading.set(false);
      },
      error: e => {
        this.error.set(e.error?.message ?? 'Verification failed');
        this.loading.set(false);
      }
    });
  }
}
