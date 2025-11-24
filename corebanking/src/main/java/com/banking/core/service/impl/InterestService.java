package com.banking.core.service.impl;

import com.banking.core.dto.InterestSimulationDto;
import com.banking.core.entity.*;
import com.banking.core.repository.InterestScheduleRepository;
import com.banking.core.repository.SavingsAccountRepository;
import com.banking.core.repository.SavingsTransactionRepository;
import com.banking.core.service.IInterestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InterestService implements IInterestService {

    private final SavingsAccountRepository savingsAccountRepository;
    private final SavingsTransactionRepository savingsTransactionRepository;
    private final InterestScheduleRepository interestScheduleRepository;

    @Override
    public BigDecimal calculateMonthlyInterest(Long accountId) {
        SavingsAccount account = savingsAccountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Monthly compound interest: balance * (rate/12/100)
        BigDecimal monthlyRate = account.getInterestRate()
                .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);

        BigDecimal interest = account.getBalance()
                .multiply(monthlyRate)
                .setScale(2, RoundingMode.HALF_UP);

        return interest;
    }

    @Override
    @Transactional
    public void postInterest(Long accountId) {
        log.info("Posting interest for account: {}", accountId);

        SavingsAccount account = savingsAccountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (!account.getActive()) {
            log.warn("Account {} is not active, skipping interest posting", accountId);
            return;
        }

        // Check minimum balance
        if (account.getBalance().compareTo(account.getMinimumBalance()) < 0) {
            log.warn("Account {} below minimum balance, no interest posted", accountId);
            return;
        }

        BigDecimal interest = calculateMonthlyInterest(accountId);

        // Credit interest to account
        account.setBalance(account.getBalance().add(interest));
        savingsAccountRepository.save(account);

        // Record transaction
        String reference = generateTransactionReference();
        SavingsTransaction transaction = SavingsTransaction.builder()
                .savingsAccountId(accountId)
                .transactionType(SavingsTransactionType.INTEREST)
                .amount(interest)
                .balanceAfter(account.getBalance())
                .transactionDate(OffsetDateTime.now())
                .reference(reference)
                .notes("Monthly interest posted")
                .build();

        savingsTransactionRepository.save(transaction);

        // Create interest schedule record
        LocalDate now = LocalDate.now();
        InterestSchedule schedule = InterestSchedule.builder()
                .savingsAccountId(accountId)
                .periodStart(now.minusMonths(1))
                .periodEnd(now)
                .interestAccrued(interest)
                .posted(true)
                .postedDate(OffsetDateTime.now())
                .build();

        interestScheduleRepository.save(schedule);

        log.info("Interest posted for account {}: {}", accountId, interest);
    }

    @Override
    public InterestSimulationDto simulateInterest(Long accountId, int months) {
        log.info("Simulating interest for account: {}, months: {}", accountId, months);

        SavingsAccount account = savingsAccountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        BigDecimal currentBalance = account.getBalance();
        BigDecimal totalInterest = BigDecimal.ZERO;
        List<InterestSimulationDto.MonthlyInterest> breakdown = new ArrayList<>();

        BigDecimal monthlyRate = account.getInterestRate()
                .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);

        BigDecimal runningBalance = currentBalance;

        for (int i = 1; i <= months; i++) {
            BigDecimal monthlyInterest = runningBalance
                    .multiply(monthlyRate)
                    .setScale(2, RoundingMode.HALF_UP);

            totalInterest = totalInterest.add(monthlyInterest);
            BigDecimal endingBalance = runningBalance.add(monthlyInterest);

            breakdown.add(InterestSimulationDto.MonthlyInterest.builder()
                    .month(i)
                    .startingBalance(runningBalance)
                    .interestEarned(monthlyInterest)
                    .endingBalance(endingBalance)
                    .build());

            runningBalance = endingBalance;
        }

        return InterestSimulationDto.builder()
                .savingsAccountId(accountId)
                .months(months)
                .currentBalance(currentBalance)
                .interestRate(account.getInterestRate())
                .totalInterestEarned(totalInterest)
                .finalBalance(runningBalance)
                .monthlyBreakdown(breakdown)
                .build();
    }

    @Override
    @Transactional
    public void adjustInterestRate(Long accountId, BigDecimal newRate) {
        log.info("Adjusting interest rate for account: {}, new rate: {}", accountId, newRate);

        SavingsAccount account = savingsAccountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setInterestRate(newRate);
        savingsAccountRepository.save(account);

        log.info("Interest rate adjusted for account {}", accountId);
    }

    @Override
    @Transactional
    public void postInterestToAllAccounts() {
        log.info("Starting monthly interest posting for all active accounts");

        List<SavingsAccount> activeAccounts = savingsAccountRepository.findActiveAccounts();
        int successCount = 0;
        int failCount = 0;

        for (SavingsAccount account : activeAccounts) {
            try {
                postInterest(account.getId());
                successCount++;
            } catch (Exception e) {
                log.error("Failed to post interest for account {}: {}", account.getId(), e.getMessage());
                failCount++;
            }
        }

        log.info("Monthly interest posting complete. Success: {}, Failed: {}", successCount, failCount);
    }

    private String generateTransactionReference() {
        int year = OffsetDateTime.now().getYear();
        long count = savingsTransactionRepository.count() + 1;
        return String.format("INT-%d-%08d", year, count);
    }
}
