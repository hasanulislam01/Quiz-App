package com.example.quiz.repository;

import com.example.quiz.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

//public interface QuestionRepository extends JpaRepository<Question, Long> {
//    List<Question> findByCategoryId(Long categoryId);
//    long countByCategoryId(Long categoryId);
//
//    @Query(value = "SELECT * FROM question WHERE category_id = :cid ORDER BY RAND() LIMIT :n",
//            nativeQuery = true)
//    List<Question> findRandomByCategory(@Param("cid") Long categoryId, @Param("n") int n);
//
//    Page<Question> findByCategoryIdAndTextContainingIgnoreCase(Long categoryId, String text, Pageable pageable);
//
//    boolean existsByCategoryIdAndTextIgnoreCase(Long categoryId, String text);
//
//    @Query("select q from Question q where (:categoryId is null or q.category.id = :categoryId) "
//            + "and (:q = '' or lower(q.text) like lower(concat('%', :q, '%')))")
//    Page<Question> search(@Param("categoryId") Long categoryId, @Param("q") String q, Pageable pageable);
//}

public interface QuestionRepository extends JpaRepository<Question, Long> {
    long countBySubCategoryId(Long subCategoryId);
    long countBySubCategoryCategoryId(Long categoryId);
    boolean existsBySubCategoryIdAndTextIgnoreCase(Long subCategoryId, String text);

    @Query(value = "SELECT q.* FROM question q JOIN sub_category s ON q.sub_category_id = s.id "
            + "WHERE s.category_id = :cid ORDER BY RAND() LIMIT :n", nativeQuery = true)
    List<Question> findRandomByCategory(@Param("cid") Long categoryId, @Param("n") int n);

    @Query(value = "SELECT * FROM question WHERE sub_category_id = :sid ORDER BY RAND() LIMIT :n",
            nativeQuery = true)
    List<Question> findRandomBySubCategory(@Param("sid") Long subCategoryId, @Param("n") int n);

    @Query("select q from Question q "
            + "where (:categoryId is null or q.subCategory.category.id = :categoryId) "
            + "and (:subCategoryId is null or q.subCategory.id = :subCategoryId) "
            + "and (:q = '' or lower(q.text) like lower(concat('%', :q, '%')))")
    Page<Question> search(@Param("categoryId") Long categoryId,
                          @Param("subCategoryId") Long subCategoryId,
                          @Param("q") String q, Pageable pageable);
}
