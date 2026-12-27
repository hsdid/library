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
public class NewBookNotification {
    @Id
    private UUID id;
    @Column(nullable = false, unique = true)
    private UUID bookId;
    private UUID lastUserId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status;
    @CreationTimestamp
    private Instant createdAt;

    public NewBookNotification(UUID id, UUID bookId, NotificationStatus status) {
        this.id = id;
        this.lastUserId = null;
        this.bookId = bookId;
        this.status = status;
    }

    public void markAsDone() {
        this.status = NotificationStatus.DONE;
    }

    public void updateLastUserId(UUID userId) {
        this.lastUserId = userId;
    }
}
