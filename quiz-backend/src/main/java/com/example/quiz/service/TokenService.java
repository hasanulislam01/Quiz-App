package com.example.quiz.service;

import com.example.quiz.entity.*;
import com.example.quiz.exception.ApiException;
import com.example.quiz.repository.EmailTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class TokenService {
    private final EmailTokenRepository repo;
    private final SecureRandom random = new SecureRandom();

    // creates a new token, replaces older ones of the same kind, and returns the raw token for the email link
    @Transactional
    public String create(User user, TokenType type, Duration lifetime) {
        repo.deleteByUserAndType(user.getId(), type);
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        EmailToken t = new EmailToken();
        t.setUser(user);
        t.setType(type);
        t.setTokenHash(hash(raw));
        t.setCreatedAt(Instant.now());
        t.setExpiresAt(Instant.now().plus(lifetime));
        repo.save(t);
        return raw;
    }

    // checks the token, marks it as used, and returns its user
    @Transactional
    public User consume(String raw, TokenType type) {
        EmailToken t = repo.findByTokenHashAndType(hash(raw.trim()), type)
                .orElseThrow(() -> invalid());
        if (t.isUsed() || t.getExpiresAt().isBefore(Instant.now())) {
            throw invalid();
        }
        t.setUsed(true);
        return t.getUser();
    }

    // true when a token was issued in the last minute (prevents email spam)
    @Transactional(readOnly = true)
    public boolean issuedRecently(User user, TokenType type) {
        return repo.existsByUserIdAndTypeAndCreatedAtAfter(user.getId(), type,
                Instant.now().minusSeconds(60));
    }

    private ApiException invalid() {
        return new ApiException(HttpStatus.BAD_REQUEST, "This link is invalid or has expired");
    }

    private static String hash(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
