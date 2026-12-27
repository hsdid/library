package com.example.library.dto;

import com.example.library.model.Author;

import java.time.Instant;
import java.util.UUID;

public record AuthorResponse(UUID id, String name, Instant createdAt) {
    public static AuthorResponse from(Author author) {
        return new AuthorResponse(author.getId(), author.getName(), author.getCreatedAt());
    }
}
