package com.slimup.scheduler;

import com.slimup.service.RewardService;
import com.slimup.service.SettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementScheduler {

    private final SettlementService settlementService;
    private final RewardService rewardService;

    /**
     * Process settlements daily at 00:05
     */
    @Scheduled(cron = "0 5 0 * * *")
    public void processSettlements() {
        log.info("Running daily settlement...");
        try {
            settlementService.processSettlements();
        } catch (Exception e) {
            log.error("Settlement scheduler error", e);
        }
    }

    /**
     * Distribute rewards on the 1st of each month at 10:00
     */
    @Scheduled(cron = "0 0 10 1 * *")
    public void distributeRewards() {
        log.info("Running monthly reward distribution...");
        try {
            rewardService.distributeRewards();
        } catch (Exception e) {
            log.error("Reward distribution error", e);
        }
    }
}
