package com.example.library.notification;

import com.example.library.model.DailyBookReport;
import com.example.library.model.ReportStatus;
import com.example.library.repository.DailyBookReportRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class DailyBookReportScheduler {
    private static final String ZONE = "Europe/Warsaw";
    private final DailyBookReportProducer dailyBookReportProducer;
    private final DailyBookReportRepository dailyBookReportRepository;

    @Scheduled(cron = "0 5 0 * * *")
    public void run() throws Exception {
        ZoneId zone = ZoneId.of(ZONE);
        LocalDate yesterday = LocalDate.now().minusDays(1);
        Instant startDate = yesterday.atStartOfDay().atZone(zone).toInstant();
        Instant finishDate = LocalDate.now().atStartOfDay().atZone(zone).toInstant();

        DailyBookReport report;
        try {
            report = dailyBookReportRepository.save(
                    new DailyBookReport(
                            UUID.randomUUID(),
                            ReportStatus.PENDING,
                            startDate,
                            finishDate
                    )
            );
        } catch (DataIntegrityViolationException e) {
            log.info("Report for {} already exists, skipping", yesterday);
            return;
        }

        dailyBookReportProducer.run(report);
    }
}
