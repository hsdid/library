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
    private final static int BATCH_SIZE = 1000;
    private final DailyBookReportRepository dailyBookReportRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final KafkaTemplate<String, UserBookReportBatch> kafkaTemplate;

    public void run(DailyBookReport dailyBookReport) throws Exception {

        log.info("Starting report {} for period {} - {}",
                dailyBookReport.getId(), dailyBookReport.getPeriodStart(), dailyBookReport.getPeriodEnd());

        UUID lastUserId = null;
        int totalUsers = 0;

        while (true) {
            List<UUID> usersIds = subscriptionRepository.findUserIdsWithNewBooks(
                    dailyBookReport.getPeriodStart(),
                    dailyBookReport.getPeriodEnd(),
                    lastUserId,
                    BATCH_SIZE
            );

            if (usersIds.isEmpty()) {
                dailyBookReport.markAsDone();
                dailyBookReportRepository.save(dailyBookReport);
                log.info("Report {} finished, users queued: {}", dailyBookReport.getId(), totalUsers);
                return;
            }

            kafkaTemplate.send(
                    KafkaConfig.DAILY_BOOK_REPORT_TOPIC,
                    new UserBookReportBatch(
                            dailyBookReport.getPeriodStart(),
                            dailyBookReport.getPeriodEnd(),
                            usersIds
                    )).get(10, TimeUnit.SECONDS);

            lastUserId = usersIds.get(usersIds.size() - 1);
            totalUsers += usersIds.size();
            log.info("Report {}: batch of {} users sent to Kafka", dailyBookReport.getId(), usersIds.size());
        }
    }
}
