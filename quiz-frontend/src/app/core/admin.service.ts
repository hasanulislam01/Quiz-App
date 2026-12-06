import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { API_URL } from './api';
import {
  AdminUser, AttemptSummary, Category, Dashboard, ExamSettings, QuestionDto, FeedbackItem, ContactItem, PracticePage, ImportResult, SubCategory
} from './models';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private http = inject(HttpClient);
  private base = `${API_URL}/admin`;

  dashboard() { return this.http.get<Dashboard>(`${this.base}/dashboard`); }

  // categories
  categories() { return this.http.get<Category[]>(`${this.base}/categories`); }
  createCategory(body: { name: string; description: string }) {
    return this.http.post<Category>(`${this.base}/categories`, body);
  }
  updateCategory(id: number, body: { name: string; description: string }) {
    return this.http.put<Category>(`${this.base}/categories/${id}`, body);
  }
  deleteCategory(id: number) { return this.http.delete<void>(`${this.base}/categories/${id}`); }

  // questions
  // questions(categoryId?: number | null) {
  //   let params = new HttpParams();
  //   if (categoryId) params = params.set('categoryId', categoryId);
  //   return this.http.get<QuestionDto[]>(`${this.base}/questions`, { params });
  // }
  question(id: number) { return this.http.get<QuestionDto>(`${this.base}/questions/${id}`); }
  createQuestion(body: QuestionDto) { return this.http.post<QuestionDto>(`${this.base}/questions`, body); }
  updateQuestion(id: number, body: QuestionDto) {
    return this.http.put<QuestionDto>(`${this.base}/questions/${id}`, body);
  }
  deleteQuestion(id: number) { return this.http.delete<void>(`${this.base}/questions/${id}`); }

  // settings, users, attempts
  settings() { return this.http.get<ExamSettings>(`${this.base}/settings`); }
  updateSettings(body: ExamSettings) { return this.http.put<ExamSettings>(`${this.base}/settings`, body); }
  users() { return this.http.get<AdminUser[]>(`${this.base}/users`); }
  attempts(categoryId?: number | null, userId?: number | null) {
    let params = new HttpParams();
    if (categoryId) params = params.set('categoryId', categoryId);
    if (userId) params = params.set('userId', userId);
    return this.http.get<AttemptSummary[]>(`${this.base}/attempts`, { params });
  }
  feedback() { return this.http.get<FeedbackItem[]>(`${this.base}/feedback`); }
  deleteFeedback(id: number) { return this.http.delete<void>(`${this.base}/feedback/${id}`); }

  contactMessages() { return this.http.get<ContactItem[]>(`${this.base}/contact`); }
  markContactRead(id: number) { return this.http.put<ContactItem>(`${this.base}/contact/${id}/read`, {}); }
  deleteContact(id: number) { return this.http.delete<void>(`${this.base}/contact/${id}`); }

//   questions(categoryId: number | null, q: string, page: number, size: number) {
//   let params = new HttpParams().set('q', q).set('page', page).set('size', size);
//   if (categoryId) params = params.set('categoryId', categoryId);
//   return this.http.get<PracticePage>(`${this.base}/questions`, { params });
// }

importQuestions(file: File, dryRun: boolean) {
  const form = new FormData();
  form.append('file', file);
  return this.http.post<ImportResult>(`${this.base}/questions/import`, form,
    { params: new HttpParams().set('dryRun', dryRun) });
}

questions(categoryId: number | null, subCategoryId: number | null, q: string, page: number, size: number) {
  let params = new HttpParams().set('q', q).set('page', page).set('size', size);
  if (categoryId) params = params.set('categoryId', categoryId);
  if (subCategoryId) params = params.set('subCategoryId', subCategoryId);
  return this.http.get<PracticePage>(`${this.base}/questions`, { params });
}

subCategories(categoryId?: number | null) {
  let params = new HttpParams();
  if (categoryId) params = params.set('categoryId', categoryId);
  return this.http.get<SubCategory[]>(`${this.base}/sub-categories`, { params });
}
createSubCategory(body: { name: string; description: string; categoryId: number }) {
  return this.http.post<SubCategory>(`${this.base}/sub-categories`, body);
}
updateSubCategory(id: number, body: { name: string; description: string; categoryId: number }) {
  return this.http.put<SubCategory>(`${this.base}/sub-categories/${id}`, body);
}
deleteSubCategory(id: number) {
  return this.http.delete<void>(`${this.base}/sub-categories/${id}`);
}
}