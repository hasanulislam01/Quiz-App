package com.example.quiz.dto;

import java.time.Instant;

public record FeedbackPublicResponse(String userName, int rating, String message, Instant createdAt) {
}
