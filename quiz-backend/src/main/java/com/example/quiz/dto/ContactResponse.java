package com.example.quiz.dto;

import java.time.Instant;

public record ContactResponse(Long id, String name, String email, String subject,
                              String message, Instant createdAt, boolean handled) { }
