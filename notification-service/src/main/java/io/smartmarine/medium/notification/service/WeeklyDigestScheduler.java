package io.smartmarine.medium.notification.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WeeklyDigestScheduler {

    /**
     * Runs every Monday at 09:00 UTC. In a real system, would query subscribers and queue
     * personalized email events. Here we just log so the cron wiring is visible.
     */
    @Scheduled(cron = "0 0 9 * * MON", zone = "UTC")
    public void sendWeeklyDigest() {
        log.info("Weekly digest job tick — would enqueue per-user digest emails here");
    }
}
