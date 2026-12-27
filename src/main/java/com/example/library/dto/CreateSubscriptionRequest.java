package com.example.library.dto;

import jakarta.validation.constraints.AssertTrue;

import java.util.UUID;

public record CreateSubscriptionRequest( UUID authorId, UUID categoryId) {
    @AssertTrue(message = "authorId or categoryId is required")
    public boolean isAuthorOrCategoryPresent() {
        return authorId != null || categoryId != null;
    }
}
