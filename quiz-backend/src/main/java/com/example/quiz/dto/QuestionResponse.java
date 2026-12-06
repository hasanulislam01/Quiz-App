package com.example.quiz.dto;

import java.util.List;

//public record QuestionResponse (Long id, String text, Long categoryId,
//                                String categoryName, List<OptionDto> options) {
//}

public record QuestionResponse(Long id, String text, Long categoryId, String categoryName,
                               Long subCategoryId, String subCategoryName, List<OptionDto> options) { }