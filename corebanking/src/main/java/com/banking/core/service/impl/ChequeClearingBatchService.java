package com.banking.core.service.impl;

// import com.banking.core.entity.ChequeStatus;
import com.banking.core.entity.ChequeTransaction;
import com.banking.core.service.IChequeTransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Simulates COBOL/JCL batch clearing process
 * In real banking: runs nightly via mainframe batch jobs
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChequeClearingBatchService {

    private final IChequeTransactionService chequeTransactionService;

    /**
     * Simulates nightly batch clearing
     * In production: triggered by JCL job scheduler
     * Cron: Run at 2 AM every day
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void processPendingCheques() {
        log.info("=== BATCH CLEARING STARTED ===");
        log.info("Simulating COBOL/JCL batch job: CHQCLR01");

        // In real system: reads from VSAM/DB2 files
        // Here: query pending cheques from database
        List<ChequeTransaction> pendingCheques = getPendingCheques();

        log.info("Found {} pending cheques to process", pendingCheques.size());

        int accepted = 0;
        int bounced = 0;
        int rejected = 0;

        for (ChequeTransaction cheque : pendingCheques) {
            try {
                log.info("Processing cheque: {}", cheque.getProcessingReference());

                // Simulate COBOL logic: CHECK-BALANCE, MOVE 'ACCEPTED'/'REJECTED'
                ChequeTransaction processed = chequeTransactionService.processCheque(
                        cheque.getProcessingReference());

                switch (processed.getStatus()) {
                    case ACCEPTED -> accepted++;
                    case BOUNCED -> bounced++;
                    case REJECTED -> rejected++;
                    default -> {
                    }
                }

            } catch (Exception e) {
                log.error("Error processing cheque {}: {}",
                        cheque.getProcessingReference(), e.getMessage());
                rejected++;
            }
        }

        log.info("=== BATCH CLEARING COMPLETED ===");
        log.info("Accepted: {}, Bounced: {}, Rejected: {}", accepted, bounced, rejected);
        log.info("Total processed: {}", accepted + bounced + rejected);
    }

    /**
     * Manual trigger for testing
     */
    public void runManualClearing() {
        log.info("Manual batch clearing triggered");
        processPendingCheques();
    }

    private List<ChequeTransaction> getPendingCheques() {
        // In real system: COBOL reads PENDING-CHEQUES file
        // Here: query from repository
        return List.of(); // Will be implemented via repository
    }
}
