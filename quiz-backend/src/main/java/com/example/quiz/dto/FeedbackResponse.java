package com.example.quiz.dto;

import java.time.Instant;

public record FeedbackResponse(Long id, String userName, String userEmail,
                               int rating, String message, Instant createdAt) { }

