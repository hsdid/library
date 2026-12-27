package com.example.library.notification;

import com.example.library.config.KafkaConfig;
import com.example.library.mail.EmailVerificationProperties;
import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import com.example.library.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@AllArgsConstructor
public class NewBookNotificationConsumer {
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final EmailVerificationProperties properties;
    private final BookRepository bookRepository;

    @KafkaListener(topics = KafkaConfig.NEW_BOOK_NOTIFICATION_TOPIC, groupId = "new-book-notification", concurrency = "5")
    void listen(NewBookNotificationBatch batch) {
        List<String> emails = userRepository.findEmailsByIds(batch.userIds());
        Book book = bookRepository.findById(batch.bookId()).orElseThrow();

        for (String email : emails) {
            try {
                mailSender.send(createMessage(email, book));
            } catch (MailException e) {
                log.error("Email does not send bookId" + book.getId() + " " + e);
            }

        }
    }

    private SimpleMailMessage createMessage(String email, Book book) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(properties.from());
        message.setTo(email);
        message.setSubject("New Book Added");
        message.setText(
                "New book: " + book.getTitle() + " category: " + book.getCategory().getName() + " author: " + book.getAuthor().getName()
        );

        return message;
    }
}
