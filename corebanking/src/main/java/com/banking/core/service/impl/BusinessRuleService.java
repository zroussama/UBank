package com.banking.core.service.impl;

import com.banking.core.config.BusinessRuleConstants;
import com.banking.core.entity.Account;
import com.banking.core.entity.AccountStatus;
import com.banking.core.entity.Transaction;
import com.banking.core.entity.TransactionType;
import com.banking.core.service.IBusinessRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
// import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class BusinessRuleService implements IBusinessRuleService {

    @Override
    public void validateAccountStatus(Account account) {
        if (account.getStatus() == AccountStatus.FROZEN) {
            throw new RuntimeException(BusinessRuleConstants.ERR_ACCOUNT_FROZEN);
        }
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new RuntimeException(BusinessRuleConstants.ERR_ACCOUNT_CLOSED);
        }
    }

    @Override
    public void validateTransferAmount(BigDecimal amount) {
        if (amount.compareTo(BusinessRuleConstants.MIN_TRANSFER_AMOUNT) < 0) {
            throw new RuntimeException(BusinessRuleConstants.ERR_TRANSFER_TOO_SMALL);
        }
        if (amount.compareTo(BusinessRuleConstants.MAX_SINGLE_TRANSFER) > 0) {
            throw new RuntimeException(BusinessRuleConstants.ERR_TRANSFER_TOO_LARGE);
        }
    }

    @Override
    public void validateDailyLimit(Account account, BigDecimal amount) {
        BigDecimal todayTotal = getTodayTransferTotal(account);
        BigDecimal newTotal = todayTotal.add(amount);

        BigDecimal dailyLimit = account.getDailyLimit() != null ? account.getDailyLimit()
                : BusinessRuleConstants.DEFAULT_DAILY_LIMIT;

        if (newTotal.compareTo(dailyLimit) > 0) {
            throw new RuntimeException(BusinessRuleConstants.ERR_DAILY_LIMIT_EXCEEDED);
        }
    }

    @Override
    public void validateSufficientBalance(Account account, BigDecimal amount) {
        BigDecimal minimumBalance = account.getMinimumBalance() != null ? account.getMinimumBalance()
                : BusinessRuleConstants.MINIMUM_BALANCE;

        BigDecimal balanceAfterTransaction = account.getBalance().subtract(amount);

        if (balanceAfterTransaction.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException(BusinessRuleConstants.ERR_INSUFFICIENT_BALANCE);
        }

        if (balanceAfterTransaction.compareTo(minimumBalance) < 0) {
            throw new RuntimeException(BusinessRuleConstants.ERR_BELOW_MINIMUM_BALANCE);
        }
    }

    @Override
    public BigDecimal getTodayTransferTotal(Account account) {
        if (account.getTransactions() == null || account.getTransactions().isEmpty()) {
            return BigDecimal.ZERO;
        }

        LocalDate today = LocalDate.now();

        return account.getTransactions().stream()
                .filter(t -> t.getTransactionDate() != null)
                .filter(t -> t.getTransactionDate().toLocalDate().equals(today))
                .filter(t -> t.getType() == TransactionType.WITHDRAWAL ||
                        t.getType() == TransactionType.TRANSFER)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
