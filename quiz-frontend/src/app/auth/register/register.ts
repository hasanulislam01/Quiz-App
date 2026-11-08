// import { Component, inject, signal } from '@angular/core';
// import { FormsModule } from '@angular/forms';
// import { Router, RouterLink } from '@angular/router';
// import { AuthService } from '../../core/auth.service';

// @Component({
//   selector: 'app-register',
//   imports: [FormsModule, RouterLink],
//   templateUrl: './register.html',
//   styleUrl: './register.css',
// })
// export class Register {
//   private auth = inject(AuthService);
//   private router = inject(Router);

//   name = '';
//   email = '';
//   password = '';

//   error = signal('');
//   loading = signal(false);
//   showPassword = signal(false);

//   togglePassword() {
//     this.showPassword.update(value => !value);
//   }

//   submit() {
//     if (this.loading()) return;

//     this.error.set('');
//     this.loading.set(true);

//     this.auth.register(this.name, this.email, this.password).subscribe({
//       next: () => {
//         this.router.navigate(['/home']);
//       },
//       error: e => {
//         this.error.set(
//           e.error?.message ?? 'Registration failed. Please try again.'
//         );
//         this.loading.set(false);
//       }
//     });
//   }
// }


import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {
  private auth = inject(AuthService);

  name = '';
  email = '';
  password = '';

  error = signal('');
  info = signal('');
  loading = signal(false);
  resending = signal(false);
  showPassword = signal(false);
  sent = signal(false);        // true after the account is created

  togglePassword() {
    this.showPassword.update(value => !value);
  }

  submit() {
    if (this.loading()) return;

    this.error.set('');
    this.loading.set(true);

    this.auth.register(this.name, this.email, this.password).subscribe({
      next: () => {
        this.sent.set(true);
        this.loading.set(false);
      },
      error: e => {
        this.error.set(
          e.error?.message ?? 'Registration failed. Please try again.'
        );
        this.loading.set(false);
      }
    });
  }

  resend() {
    if (this.resending()) return;

    this.info.set('');
    this.error.set('');
    this.resending.set(true);

    this.auth.resendVerification(this.email).subscribe({
      next: r => {
        this.info.set(r.message);
        this.resending.set(false);
      },
      error: e => {
        this.error.set(
          e.error?.message ?? 'Could not send the email. Please try again.'
        );
        this.resending.set(false);
      }
    });
  }

  // go back to the form, for example when the email address was mistyped
  useDifferentEmail() {
    this.sent.set(false);
    this.info.set('');
    this.error.set('');
    this.password = '';
  }
}