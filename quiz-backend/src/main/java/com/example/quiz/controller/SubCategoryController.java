package com.example.quiz.controller;

import com.example.quiz.dto.SubCategoryRequest;
import com.example.quiz.dto.SubCategoryResponse;
import com.example.quiz.entity.Category;
import com.example.quiz.entity.SubCategory;
import com.example.quiz.exception.ApiException;
import com.example.quiz.repository.CategoryRepository;
import com.example.quiz.repository.QuestionRepository;
import com.example.quiz.repository.SubCategoryRepository;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class SubCategoryController {
    private final SubCategoryRepository repo;
    private final CategoryRepository categoryRepo;
    private final QuestionRepository questionRepo;

    // users and admins: optional filter by category
    @GetMapping({"/api/sub-categories", "/api/admin/sub-categories"})
    @Transactional(readOnly = true)
    public List<SubCategoryResponse> list(@RequestParam(required = false) Long categoryId) {
        List<SubCategory> items = categoryId == null
                ? repo.findAllByOrderByCategoryNameAscNameAsc()
                : repo.findByCategoryIdOrderByNameAsc(categoryId);
        return items.stream().map(this::toResponse).toList();
    }

    @PostMapping("/api/admin/sub-categories")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public SubCategoryResponse create(@Valid @RequestBody SubCategoryRequest r) {
        Category category = findCategory(r.categoryId());
        String name = r.name().trim();
        if (repo.existsByCategoryIdAndNameIgnoreCase(category.getId(), name)) {
            throw new ApiException(HttpStatus.CONFLICT, "This category already has a sub category with this name");
        }
        SubCategory s = new SubCategory();
        s.setCategory(category);
        s.setName(name);
        s.setDescription(r.description());
        return toResponse(repo.save(s));
    }

    @PutMapping("/api/admin/sub-categories/{id}")
    @Transactional
    public SubCategoryResponse update(@PathVariable Long id, @Valid @RequestBody SubCategoryRequest r) {
        SubCategory s = find(id);
        Category category = findCategory(r.categoryId());
        String name = r.name().trim();
        boolean changed = !s.getName().equalsIgnoreCase(name) || !s.getCategory().getId().equals(category.getId());
        if (changed && repo.existsByCategoryIdAndNameIgnoreCase(category.getId(), name)) {
            throw new ApiException(HttpStatus.CONFLICT, "This category already has a sub category with this name");
        }
        s.setCategory(category);          // moving it also moves its questions to the new category
        s.setName(name);
        s.setDescription(r.description());
        return toResponse(repo.save(s));
    }

    @DeleteMapping("/api/admin/sub-categories/{id}")
    @Transactional
    public void delete(@PathVariable Long id) {
        SubCategory s = find(id);
        if (questionRepo.countBySubCategoryId(id) > 0) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "This sub category still has questions. Delete or move them first.");
        }
        repo.delete(s);
    }

    private SubCategory find(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Sub category not found"));
    }

    private Category findCategory(Long id) {
        return categoryRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    private SubCategoryResponse toResponse(SubCategory s) {
        return new SubCategoryResponse(s.getId(), s.getName(), s.getDescription(),
                s.getCategory().getId(), s.getCategory().getName(),
                questionRepo.countBySubCategoryId(s.getId()));
    }
}
