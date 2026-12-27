package com.example.library.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    public static final String NEW_BOOK_NOTIFICATION_TOPIC = "new-book-notification-topic";

    @Bean
    NewTopic newBookNotificationTopic() {
        return TopicBuilder.name(NEW_BOOK_NOTIFICATION_TOPIC).partitions(6).replicas(1).build();
    }

}
