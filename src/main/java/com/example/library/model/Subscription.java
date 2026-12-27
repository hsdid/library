package com.example.library.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@NoArgsConstructor
@Getter
public class Subscription {
    @Id
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private Author author;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @CreationTimestamp
    private Instant createdAt;


    public Subscription(
            UUID id,
            Author author,
            Category category,
            User user
    ) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        if (author == null && category == null) {
            throw new IllegalArgumentException("author or category required");
        }

        this.id = id;
        this.author = author;
        this.category = category;
        this.user = user;
    }
}
