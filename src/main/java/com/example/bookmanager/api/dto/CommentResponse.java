package com.example.bookmanager.api.dto;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        String content,
        Writer writer,
        LocalDateTime createdAt
) {
    public record Writer(Long id, String nickname) {
    }
}
