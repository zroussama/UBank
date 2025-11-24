package com.banking.core.service.impl;

import com.banking.core.dto.SavingsAccountDto;
import com.banking.core.entity.*;
import com.banking.core.repository.SavingsAccountRepository;
import com.banking.core.repository.SavingsTransactionRepository;
import com.banking.core.service.ISavingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SavingsService implements ISavingsService {

    private final SavingsAccountRepository savingsAccountRepository;
    private final SavingsTransactionRepository savingsTransactionRepository;

    // Interest rates by account type
    private static final Map<SavingsAccountType, BigDecimal> INTEREST_RATES = new HashMap<>();

    static {
        INTEREST_RATES.put(SavingsAccountType.SAVINGS, new BigDecimal("3.5")); // 2-5%
        INTEREST_RATES.put(SavingsAccountType.FIXED_TERM, new BigDecimal("6.0")); // 4-8%
        INTEREST_RATES.put(SavingsAccountType.CHILDREN, new BigDecimal("3.5")); // 3-4%
        INTEREST_RATES.put(SavingsAccountType.PREMIUM, new BigDecimal("5.5")); // 5-6%
        INTEREST_RATES.put(SavingsAccountType.MULTI_CURRENCY, new BigDecimal("4.0")); // Country-dependent
    }

    @Override
    @Transactional
    public SavingsAccount createSavingsAccount(Long customerId, SavingsAccountDto accountDto) {
        log.info("Creating savings account for customer: {}, type: {}", customerId, accountDto.getAccountType());

        // Validate premium account minimum
        if (accountDto.getAccountType() == SavingsAccountType.PREMIUM) {
            if (accountDto.getInitialDeposit().compareTo(new BigDecimal("50000")) < 0) {
                throw new RuntimeException("Premium account requires minimum 50,000 TND");
            }
        }

        // Generate account number
        String accountNumber = generateAccountNumber();

        // Get interest rate
        BigDecimal interestRate = INTEREST_RATES.get(accountDto.getAccountType());

        // Calculate maturity date for fixed term
        LocalDate maturityDate = null;
        if (accountDto.getAccountType() == SavingsAccountType.FIXED_TERM && accountDto.getTenureMonths() != null) {
            maturityDate = LocalDate.now().plusMonths(accountDto.getTenureMonths());
        }

        SavingsAccount account = SavingsAccount.builder()
                .customerId(customerId)
                .accountNumber(accountNumber)
                .balance(accountDto.getInitialDeposit())
                .interestRate(interestRate)
                .accountType(accountDto.getAccountType())
                .currency(accountDto.getCurrency() != null ? accountDto.getCurrency() : "TND")
                .maturityDate(maturityDate)
                .active(true)
                .build();

        account = savingsAccountRepository.save(account);

        // Record initial deposit transaction
        if (accountDto.getInitialDeposit().compareTo(BigDecimal.ZERO) > 0) {
            recordTransaction(account.getId(), SavingsTransactionType.DEPOSIT,
                    accountDto.getInitialDeposit(), account.getBalance(), "Initial deposit");
        }

        log.info("Savings account created: {}", accountNumber);
        return account;
    }

    @Override
    @Transactional
    public SavingsAccount deposit(Long accountId, BigDecimal amount, String notes) {
        log.info("Deposit request for account: {}, amount: {}", accountId, amount);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Deposit amount must be positive");
        }

        SavingsAccount account = getAccountDetails(accountId);

        if (!account.getActive()) {
            throw new RuntimeException("Account is not active");
        }

        account.setBalance(account.getBalance().add(amount));
        account = savingsAccountRepository.save(account);

        recordTransaction(accountId, SavingsTransactionType.DEPOSIT, amount, account.getBalance(), notes);

        log.info("Deposit successful: {}", accountId);
        return account;
    }

    @Override
    @Transactional
    public SavingsAccount withdraw(Long accountId, BigDecimal amount, String notes) {
        log.info("Withdrawal request for account: {}, amount: {}", accountId, amount);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Withdrawal amount must be positive");
        }

        SavingsAccount account = getAccountDetails(accountId);

        if (!account.getActive()) {
            throw new RuntimeException("Account is not active");
        }
        // Check for fixed term early withdrawal
        if (account.getAccountType() == SavingsAccountType.FIXED_TERM) {
            if (account.getMaturityDate() != null && LocalDate.now().isBefore(account.getMaturityDate())) {
                // Apply penalty (1% of withdrawal amount)
                BigDecimal penalty = amount.multiply(new BigDecimal("0.01"));

                // Deduct penalty from balance
                account.setBalance(account.getBalance().subtract(penalty));

                recordTransaction(accountId, SavingsTransactionType.PENALTY, penalty, account.getBalance(),
                        "Early withdrawal penalty");
                log.warn("Early withdrawal penalty applied: {}", penalty);
            }
        }

        // Check minimum balance
        BigDecimal newBalance = account.getBalance().subtract(amount);
        if (newBalance.compareTo(account.getMinimumBalance()) < 0) {
            throw new RuntimeException("Withdrawal would violate minimum balance requirement");
        }

        account.setBalance(newBalance);
        account = savingsAccountRepository.save(account);

        recordTransaction(accountId, SavingsTransactionType.WITHDRAWAL, amount, account.getBalance(), notes);

        log.info("Withdrawal successful: {}", accountId);
        return account;
    }

    @Override
    public SavingsAccount getAccountDetails(Long accountId) {
        return savingsAccountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Savings account not found"));
    }

    @Override
    public List<SavingsTransaction> getTransactionHistory(Long accountId) {
        return savingsTransactionRepository.findBySavingsAccountIdOrderByTransactionDateDesc(accountId);
    }

    @Override
    @Transactional
    public void closeAccount(Long accountId) {
        log.info("Closing savings account: {}", accountId);

        SavingsAccount account = getAccountDetails(accountId);
        account.setActive(false);
        savingsAccountRepository.save(account);

        log.info("Savings account closed: {}", accountId);
    }

    @Override
    public List<SavingsAccount> getCustomerAccounts(Long customerId) {
        return savingsAccountRepository.findByCustomerId(customerId);
    }

    private void recordTransaction(Long accountId, SavingsTransactionType type, BigDecimal amount,
            BigDecimal balanceAfter, String notes) {
        String reference = generateTransactionReference();

        SavingsTransaction transaction = SavingsTransaction.builder()
                .savingsAccountId(accountId)
                .transactionType(type)
                .amount(amount)
                .balanceAfter(balanceAfter)
                .transactionDate(OffsetDateTime.now())
                .reference(reference)
                .notes(notes)
                .build();

        savingsTransactionRepository.save(transaction);
    }

    private String generateAccountNumber() {
        int year = OffsetDateTime.now().getYear();
        long count = savingsAccountRepository.count() + 1;
        return String.format("SAV-%d-%06d", year, count);
    }

    private String generateTransactionReference() {
        int year = OffsetDateTime.now().getYear();
        long count = savingsTransactionRepository.count() + 1;
        return String.format("STX-%d-%08d", year, count);
    }
}