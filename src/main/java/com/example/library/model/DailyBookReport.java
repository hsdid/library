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
public class DailyBookReport {
    @Id
    private UUID id;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus status;
    @Column(nullable = false)
    private Instant periodStart;
    @Column(nullable = false, unique = true)
    private Instant periodEnd;
    @CreationTimestamp
    private Instant createdAt;

    public DailyBookReport(UUID id, ReportStatus status, Instant periodStart, Instant periodEnd) {
        this.id = id;
        this.status = status;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
    }

    public void markAsDone() {
        this.status = ReportStatus.DONE;
    }
}
