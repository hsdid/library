package com.example.library.controller;

import com.example.library.dto.CreateSubscriptionRequest;
import com.example.library.dto.SubscriptionResponse;
import com.example.library.security.UserPrincipal;
import com.example.library.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {
    private final SubscriptionService subscriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse subscribe(
            @AuthenticationPrincipal UserPrincipal user,
            @Valid @RequestBody CreateSubscriptionRequest request
    ) {
        return subscriptionService.subscribe(
                user.getId(),
                request.authorId(),
                request.categoryId()
        );
    }

    @DeleteMapping("/{subscriptionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsubscribe(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable UUID subscriptionId
    ) {
        subscriptionService.unsubscribe(user.getId(), subscriptionId);
    }

    @GetMapping
    public Page<SubscriptionResponse> getUserSubscriptions(
            @AuthenticationPrincipal UserPrincipal user,
            Pageable pageable
    ) {
        return subscriptionService.getUserSubscriptions(user.getId(), pageable);
    }
}
