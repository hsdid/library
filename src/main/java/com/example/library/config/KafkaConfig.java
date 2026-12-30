package com.example.library.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    public static final String DAILY_BOOK_REPORT_TOPIC = "daily-book-report-topic";

    @Bean
    NewTopic newBookNotificationTopic() {
        return TopicBuilder.name(DAILY_BOOK_REPORT_TOPIC).partitions(6).replicas(1).build();
    }

}
