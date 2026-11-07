import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { QuizService } from '../../core/quiz.service';
import { FeedbackPublicResponse } from '../../core/models';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-landing',
  imports: [RouterLink, DatePipe],
  templateUrl: './landing.html',
  styleUrl: './landing.css',
})
export class Landing {
  auth = inject(AuthService);
  private api = inject(QuizService);
  // items = signal<FeedbackItem[]>([]);

  // constructor() {
  //   this.load();
  // }

  // load() {
  //   this.api.getPublicFeedback().subscribe(f => {
  //     this.items.set(f);
  //   });
  // }
  items = signal<FeedbackPublicResponse[]>([]);
feedbackLoaded = signal(false);

constructor() {
  this.loadFeedback();
}

loadFeedback() {
  this.api.getPublicFeedback().subscribe({
    next: (feedback) => {
      this.items.set(feedback);
      this.feedbackLoaded.set(true);
    },
    error: (err) => {
      console.error('Failed to load feedback:', err);
      this.feedbackLoaded.set(true);
    }
  });
}

  


  features = [
    { title: 'Random questions', text: 'Every exam is a fresh random set of questions from the category you choose.' },
    { title: 'Timed exams', text: 'A countdown timer keeps each exam fair, and it submits automatically when time is up.' },
    { title: 'Answer review', text: 'See your score and check every question with the correct answer afterwards.' }
  ];

  categories = [
    { name: 'General Knowledge', text: 'Everyday facts about the world.' },
    { name: 'Current Affairs', text: 'News and world organisations.' },
    { name: 'Sports', text: 'Games, athletes and tournaments.' },
    { name: 'IQ', text: 'Logic, patterns and numbers.' }
  ];
}
