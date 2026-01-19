package com.slimup.scheduler;

import com.slimup.service.ReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final ReminderService reminderService;

    /**
     * Check for pending reminders every minute
     */
    @Scheduled(cron = "0 * * * * *")
    public void checkReminders() {
        log.debug("Running reminder check...");
        try {
            reminderService.processReminders();
        } catch (Exception e) {
            log.error("Reminder scheduler error", e);
        }
    }
}
