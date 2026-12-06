import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AdminService } from '../../core/admin.service';
import { Category, SubCategory } from '../../core/models';

@Component({
  selector: 'app-sub-categories',
  imports: [FormsModule],
  templateUrl: './sub-categories.html',
  styleUrl: './sub-categories.css',
})
export class SubCategories {
  private api = inject(AdminService);

  categories = signal<Category[]>([]);
  items = signal<SubCategory[]>([]);
  editingId = signal<number | null>(null);
  error = signal('');
  filterCategoryId: number | null = null;
  categoryId: number | null = null;
  name = '';
  description = '';

  constructor() {
    this.api.categories().subscribe(c => this.categories.set(c));
    this.load();
  }

  load() {
    this.api.subCategories(this.filterCategoryId).subscribe(s => this.items.set(s));
  }

  onFilter(id: number | null) {
    this.filterCategoryId = id;
    this.load();
  }

  edit(s: SubCategory) {
    this.editingId.set(s.id);
    this.categoryId = s.categoryId;
    this.name = s.name;
    this.description = s.description ?? '';
  }

  reset() {
    this.editingId.set(null);
    this.name = '';
    this.description = '';
  }

  save() {
    this.error.set('');
    if (this.categoryId === null || !this.name.trim()) {
      this.error.set('Please choose a category and enter a name.');
      return;
    }
    const body = { name: this.name, description: this.description, categoryId: this.categoryId };
    const id = this.editingId();
    const request = id === null ? this.api.createSubCategory(body) : this.api.updateSubCategory(id, body);
    request.subscribe({
      next: () => { this.reset(); this.load(); },
      error: e => this.error.set(e.error?.message ?? 'Could not save the sub category')
    });
  }

  remove(s: SubCategory) {
    if (!confirm(`Delete the sub category ${s.name}?`)) return;
    this.error.set('');
    this.api.deleteSubCategory(s.id).subscribe({
      next: () => this.load(),
      error: e => this.error.set(e.error?.message ?? 'Could not delete the sub category')
    });
  }
}
