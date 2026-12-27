package com.example.library.dto;

import com.example.library.model.Subscription;

import java.util.UUID;

public record SubscriptionResponse(UUID id, UUID userId, UUID authorId, UUID categoryId) {
    public static SubscriptionResponse from(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getUser().getId(),
                subscription.getAuthor() == null ? null : subscription.getAuthor().getId(),
                subscription.getCategory() == null ? null : subscription.getCategory().getId()
        );
    }
}
