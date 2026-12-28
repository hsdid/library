package com.example.library.notification;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserBookReportBatch(Instant from, Instant to, List<UUID> userIds) {
}
