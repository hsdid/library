package com.example.library.dto;

import com.example.library.model.Book;

import java.time.Instant;
import java.util.UUID;

public record BookResponse(
        UUID id,
        String title,
        AuthorResponse author,
        CategoryResponse category,
        int numberOfPages,
        Instant createdAt
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
            book.getId(),
            book.getTitle(),
            AuthorResponse.from(book.getAuthor()),
            CategoryResponse.from(book.getCategory()),
            book.getNumberOfPages(),
            book.getCreatedAt()
        );
    }
}
