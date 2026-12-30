package com.example.library.service;

import com.example.library.dto.SubscriptionResponse;
import com.example.library.exception.*;
import com.example.library.model.Author;
import com.example.library.model.Category;
import com.example.library.model.Subscription;
import com.example.library.model.User;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.CategoryRepository;
import com.example.library.repository.SubscriptionRepository;
import com.example.library.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@AllArgsConstructor
@Service
public class SubscriptionService {
    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final SubscriptionRepository subscriptionRepository;

    @Transactional
    public SubscriptionResponse subscribe(UUID userId, UUID authorId, UUID categoryId) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> new UserNotFoundException("User not found")
        );

        Author author = authorId == null ? null : authorRepository.findById(authorId).orElseThrow(
                () -> new AuthorNotFoundException("Author not found")
        );

        Category category = categoryId == null ? null : categoryRepository.findById(categoryId).orElseThrow(
                () -> new CategoryNotFoundException("Category not found")
        );

        if (subscriptionRepository.exists(userId, authorId, categoryId)) {
            throw new SubscriptionAlreadyExistsException("Subscription already exists");
        }

        Subscription subscription = new Subscription(UUID.randomUUID(), author, category, user);
        try {
            subscriptionRepository.saveAndFlush(subscription);
        } catch (DataIntegrityViolationException e) {
            throw new SubscriptionAlreadyExistsException("Subscription already exists");
        }

        log.info("User {} subscribed, subscription {} (author {}, category {})",
                userId, subscription.getId(), authorId, categoryId);

        return new SubscriptionResponse(subscription.getId(), userId, authorId, categoryId);
    }

    @Transactional
    public void unsubscribe(UUID userId, UUID subscriptionId) {
        if (subscriptionRepository.deleteByIdAndUserId(subscriptionId, userId) == 0) {
            throw new SubscriptionNotFoundException("Subscription not found");
        }

        log.info("User {} cancelled subscription {}", userId, subscriptionId);
    }

    @Transactional(readOnly = true)
    public Page<SubscriptionResponse> getUserSubscriptions(UUID userId, Pageable pageable) {
        return subscriptionRepository.findByUserId(userId, pageable).map(SubscriptionResponse::from);
    }
}
