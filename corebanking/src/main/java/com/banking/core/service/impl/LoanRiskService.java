package com.banking.core.service.impl;

import com.banking.core.entity.*;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.CustomerCreditProfileRepository;
import com.banking.core.repository.LoanRepository;
import com.banking.core.service.ILoanRiskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanRiskService implements ILoanRiskService {

    private final CustomerCreditProfileRepository creditProfileRepository;
    private final AccountRepository accountRepository;
    private final LoanRepository loanRepository;

    // Loan limits by type (in TND)
    private static final Map<LoanType, BigDecimal> MIN_AMOUNTS = new HashMap<>();
    private static final Map<LoanType, BigDecimal> MAX_AMOUNTS = new HashMap<>();
    private static final Map<LoanType, Integer> MAX_TENURE_MONTHS = new HashMap<>();

    static {
        // Consumer / Personal Loan
        MIN_AMOUNTS.put(LoanType.CONSUMER, new BigDecimal("1000"));
        MAX_AMOUNTS.put(LoanType.CONSUMER, new BigDecimal("50000"));
        MAX_TENURE_MONTHS.put(LoanType.CONSUMER, 60);

        // Auto Loan
        MIN_AMOUNTS.put(LoanType.AUTO, new BigDecimal("5000"));
        MAX_AMOUNTS.put(LoanType.AUTO, new BigDecimal("100000"));
        MAX_TENURE_MONTHS.put(LoanType.AUTO, 84);

        // Business / SME Loan
        MIN_AMOUNTS.put(LoanType.BUSINESS, new BigDecimal("10000"));
        MAX_AMOUNTS.put(LoanType.BUSINESS, new BigDecimal("200000"));
        MAX_TENURE_MONTHS.put(LoanType.BUSINESS, 120);

        // Mortgage / Housing Loan
        MIN_AMOUNTS.put(LoanType.MORTGAGE, new BigDecimal("50000"));
        MAX_AMOUNTS.put(LoanType.MORTGAGE, new BigDecimal("500000"));
        MAX_TENURE_MONTHS.put(LoanType.MORTGAGE, 300);

        // Construction / Real Estate Development
        MIN_AMOUNTS.put(LoanType.CONSTRUCTION, new BigDecimal("50000"));
        MAX_AMOUNTS.put(LoanType.CONSTRUCTION, new BigDecimal("500000"));
        MAX_TENURE_MONTHS.put(LoanType.CONSTRUCTION, 300);

        // Education / Student Loan
        MIN_AMOUNTS.put(LoanType.EDUCATION, new BigDecimal("2000"));
        MAX_AMOUNTS.put(LoanType.EDUCATION, new BigDecimal("30000"));
        MAX_TENURE_MONTHS.put(LoanType.EDUCATION, 120);

        // Debt Consolidation
        MIN_AMOUNTS.put(LoanType.DEBT_CONSOLIDATION, new BigDecimal("5000"));
        MAX_AMOUNTS.put(LoanType.DEBT_CONSOLIDATION, new BigDecimal("100000"));
        MAX_TENURE_MONTHS.put(LoanType.DEBT_CONSOLIDATION, 60);
    }

    @Override
    public int calculateCreditScore(Long customerId) {
        log.info("Calculating credit score for customer: {}", customerId);

        int score = 0;

        // Get customer's primary account
        List<Account> accounts = accountRepository.findByCustomerId(customerId);
        if (accounts.isEmpty()) {
            return 0;
        }

        Account primaryAccount = accounts.get(0);

        // 1. Account Age (0-25 points)
        if (primaryAccount.getCreatedAt() != null) {
            long monthsOld = ChronoUnit.MONTHS.between(primaryAccount.getCreatedAt(), OffsetDateTime.now());
            if (monthsOld >= 24)
                score += 25;
            else if (monthsOld >= 12)
                score += 20;
            else if (monthsOld >= 6)
                score += 15;
            else if (monthsOld >= 3)
                score += 10;
            else
                score += 5;
        }

        // 2. Average Balance (0-30 points)
        BigDecimal balance = primaryAccount.getBalance();
        if (balance.compareTo(new BigDecimal("10000")) >= 0)
            score += 30;
        else if (balance.compareTo(new BigDecimal("5000")) >= 0)
            score += 25;
        else if (balance.compareTo(new BigDecimal("2000")) >= 0)
            score += 20;
        else if (balance.compareTo(new BigDecimal("1000")) >= 0)
            score += 15;
        else if (balance.compareTo(new BigDecimal("500")) >= 0)
            score += 10;
        else
            score += 5;

        // 3. Account Status (0-20 points)
        if (primaryAccount.getStatus() == AccountStatus.ACTIVE) {
            score += 20;
        } else if (primaryAccount.getStatus() == AccountStatus.FROZEN) {
            score += 5;
        }

        // 4. Loan History (0-25 points)
        CustomerCreditProfile profile = creditProfileRepository.findByCustomerId(customerId).orElse(null);
        if (profile != null) {
            if (profile.getDefaultedLoans() == 0) {
                score += 25;
            } else if (profile.getDefaultedLoans() == 1) {
                score += 10;
            }
            // Deduct for multiple defaults
            score -= (profile.getDefaultedLoans() * 5);
        } else {
            score += 15; // New customer, neutral
        }

        // Ensure score is between 0-100
        score = Math.max(0, Math.min(100, score));

        log.info("Credit score for customer {}: {}", customerId, score);
        return score;
    }

    @Override
    public RiskLevel assessRisk(LoanApplication application) {
        int creditScore = application.getCreditScore() != null ? application.getCreditScore()
                : calculateCreditScore(application.getCustomerId());

        // High risk criteria
        if (creditScore < 60)
            return RiskLevel.HIGH;
        if (application.getRequestedAmount().compareTo(MAX_AMOUNTS.get(application.getLoanType())) > 0)
            return RiskLevel.HIGH;

        // Medium risk criteria
        if (creditScore < 75)
            return RiskLevel.MEDIUM;
        if (application.getTenure() > 120)
            return RiskLevel.MEDIUM;

        // Low risk
        return RiskLevel.LOW;
    }

    @Override
    public boolean checkEligibility(Long customerId, LoanType loanType, BigDecimal amount) {
        log.info("Checking eligibility for customer {} - Type: {}, Amount: {}", customerId, loanType, amount);

        // 1. Check credit score
        int creditScore = calculateCreditScore(customerId);
        if (creditScore < 60) {
            log.warn("Customer {} ineligible: Low credit score ({})", customerId, creditScore);
            return false;
        }

        // 2. Check amount limits
        BigDecimal minAmount = MIN_AMOUNTS.get(loanType);
        BigDecimal maxAmount = MAX_AMOUNTS.get(loanType);
        if (amount.compareTo(minAmount) < 0 || amount.compareTo(maxAmount) > 0) {
            log.warn("Customer {} ineligible: Amount {} outside limits ({}-{})", customerId, amount, minAmount,
                    maxAmount);
            return false;
        }

        // 3. Check account age (minimum 6 months)
        List<Account> accounts = accountRepository.findByCustomerId(customerId);
        if (accounts.isEmpty()) {
            log.warn("Customer {} ineligible: No accounts found", customerId);
            return false;
        }

        Account primaryAccount = accounts.get(0);
        long monthsOld = ChronoUnit.MONTHS.between(primaryAccount.getCreatedAt(), OffsetDateTime.now());
        if (monthsOld < 6) {
            log.warn("Customer {} ineligible: Account too new ({} months)", customerId, monthsOld);
            return false;
        }

        // 4. Check for active defaulted loans
        List<Loan> activeLoans = loanRepository.findActiveLoansByCustomerId(customerId);
        boolean hasDefaulted = activeLoans.stream().anyMatch(loan -> loan.getStatus() == LoanStatus.DEFAULTED);
        if (hasDefaulted) {
            log.warn("Customer {} ineligible: Has defaulted loans", customerId);
            return false;
        }

        log.info("Customer {} is eligible for loan", customerId);
        return true;
    }

    @Override
    public CustomerCreditProfile getCreditProfile(Long customerId) {
        return creditProfileRepository.findByCustomerId(customerId)
                .orElseGet(() -> createInitialProfile(customerId));
    }

    @Override
    @Transactional
    public void updateCreditProfile(Long customerId) {
        log.info("Updating credit profile for customer: {}", customerId);

        CustomerCreditProfile profile = getCreditProfile(customerId);
        List<Loan> allLoans = loanRepository.findByCustomerId(customerId);

        profile.setTotalLoans(allLoans.size());
        profile.setActiveLoans((int) allLoans.stream().filter(l -> l.getStatus() == LoanStatus.ACTIVE).count());
        profile.setDefaultedLoans((int) allLoans.stream().filter(l -> l.getStatus() == LoanStatus.DEFAULTED).count());

        BigDecimal totalBorrowed = allLoans.stream()
                .map(Loan::getPrincipalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        profile.setTotalBorrowed(totalBorrowed);

        BigDecimal currentDebt = allLoans.stream()
                .filter(l -> l.getStatus() == LoanStatus.ACTIVE)
                .map(Loan::getOutstandingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        profile.setCurrentDebt(currentDebt);

        profile.setTotalRepaid(totalBorrowed.subtract(currentDebt));

        int creditScore = calculateCreditScore(customerId);
        profile.setCreditScore(creditScore);

        if (creditScore >= 75)
            profile.setRiskLevel(RiskLevel.LOW);
        else if (creditScore >= 60)
            profile.setRiskLevel(RiskLevel.MEDIUM);
        else
            profile.setRiskLevel(RiskLevel.HIGH);

        creditProfileRepository.save(profile);
        log.info("Credit profile updated for customer {}: Score={}, Risk={}", customerId, creditScore,
                profile.getRiskLevel());
    }

    @Override
    public BigDecimal getMaxLoanAmount(Long customerId, LoanType loanType) {
        int creditScore = calculateCreditScore(customerId);
        BigDecimal baseMax = MAX_AMOUNTS.get(loanType);

        // Reduce max amount based on credit score
        if (creditScore < 60)
            return BigDecimal.ZERO;
        if (creditScore < 70)
            return baseMax.multiply(new BigDecimal("0.5"));
        if (creditScore < 80)
            return baseMax.multiply(new BigDecimal("0.75"));

        return baseMax;
    }

    private CustomerCreditProfile createInitialProfile(Long customerId) {
        log.info("Creating initial credit profile for customer: {}", customerId);

        CustomerCreditProfile profile = CustomerCreditProfile.builder()
                .customerId(customerId)
                .creditScore(calculateCreditScore(customerId))
                .riskLevel(RiskLevel.MEDIUM)
                .build();

        return creditProfileRepository.save(profile);
    }
}
