import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdminService } from '../../core/admin.service';
import { ImportResult } from '../../core/models';

@Component({
  selector: 'app-question-import',
  imports: [RouterLink],
  templateUrl: './question-import.html',
  styleUrl: './question-import.css',
})
export class QuestionImport {
  private api = inject(AdminService);

  file = signal<File | null>(null);
  result = signal<ImportResult | null>(null);
  loading = signal(false);
  error = signal('');

  onFile(event: Event) {
    const input = event.target as HTMLInputElement;
    this.file.set(input.files?.[0] ?? null);
    this.result.set(null);
    this.error.set('');
  }

  run(dryRun: boolean) {
    const f = this.file();
    if (!f) return;
    this.loading.set(true);
    this.error.set('');
    this.api.importQuestions(f, dryRun).subscribe({
      next: r => {
        this.result.set(r);
        this.loading.set(false);
      },
      error: e => {
        this.error.set(e.error?.message ?? 'The upload failed');
        this.loading.set(false);
      }
    });
  }

  downloadTemplate() {
    // const csv = '\uFEFFcategory,question,option A,option B,option C,option D,correct\n'
    //   + 'General Knowledge,What is the capital of Japan?,Tokyo,Kyoto,Osaka,Seoul,A\n'
    //   + 'Sports,How many rings are in the Olympic logo?,4,5,6,7,B\n';

    const csv = '\uFEFFcategory,sub category,question,option A,option B,option C,option D,correct\n'
      + 'Sports,Cricket,Which country won the 2011 Cricket World Cup?,India,Sri Lanka,Australia,Pakistan,A\n'
      + 'Sports,Olympics,How many rings are in the Olympic logo?,4,5,6,7,B\n';
    const url = URL.createObjectURL(new Blob([csv], { type: 'text/csv;charset=utf-8' }));
    const a = document.createElement('a');
    a.href = url;
    a.download = 'questions-template.csv';
    a.click();
    URL.revokeObjectURL(url);
  }
}
