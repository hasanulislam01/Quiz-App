import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { QuizService } from '../../core/quiz.service';

@Component({
  selector: 'app-feedback',
  imports: [FormsModule],
  templateUrl: './feedback.html',
  styleUrl: './feedback.css',
})
export class Feedback {
  private api = inject(QuizService);

  rating = signal(0);
  message = '';
  saving = signal(false);
  done = signal(false);
  error = signal('');

  submit() {
    this.done.set(false);
    this.error.set('');
    if (this.rating() === 0) {
      this.error.set('Please choose a star rating.');
      return;
    }
    if (!this.message.trim()) {
      this.error.set('Please write your feedback.');
      return;
    }
    this.saving.set(true);
    this.api.sendFeedback(this.rating(), this.message.trim()).subscribe({
      next: () => {
        this.done.set(true);
        this.rating.set(0);
        this.message = '';
        this.saving.set(false);
      },
      error: e => {
        this.error.set(e.error?.message ?? 'Could not send your feedback');
        this.saving.set(false);
      }
    });
  }
}
