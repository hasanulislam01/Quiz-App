package com.example.quiz.controller;

import com.example.quiz.dto.ImportResult;
import com.example.quiz.dto.PracticePage;
import com.example.quiz.dto.QuestionRequest;
import com.example.quiz.dto.QuestionResponse;
import com.example.quiz.service.QuestionImportService;
import com.example.quiz.service.QuestionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/admin/questions")
@RequiredArgsConstructor
public class QuestionController {
    private final QuestionService service;
    private final QuestionImportService importService;

//    @GetMapping
//    public List<QuestionResponse> list(@RequestParam(required = false) Long categoryId) {
//        return service.list(categoryId);
//    }

    @GetMapping("/{id}")
    public QuestionResponse get(@PathVariable Long id) { return service.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionResponse create(@Valid @RequestBody QuestionRequest r) { return service.create(r); }

    @PutMapping("/{id}")
    public QuestionResponse update(@PathVariable Long id, @Valid @RequestBody QuestionRequest r) {
        return service.update(id, r);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { service.delete(id); }

//    @GetMapping
//    public PracticePage list(@RequestParam(required = false) Long categoryId,
//                             @RequestParam(required = false) String q,
//                             @RequestParam(defaultValue = "0") int page,
//                             @RequestParam(defaultValue = "20") int size) {
//        return service.adminPage(categoryId, q, page, size);
//    }

    @GetMapping
    public PracticePage list(@RequestParam(required = false) Long categoryId,
                             @RequestParam(required = false) Long subCategoryId,
                             @RequestParam(required = false) String q,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "20") int size) {
        return service.adminPage(categoryId, subCategoryId, q, page, size);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResult importQuestions(@RequestParam("file") MultipartFile file,
                                        @RequestParam(defaultValue = "false") boolean dryRun) {
        return importService.importFile(file, dryRun);
    }
}
