package com.example.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor
public class Author {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String name;
    @CreationTimestamp
    private Instant createdAt;

    public Author(UUID id, String name) {
        this.id = id;
        this.name = name;
    }
}
