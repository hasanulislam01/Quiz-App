import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { AdminService } from '../../core/admin.service';
import { FeedbackItem } from '../../core/models';

@Component({
  selector: 'app-feedback',
  imports: [DatePipe],
  templateUrl: './feedback.html',
  styleUrl: './feedback.css',
})
export class Feedback {
  private api = inject(AdminService);

  items = signal<FeedbackItem[]>([]);
  error = signal('');
  average = computed(() => {
    const list = this.items();
    if (list.length === 0) return '0';
    return (list.reduce((sum, f) => sum + f.rating, 0) / list.length).toFixed(1);
  });

  constructor() {
    this.load();
  }

  load() {
    this.api.feedback().subscribe(f => this.items.set(f));
  }

  stars(n: number) {
    return '\u2605'.repeat(n) + '\u2606'.repeat(5 - n);
  }

  remove(f: FeedbackItem) {
    if (!confirm('Delete this feedback?')) return;
    this.api.deleteFeedback(f.id).subscribe({
      next: () => this.load(),
      error: e => this.error.set(e.error?.message ?? 'Could not delete')
    });
  }
}
