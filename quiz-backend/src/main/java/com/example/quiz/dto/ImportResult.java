package com.example.quiz.dto;

import java.util.List;

public record ImportResult(int total, int imported, int duplicates,
                           List<ImportError> errors, boolean dryRun) { }
