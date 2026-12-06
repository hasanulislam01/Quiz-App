package com.example.quiz.dto;

import jakarta.validation.constraints.*;

public record SubCategoryRequest(
        @NotBlank @Size(max = 255) String name,
        String description,
        @NotNull Long categoryId) { }
