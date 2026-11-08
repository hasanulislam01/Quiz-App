package com.example.quiz.service;

import com.example.quiz.entity.TokenType;
import com.example.quiz.entity.User;
import com.example.quiz.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class AccountService {
    private static final Duration VERIFY_LIFETIME = Duration.ofHours(24);
    private static final Duration RESET_LIFETIME = Duration.ofHours(1);

    private final UserRepository userRepo;
    private final TokenService tokens;
    private final EmailService email;
    private final PasswordEncoder encoder;

    @Transactional
    public void sendVerification(User user) {
        String raw = tokens.create(user, TokenType.VERIFY_EMAIL, VERIFY_LIFETIME);
        email.sendVerification(user.getEmail(), user.getName(), raw);
    }

    @Transactional
    public void verifyEmail(String token) {
        User user = tokens.consume(token, TokenType.VERIFY_EMAIL);
        user.setEmailVerified(true);
        userRepo.save(user);
    }

    @Transactional
    public void resendVerification(String address) {
        userRepo.findByEmail(address.trim().toLowerCase())
                .filter(u -> !u.isEmailVerified())
                .filter(u -> !tokens.issuedRecently(u, TokenType.VERIFY_EMAIL))
                .ifPresent(this::sendVerification);
    }

    @Transactional
    public void forgotPassword(String address) {
        userRepo.findByEmail(address.trim().toLowerCase())
                .filter(u -> !tokens.issuedRecently(u, TokenType.RESET_PASSWORD))
                .ifPresent(u -> {
                    String raw = tokens.create(u, TokenType.RESET_PASSWORD, RESET_LIFETIME);
                    email.sendPasswordReset(u.getEmail(), u.getName(), raw);
                });
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        User user = tokens.consume(token, TokenType.RESET_PASSWORD);
        user.setPassword(encoder.encode(newPassword));
        user.setEmailVerified(true);      // using the emailed link proves they own the address
        userRepo.save(user);
    }
}
