import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { API_URL } from './api';
import { AttemptDetail, AttemptSummary, Category, ExamSettings, PracticePage, UserProfile, FeedbackItem, SubCategory } from './models';

@Injectable({ providedIn: 'root' })
export class QuizService {
  private http = inject(HttpClient);

  categories() { return this.http.get<Category[]>(`${API_URL}/categories`); }
  settings() { return this.http.get<ExamSettings>(`${API_URL}/settings`); }

  // start(categoryId: number) {
  //   return this.http.post<AttemptDetail>(`${API_URL}/attempts/start`, { categoryId });
  // }

  getAttempt(id: number, admin = false) {
    return this.http.get<AttemptDetail>(`${API_URL}/${admin ? 'admin/' : ''}attempts/${id}`);
  }

  submit(id: number, answers: { questionId: number; optionId: number }[]) {
    return this.http.post<AttemptDetail>(`${API_URL}/attempts/${id}/submit`, { answers });
  }

  myAttempts() { return this.http.get<AttemptSummary[]>(`${API_URL}/attempts/my`); }

  // practice(categoryId: number, q: string, page: number, size: number) {
  //   const params = new HttpParams()
  //     .set('categoryId', categoryId).set('q', q).set('page', page).set('size', size);
  //   return this.http.get<PracticePage>(`${API_URL}/practice/questions`, { params });
  // }

  profile() { return this.http.get<UserProfile>(`${API_URL}/profile`); }

  changePassword(currentPassword: string, newPassword: string) {
    return this.http.put<{ message: string }>(`${API_URL}/profile/password`,
      { currentPassword, newPassword });
  }
  sendFeedback(rating: number, message: string) {
    return this.http.post<{ message: string }>(`${API_URL}/feedback`, { rating, message });
  }

  sendContact(body: { name: string; email: string; subject: string; message: string }) {
    return this.http.post<{ message: string }>(`${API_URL}/contact`, body);
  }

  getPublicFeedback() { return this.http.get<FeedbackItem[]>(`${API_URL}/publicFeedback`); }

  subCategories(categoryId?: number | null) {
  let params = new HttpParams();
  if (categoryId) params = params.set('categoryId', categoryId);
  return this.http.get<SubCategory[]>(`${API_URL}/sub-categories`, { params });
}

start(categoryId: number, subCategoryId: number | null) {
  return this.http.post<AttemptDetail>(`${API_URL}/attempts/start`, { categoryId, subCategoryId });
}

practice(categoryId: number, subCategoryId: number | null, q: string, page: number, size: number) {
  let params = new HttpParams().set('categoryId', categoryId).set('q', q).set('page', page).set('size', size);
  if (subCategoryId) params = params.set('subCategoryId', subCategoryId);
  return this.http.get<PracticePage>(`${API_URL}/practice/questions`, { params });
}
}