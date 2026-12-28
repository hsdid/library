package com.example.library.notification;

import java.util.UUID;

public record UserBookRow(
        UUID userId,
        String email,
        UUID bookId,
        String title,
        String authorName,
        String categoryName
) {
}
