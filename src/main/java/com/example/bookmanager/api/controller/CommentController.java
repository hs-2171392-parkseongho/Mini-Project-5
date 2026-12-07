package com.example.bookmanager.api.controller;

import com.example.bookmanager.api.dto.CommentResponse;
import com.example.bookmanager.api.service.CommentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@RestController
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/books/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(
            @PathVariable("id") Long bookId,
            Principal principal,
            @Valid @RequestBody CommentRequest request
    ) {
        return commentService.create(bookId, authenticatedEmail(principal), request.content());
    }

    // The team's JWT authentication must expose the verified user's email as the principal name.
    private String authenticatedEmail(Principal principal) {
        if (principal == null || !StringUtils.hasText(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        return principal.getName();
    }

    public record CommentRequest(
            @NotBlank(message = "댓글은 비워둘 수 없습니다.")
            @Size(max = 500, message = "댓글은 500자 이내여야 합니다.")
            String content
    ) {
    }
}
