package com.example.library.notification;

import com.example.library.config.KafkaConfig;
import com.example.library.mail.EmailVerificationProperties;
import com.example.library.repository.SubscriptionRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@AllArgsConstructor
public class DailyBookReportConsumer {
    private final JavaMailSender mailSender;
    private final EmailVerificationProperties properties;
    private final SubscriptionRepository subscriptionRepository;

    @KafkaListener(topics = KafkaConfig.DAILY_BOOK_REPORT_TOPIC, groupId = "daily-book-report", concurrency = "5")
    void listen(UserBookReportBatch batch) {
        log.info("Received batch of {} users", batch.userIds().size());

        List<UserBookRow> userBookRows = subscriptionRepository.findUserBookRows(batch.from(), batch.to(), batch.userIds());

        Map<String, List<UserBookRow>> booksByUser = userBookRows.stream()
                .collect(Collectors.groupingBy(
                        UserBookRow::email
                ));

        int sent = 0;
        int failed = 0;
        for (Map.Entry<String, List<UserBookRow>> userBooks : booksByUser.entrySet()) {
            try {
                mailSender.send(createMessage(userBooks.getKey(), userBooks.getValue()));
                sent++;
            } catch (Exception e) {
                failed++;
                log.error("Failed to send report to user {}", userBooks.getValue().get(0).userId(), e);
            }
        }

        log.info("Batch finished, emails sent: {}, failed: {}", sent, failed);
    }

    private SimpleMailMessage createMessage(String email, List<UserBookRow> userBooks) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(properties.from());
        message.setTo(email);
        message.setSubject("New Books Added");
        StringBuilder content = new StringBuilder();
        for (UserBookRow userBookRow : userBooks) {
            content.append("New book: ")
                    .append(userBookRow.title())
                    .append(" category: ")
                    .append(userBookRow.categoryName())
                    .append(" author: ")
                    .append(userBookRow.authorName());
        }

        message.setText(content.toString());
        return message;
    }
}
