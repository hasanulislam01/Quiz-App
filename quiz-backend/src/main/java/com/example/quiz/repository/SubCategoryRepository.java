package com.example.quiz.repository;

import com.example.quiz.entity.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {
    List<SubCategory> findByCategoryIdOrderByNameAsc(Long categoryId);
    List<SubCategory> findAllByOrderByCategoryNameAscNameAsc();
    boolean existsByCategoryIdAndNameIgnoreCase(Long categoryId, String name);
    long countByCategoryId(Long categoryId);
}
