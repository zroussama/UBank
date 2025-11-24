package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.AccountStatus;
import com.banking.core.entity.Transaction;
import com.banking.core.service.ICredibilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CredibilityService implements ICredibilityService {

    private static final int THRESHOLD_SCORE = 80;
    private static final BigDecimal MIN_AVERAGE_BALANCE = new BigDecimal("500.00");

    @Override
    public int calculateScore(Account account) {
        int score = 0;

        // Account age: > 6 months = +20 points
        if (isAccountOlderThan6Months(account)) {
            score += 20;
        }

        // Average balance: >= 500 TND = +30 points
        if (hasGoodAverageBalance(account)) {
            score += 30;
        }

        // No overdrafts in last 6 months = +25 points
        if (noOverdraftLast6Months(account)) {
            score += 25;
        }

        // Account status ACTIVE = +25 points
        if (account.getStatus() == AccountStatus.ACTIVE) {
            score += 25;
        }

        log.info("Calculated credibility score for account {}: {}", account.getIban(), score);
        return score;
    }

    @Override
    public boolean isEligible(Account account) {
        return calculateScore(account) >= THRESHOLD_SCORE;
    }

    @Override
    public Map<String, Integer> getScoreBreakdown(Account account) {
        Map<String, Integer> breakdown = new HashMap<>();

        breakdown.put("accountAge", isAccountOlderThan6Months(account) ? 20 : 0);
        breakdown.put("averageBalance", hasGoodAverageBalance(account) ? 30 : 0);
        breakdown.put("noOverdrafts", noOverdraftLast6Months(account) ? 25 : 0);
        breakdown.put("accountStatus", account.getStatus() == AccountStatus.ACTIVE ? 25 : 0);

        return breakdown;
    }

    private boolean isAccountOlderThan6Months(Account account) {
        if (account.getCreatedAt() == null) {
            return false;
        }
        OffsetDateTime sixMonthsAgo = OffsetDateTime.now().minusMonths(6);
        return account.getCreatedAt().isBefore(sixMonthsAgo);
    }

    private boolean hasGoodAverageBalance(Account account) {
        // Simple check: current balance >= 500 TND
        // In production, calculate actual average from transaction history
        return account.getBalance().compareTo(MIN_AVERAGE_BALANCE) >= 0;
    }

    private boolean noOverdraftLast6Months(Account account) {
        if (account.getTransactions() == null || account.getTransactions().isEmpty()) {
            return true;
        }

        OffsetDateTime sixMonthsAgo = OffsetDateTime.now().minusMonths(6);

        // Check if any transaction in last 6 months resulted in negative balance
        // This is simplified - in production, track balance snapshots
        for (Transaction transaction : account.getTransactions()) {
            if (transaction.getTransactionDate() != null &&
                    transaction.getTransactionDate().isAfter(sixMonthsAgo)) {
                // In real system, check if balance went negative after this transaction
                // For now, assume no overdrafts if balance is positive
            }
        }

        return account.getBalance().compareTo(BigDecimal.ZERO) >= 0;
    }
}
