package com.banking.core.service;

import com.banking.core.entity.Account;

import java.math.BigDecimal;

public interface IBusinessRuleService {

    /**
     * Validate if account can perform transactions
     */
    void validateAccountStatus(Account account);

    /**
     * Validate transfer amount against limits
     */
    void validateTransferAmount(BigDecimal amount);

    /**
     * Validate daily transfer limit
     */
    void validateDailyLimit(Account account, BigDecimal amount);

    /**
     * Validate sufficient balance including minimum balance requirement
     */
    void validateSufficientBalance(Account account, BigDecimal amount);

    /**
     * Get total transfers for account today
     */
    BigDecimal getTodayTransferTotal(Account account);
}
