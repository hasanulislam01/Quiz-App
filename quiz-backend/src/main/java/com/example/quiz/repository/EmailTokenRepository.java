package com.example.quiz.repository;

import com.example.quiz.entity.EmailToken;
import com.example.quiz.entity.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface EmailTokenRepository extends JpaRepository<EmailToken, Long> {
    Optional<EmailToken> findByTokenHashAndType(String tokenHash, TokenType type);

    @Modifying
    @Query("delete from EmailToken t where t.user.id = :userId and t.type = :type")
    void deleteByUserAndType(@Param("userId") Long userId, @Param("type") TokenType type);

    boolean existsByUserIdAndTypeAndCreatedAtAfter(Long userId, TokenType type, Instant after);
}