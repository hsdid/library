package com.example.library.notification;

import java.util.List;
import java.util.UUID;

public record NewBookNotificationBatch(UUID bookId, List<UUID> userIds) {
}
