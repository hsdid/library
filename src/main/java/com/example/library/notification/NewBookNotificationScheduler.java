package com.example.library.notification;

import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class NewBookNotificationScheduler {
    private final NewBookNotificationProducer notificationProducer;

    @Scheduled(fixedDelay = 5000)
    public void run() throws Exception {
        while (notificationProducer.produceNextBatch()) {}
    }
}
