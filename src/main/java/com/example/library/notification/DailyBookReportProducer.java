package com.example.library.notification;

import com.example.library.config.KafkaConfig;
import com.example.library.model.DailyBookReport;
import com.example.library.repository.DailyBookReportRepository;
import com.example.library.repository.SubscriptionRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@AllArgsConstructor
public class DailyBookReportProducer {
    private final DailyBookReportRepository dailyBookReportRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final KafkaTemplate<String, UserBookReportBatch> kafkaTemplate;

    public void run(DailyBookReport dailyBookReport) throws Exception {

        log.info("Starting raport from:" + dailyBookReport.getPeriodStart() + " to: " + dailyBookReport.getPeriodEnd());

        UUID lastUserId = null;

        while (true) {
            List<UUID> usersIds = subscriptionRepository.findUserIdsWithNewBooks(
                    dailyBookReport.getPeriodStart(),
                    dailyBookReport.getPeriodEnd(),
                    lastUserId,
                    1000
            );

            if (usersIds.isEmpty()) {
                dailyBookReport.markAsDone();
                dailyBookReportRepository.save(dailyBookReport);
                return;
            }

            kafkaTemplate.send(
                    KafkaConfig.NEW_BOOK_NOTIFICATION_TOPIC,
                    new UserBookReportBatch(
                            dailyBookReport.getPeriodStart(),
                            dailyBookReport.getPeriodEnd(),
                            usersIds
                    )).get(10, TimeUnit.SECONDS);

            lastUserId = usersIds.get(usersIds.size() - 1);
        }
    }
}
