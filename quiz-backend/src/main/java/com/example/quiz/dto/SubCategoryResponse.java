package com.example.quiz.dto;

public record SubCategoryResponse(
        Long id, String name, String description, Long categoryId, String categoryName, long questionCount
) { }
