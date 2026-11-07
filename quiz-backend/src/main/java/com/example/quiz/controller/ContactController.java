package com.example.quiz.controller;

import com.example.quiz.dto.ContactRequest;
import com.example.quiz.dto.ContactResponse;
import com.example.quiz.dto.MessageResponse;
import com.example.quiz.entity.ContactMessage;
import com.example.quiz.exception.ApiException;
import com.example.quiz.repository.ContactMessageRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ContactController {
    private final ContactMessageRepository repo;

    @PostMapping("/api/contact")                       // public: no login needed
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse submit(@Valid @RequestBody ContactRequest r) {
        ContactMessage m = new ContactMessage();
        m.setName(r.name().trim());
        m.setEmail(r.email().trim());
        m.setSubject(r.subject().trim());
        m.setMessage(r.message().trim());
        m.setCreatedAt(Instant.now());
        repo.save(m);
        return new MessageResponse("Thank you. We have received your message.");
    }

    @GetMapping("/api/admin/contact")
    public List<ContactResponse> list() {
        return repo.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @PutMapping("/api/admin/contact/{id}/read")
    public ContactResponse markRead(@PathVariable Long id) {
        ContactMessage m = repo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Message not found"));
        m.setHandled(true);
        return toResponse(repo.save(m));
    }

    @DeleteMapping("/api/admin/contact/{id}")
    public void delete(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Message not found");
        }
        repo.deleteById(id);
    }

    private ContactResponse toResponse(ContactMessage m) {
        return new ContactResponse(m.getId(), m.getName(), m.getEmail(), m.getSubject(),
                m.getMessage(), m.getCreatedAt(), m.isHandled());
    }
}
