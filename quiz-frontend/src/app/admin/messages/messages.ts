import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { AdminService } from '../../core/admin.service';
import { ContactItem } from '../../core/models';

@Component({
  selector: 'app-messages',
  imports: [DatePipe],
  templateUrl: './messages.html',
  styleUrl: './messages.css',
})
export class Messages {
  private api = inject(AdminService);

  items = signal<ContactItem[]>([]);
  error = signal('');

  constructor() {
    this.load();
  }

  load() {
    this.api.contactMessages().subscribe(m => this.items.set(m));
  }

  markRead(m: ContactItem) {
    this.api.markContactRead(m.id).subscribe({
      next: () => this.load(),
      error: e => this.error.set(e.error?.message ?? 'Could not update')
    });
  }

  remove(m: ContactItem) {
    if (!confirm('Delete this message?')) return;
    this.api.deleteContact(m.id).subscribe({
      next: () => this.load(),
      error: e => this.error.set(e.error?.message ?? 'Could not delete')
    });
  }
}
