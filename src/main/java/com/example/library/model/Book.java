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
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_book_title_author", columnNames = {"title", "author_id"}))
public class Book {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String title;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @Column(nullable = false)
    private int numberOfPages;

    @CreationTimestamp
    private Instant createdAt;

    public Book(
            UUID id,
            String title,
            Category category,
            Author author,
            int numberOfPages
    ) {
        if (title == null || category == null || author == null) {
            throw new IllegalArgumentException();
        }

        this.id = id;
        this.title = title;
        this.category = category;
        this.author = author;
        this.numberOfPages = numberOfPages;
    }
}
