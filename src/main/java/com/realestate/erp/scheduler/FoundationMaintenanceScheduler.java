package com.realestate.erp.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Placeholder scheduled jobs for platform housekeeping.
 * Business modules will register domain-specific schedulers.
 */
@Slf4j
@Component
public class FoundationMaintenanceScheduler {

    @Scheduled(cron = "0 0 2 * * *", zone = "UTC")
    public void runNightlyMaintenance() {
        log.debug("Foundation nightly maintenance tick (no-op placeholder)");
    }
}
