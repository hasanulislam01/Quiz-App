import { Component, OnDestroy, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { QuizService } from '../../core/quiz.service';
import { AttemptDetail } from '../../core/models';

@Component({
  selector: 'app-quiz',
  imports: [FormsModule],
  templateUrl: './quiz.html',
  styleUrl: './quiz.css',
})
export class Quiz {
  private api = inject(QuizService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  private id = Number(this.route.snapshot.paramMap.get('id'));
  private storageKey = `quiz-answers-${this.id}`;
  private timer?: ReturnType<typeof setInterval>;

  showSubmitDialog = signal(false);

  

  attempt = signal<AttemptDetail | null>(null);
  page = signal(0);
  pageSize = signal(Number(localStorage.getItem('quiz-page-size')) === 10 ? 10 : 5);
  answers = signal<Record<number, number>>({});
  remaining = signal(0);
  submitting = signal(false);
  error = signal('');

  questions = computed(() => this.attempt()?.questions ?? []);
  totalPages = computed(() => Math.max(1, Math.ceil(this.questions().length / this.pageSize())));
  pageQuestions = computed(() => {
    const start = this.page() * this.pageSize();
    return this.questions().slice(start, start + this.pageSize());
  });
  answeredCount = computed(() => Object.keys(this.answers()).length);
  display = computed(() => {
    const s = this.remaining();
    const mm = String(Math.floor(s / 60)).padStart(2, '0');
    const ss = String(s % 60).padStart(2, '0');
    return `${mm}:${ss}`;
  });

  constructor() {
    this.api.getAttempt(this.id).subscribe({
      next: a => {
        if (a.status !== 'IN_PROGRESS') {
          this.router.navigate(['/result', a.id]);
          return;
        }
        this.attempt.set(a);
        this.restoreAnswers();
        this.startTimer(a.remainingSeconds);
      },
      error: e => this.error.set(e.error?.message ?? 'Could not load the exam')
    });
  }

  select(questionId: number, optionId: number) {
    this.answers.update(a => ({ ...a, [questionId]: optionId }));
    sessionStorage.setItem(this.storageKey, JSON.stringify(this.answers()));   // survives a page refresh
  }

  // ----- paging -----

  setPageSize(size: number) {
    const firstIndex = this.page() * this.pageSize();   // keep the same question in view
    this.pageSize.set(Number(size));
    this.page.set(Math.floor(firstIndex / this.pageSize()));
    localStorage.setItem('quiz-page-size', String(this.pageSize()));
  }

  goPage(p: number) {
    if (p < 0 || p >= this.totalPages()) return;
    this.page.set(p);
    window.scrollTo({ top: 0 });
  }

  goToQuestion(index: number) {
    this.goPage(Math.floor(index / this.pageSize()));
  }

  isOnPage(index: number) {
    return Math.floor(index / this.pageSize()) === this.page();
  }

  // ----- submit and timer -----

  submit(auto: boolean) {
    if (this.submitting()) return;
    const unanswered = this.questions().length - this.answeredCount();
    if (!auto && unanswered > 0 && !confirm(`You have ${unanswered} unanswered question(s). Submit anyway?`)) {
      return;
    }
    this.submitting.set(true);
    this.stopTimer();
    const payload = Object.entries(this.answers())
      .map(([q, o]) => ({ questionId: Number(q), optionId: o }));
    this.api.submit(this.id, payload).subscribe({
      next: a => {
        sessionStorage.removeItem(this.storageKey);
        this.router.navigate(['/result', a.id]);
      },
      error: e => {
        this.error.set(e.error?.message ?? 'Submit failed. Click Submit exam to try again.');
        this.submitting.set(false);
      }
    });
  }

  private restoreAnswers() {
    try {
      const raw = sessionStorage.getItem(this.storageKey);
      if (raw) this.answers.set(JSON.parse(raw));
    } catch { /* ignore */ }
  }

  private startTimer(seconds: number) {
    const endAt = Date.now() + seconds * 1000;
    const tick = () => {
      const left = Math.max(0, Math.round((endAt - Date.now()) / 1000));
      this.remaining.set(left);
      if (left === 0) {
        this.stopTimer();
        this.submit(true);
      }
    };
    tick();
    if (this.remaining() > 0) {
      this.timer = setInterval(tick, 1000);
    }
  }

  private stopTimer() {
    if (this.timer) clearInterval(this.timer);
    this.timer = undefined;
  }

  ngOnDestroy() {
    this.stopTimer();
  }

  openSubmitDialog() {
  this.showSubmitDialog.set(true);
}

closeSubmitDialog() {
  this.showSubmitDialog.set(false);
}

confirmSubmit() {
  this.showSubmitDialog.set(false);
  this.submit(false);
}
}
