package com.example.quiz.controller;

import com.example.quiz.dto.FeedbackPublicResponse;
import com.example.quiz.dto.FeedbackRequest;
import com.example.quiz.dto.FeedbackResponse;
import com.example.quiz.dto.MessageResponse;
import com.example.quiz.entity.Feedback;
import com.example.quiz.entity.User;
import com.example.quiz.exception.ApiException;
import com.example.quiz.repository.FeedbackRepository;
import com.example.quiz.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class FeedbackController {
    private final FeedbackRepository feedbackRepo;
    private final UserRepository userRepo;

    @PostMapping("/api/feedback")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse submit(@Valid @RequestBody FeedbackRequest r, Authentication auth) {
        User user = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        Feedback f = new Feedback();
        f.setUser(user);
        f.setRating(r.rating());
        f.setMessage(r.message().trim());
        f.setCreatedAt(Instant.now());
        feedbackRepo.save(f);
        return new MessageResponse("Thank you for your feedback");
    }

    @GetMapping("/api/admin/feedback")
    @Transactional(readOnly = true)
    public List<FeedbackResponse> list() {
        return feedbackRepo.findAllByOrderByCreatedAtDesc().stream()
                .map(f -> new FeedbackResponse(f.getId(), f.getUser().getName(), f.getUser().getEmail(),
                        f.getRating(), f.getMessage(), f.getCreatedAt()))
                .toList();
    }

    @DeleteMapping("/api/admin/feedback/{id}")
    public void delete(@PathVariable Long id) {
        if (!feedbackRepo.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Feedback not found");
        }
        feedbackRepo.deleteById(id);
    }

    @GetMapping("/api/publicFeedback")
    @Transactional(readOnly = true)
    public List<FeedbackPublicResponse> publicList() {
        System.out.println("Get All public feedback");
        return feedbackRepo.findAllByOrderByCreatedAtDesc().stream()
                .map(f -> new FeedbackPublicResponse(f.getUser().getName(), f.getRating(), f.getMessage(), f.getCreatedAt()))
                .toList();
    }
}
