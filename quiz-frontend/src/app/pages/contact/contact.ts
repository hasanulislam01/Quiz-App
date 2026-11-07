import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';
import { QuizService } from '../../core/quiz.service';

@Component({
  selector: 'app-contact',
  imports: [FormsModule],
  templateUrl: './contact.html',
  styleUrl: './contact.css',
})
export class Contact {
  private api = inject(QuizService);
  private auth = inject(AuthService);

  name = this.auth.user()?.name ?? '';
  email = this.auth.user()?.email ?? '';
  subject = '';
  message = '';
  saving = signal(false);
  done = signal(false);
  error = signal('');

  submit() {
    this.done.set(false);
    this.error.set('');
    if (!this.name.trim() || !this.email.trim() || !this.subject.trim() || !this.message.trim()) {
      this.error.set('Please fill in every field.');
      return;
    }
    this.saving.set(true);
    this.api.sendContact({
      name: this.name, email: this.email, subject: this.subject, message: this.message
    }).subscribe({
      next: () => {
        this.done.set(true);
        this.subject = '';
        this.message = '';
        this.saving.set(false);
      },
      error: e => {
        this.error.set(e.error?.message ?? 'Could not send your message');
        this.saving.set(false);
      }
    });
  }
}
