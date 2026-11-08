package com.example.quiz.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class EmailService {
    private final ObjectProvider<JavaMailSender> mailSender;
    private final boolean enabled;
    private final String from;
    private final String frontendUrl;

    public EmailService(ObjectProvider<JavaMailSender> mailSender,
                        @Value("${app.mail.enabled:false}") boolean enabled,
                        @Value("${app.mail.from:no-reply@localhost}") String from,
                        @Value("${app.frontend-url:http://localhost:4200}") String frontendUrl) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.from = from;
        this.frontendUrl = frontendUrl;
    }

    @Async
    public void sendVerification(String to, String name, String token) {
        String link = frontendUrl + "/verify-email?token=" + token;
        send(to, "Verify your email address",
                "Hello " + name + ",\n\n"
                        + "Welcome to Job Preparation Helper. Please confirm your email address by opening "
                        + "this link (valid for 24 hours):\n\n" + link + "\n\n"
                        + "If you did not create this account, you can ignore this email.");
    }

    @Async
    public void sendPasswordReset(String to, String name, String token) {
        String link = frontendUrl + "/reset-password?token=" + token;
        send(to, "Reset your password",
                "Hello " + name + ",\n\n"
                        + "We received a request to reset your password. Open this link to choose a new one "
                        + "(valid for 1 hour):\n\n" + link + "\n\n"
                        + "If you did not ask for this, you can ignore this email. Your password will not change.");
    }

    private void send(String to, String subject, String body) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (!enabled || sender == null) {
            // development mode: print the message instead of sending it
            log.info("Email is disabled. Message to {}:\nSubject: {}\n{}", to, subject, body);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            sender.send(message);
        } catch (Exception e) {
            log.error("Could not send an email to {}", to, e);
        }
    }
}
