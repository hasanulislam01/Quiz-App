import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { QuizService } from '../../core/quiz.service';
import { Category, ExamSettings, SubCategory } from '../../core/models';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-home',
  imports: [FormsModule],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  private api = inject(QuizService);
  private router = inject(Router);
  subCategories = signal<SubCategory[]>([]);
  selected: Record<number, number | null> = {};
  
    categories = signal<Category[]>([]);
    settings = signal<ExamSettings | null>(null);
    starting = signal<number | null>(null);
    error = signal('');
  
    constructor() {
      this.api.categories().subscribe({
        next: c => this.categories.set(c),
        error: () => this.error.set('Could not load quiz categories. Please refresh the page.')
      });

      // this.api.subCategories().subscribe(s => this.subCategories.set(s));

      this.api.subCategories().subscribe({
        next: s => this.subCategories.set(s),
        error: () => this.error.set('Could not load sub categories.')
      });
  
      this.api.settings().subscribe({
        next: s => this.settings.set(s),
        error: () => this.error.set('Could not load exam settings.')
      });
      
    }

    subsOf(categoryId: number) {
      return this.subCategories().filter(s => s.categoryId === categoryId);
    }
  
    start(c: Category) {
      this.error.set('');
      this.starting.set(c.id);
  
      this.api.start(c.id, this.selected[c.id] ?? null).subscribe({
        next: attempt => this.router.navigate(['/quiz', attempt.id]),
        error: e => {
          this.error.set(e.error?.message ?? 'Could not start the exam');
          this.starting.set(null);
        }
      });
    }
}
