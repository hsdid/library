package com.example.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@NoArgsConstructor
@Getter

public class Category {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true)
    private String name;

    @CreationTimestamp
    private Instant createdAt;

    public Category(UUID id, String name) {
        this.id = id;
        this.name = name;
    }
}
