package com.example.library.notification;

import com.example.library.config.KafkaConfig;
import com.example.library.model.Book;
import com.example.library.model.NewBookNotification;
import com.example.library.model.NotificationStatus;
import com.example.library.repository.BookRepository;
import com.example.library.repository.NewBookNotificationRepository;
import com.example.library.repository.SubscriptionRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@AllArgsConstructor
public class NewBookNotificationProducer {
    private final NewBookNotificationRepository notificationRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final BookRepository bookRepository;
    private final KafkaTemplate<String, NewBookNotificationBatch> kafkaTemplate;

    @Transactional(rollbackFor = Exception.class)
    public boolean produceNextBatch() throws Exception {
        NewBookNotification notification = notificationRepository.findFirstByStatusOrderByCreatedAt(NotificationStatus.PENDING)
                .orElse(null);
        if (notification == null) {
            return false;
        }

        log.info("Produce notifications for bookId:" + notification.getBookId());

        Book book = bookRepository.findById(notification.getBookId()).orElseThrow();

        List<UUID> usersIds = subscriptionRepository.findUsersIdsThatSubscribeAuthorOrCategory(
                book.getAuthor().getId(),
                book.getCategory().getId(),
                notification.getLastUserId(),
                1000
        );

        if (usersIds.isEmpty()) {
            notification.markAsDone();
            return false;
        }

        kafkaTemplate.send(
                KafkaConfig.NEW_BOOK_NOTIFICATION_TOPIC,
                new NewBookNotificationBatch(
                        notification.getBookId(),
                        usersIds
                )).get(10, TimeUnit.SECONDS);
        notification.updateLastUserId(usersIds.get(usersIds.size() - 1));

        return true;
    }


}
