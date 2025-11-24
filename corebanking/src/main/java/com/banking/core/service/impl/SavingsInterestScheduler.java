package com.banking.core.service.impl;

import com.banking.core.service.IInterestService;
import com.banking.core.service.ISavingsInterestScheduler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SavingsInterestScheduler implements ISavingsInterestScheduler {

    private final IInterestService interestService;

    /**
     * Runs at 00:00:00 on the 1st day of every month.
     * Cron expression: second, minute, hour, day of month, month, day of week
     */
    @Override
    @Scheduled(cron = "0 0 0 1 * ?")
    public void scheduleMonthlyInterestPosting() {
        log.info("Starting scheduled monthly interest posting task");
        try {
            interestService.postInterestToAllAccounts();
            log.info("Scheduled monthly interest posting task completed successfully");
        } catch (Exception e) {
            log.error("Error during scheduled monthly interest posting task", e);
        }
    }
}
