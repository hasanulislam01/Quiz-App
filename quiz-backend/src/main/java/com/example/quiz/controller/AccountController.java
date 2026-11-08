package com.example.quiz.controller;

import com.example.quiz.dto.MessageResponse;
import com.example.quiz.dto.*;
import com.example.quiz.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService service;

    @PostMapping("/verify-email")
    public MessageResponse verifyEmail(@Valid @RequestBody TokenRequest r) {
        service.verifyEmail(r.token());
        return new MessageResponse("Your email address has been verified. You can now log in.");
    }

    @PostMapping("/resend-verification")
    public MessageResponse resend(@Valid @RequestBody EmailRequest r) {
        service.resendVerification(r.email());
        return new MessageResponse("If this account exists and is not verified yet, we have sent a new link.");
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgot(@Valid @RequestBody EmailRequest r) {
        service.forgotPassword(r.email());
        return new MessageResponse("If an account with this email exists, we have sent a password reset link.");
    }

    @PostMapping("/reset-password")
    public MessageResponse reset(@Valid @RequestBody ResetPasswordRequest r) {
        service.resetPassword(r.token(), r.newPassword());
        return new MessageResponse("Your password has been changed. You can now log in.");
    }
}
