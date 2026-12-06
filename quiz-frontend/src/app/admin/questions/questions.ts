import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AdminService } from '../../core/admin.service';
import { Category, PracticePage, QuestionDto, SubCategory } from '../../core/models';

@Component({
  selector: 'app-questions',
  imports: [RouterLink, FormsModule],
  templateUrl: './questions.html',
  styleUrl: './questions.css',
})
export class Questions {
  private api = inject(AdminService);

  categories = signal<Category[]>([]);
  data = signal<PracticePage | null>(null);
  error = signal('');
  categoryId: number | null = null;
  search = '';
  pageSize = signal(20);
  subCategories = signal<SubCategory[]>([]);
  subCategoryId: number | null = null;

  // used by your table
  questions = computed(() => this.data()?.items ?? []);
  total = computed(() => this.data()?.totalItems ?? 0);
  firstShown = computed(() => {
    const d = this.data();
    return !d || d.totalItems === 0 ? 0 : d.page * this.pageSize() + 1;
  });
  lastShown = computed(() => {
    const d = this.data();
    return d ? d.page * this.pageSize() + d.items.length : 0;
  });

  constructor() {
    this.api.categories().subscribe(c => this.categories.set(c));
    this.load(0);
  }

  // onFilter(id: number | null) {
  //   this.categoryId = id;
  //   this.load(0);
  // }
  onFilter(id: number | null) {
    this.categoryId = id;
    this.subCategoryId = null;
    this.subCategories.set([]);
    if (id) this.api.subCategories(id).subscribe(s => this.subCategories.set(s));
    this.load(0);
  }

  onSubFilter(id: number | null) {
    this.subCategoryId = id;
    this.load(0);
  }

  onSize(size: number) {
    this.pageSize.set(Number(size));
    this.load(0);
  }

  clearSearch() {
    this.search = '';
    this.load(0);
  }

  load(page: number) {
    this.error.set('');
    this.api.questions(this.categoryId, this.subCategoryId, this.search, page, this.pageSize()).subscribe({
      next: d => {
        // the last item of the last page was deleted: go back one page
        if (d.items.length === 0 && d.page > 0 && d.totalPages > 0) {
          this.load(d.totalPages - 1);
          return;
        }
        this.data.set(d);
      },
      error: e => this.error.set(e.error?.message ?? 'Could not load the questions')
    });
  }

  correctText(q: QuestionDto) {
    return q.options.find(o => o.correct)?.text ?? '';
  }

  remove(q: QuestionDto) {
    if (!confirm('Delete this question?')) return;
    this.error.set('');
    this.api.deleteQuestion(q.id!).subscribe({
      next: () => this.load(this.data()?.page ?? 0),
      error: e => this.error.set(e.error?.message ?? 'Could not delete the question')
    });
  }
}
