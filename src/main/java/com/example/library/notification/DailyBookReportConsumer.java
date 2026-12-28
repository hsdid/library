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

    @KafkaListener(topics = KafkaConfig.NEW_BOOK_NOTIFICATION_TOPIC, groupId = "new-book-notification", concurrency = "5")
    void listen(UserBookReportBatch batch) {

        List<UserBookRow> userBookRows = subscriptionRepository.findUserBookRows(batch.from(), batch.to(), batch.userIds());

        Map<String, List<UserBookRow>> booksByUser = userBookRows.stream()
                .collect(Collectors.groupingBy(
                        UserBookRow::email
                ));


        for (Map.Entry<String, List<UserBookRow>> userBooks : booksByUser.entrySet()) {
            try {
                mailSender.send(createMessage(userBooks.getKey(), userBooks.getValue()));
            } catch (Exception e) {
                log.error("Email does not send raport for" + userBooks.getKey() + " " + e);
            }

        }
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
