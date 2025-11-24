package com.banking.core.service;

import com.banking.core.dto.SavingsAccountDto;
import com.banking.core.entity.SavingsAccount;
import com.banking.core.entity.SavingsTransaction;

import java.math.BigDecimal;
import java.util.List;

public interface ISavingsService {

    /**
     * Create a new savings account
     */
    SavingsAccount createSavingsAccount(Long customerId, SavingsAccountDto accountDto);

    /**
     * Deposit funds into savings account
     */
    SavingsAccount deposit(Long accountId, BigDecimal amount, String notes);

    /**
     * Withdraw funds from savings account
     */
    SavingsAccount withdraw(Long accountId, BigDecimal amount, String notes);

    /**
     * Get account details
     */
    SavingsAccount getAccountDetails(Long accountId);

    /**
     * Get transaction history
     */
    List<SavingsTransaction> getTransactionHistory(Long accountId);

    /**
     * Close savings account
     */
    void closeAccount(Long accountId);

    /**
     * Get customer's savings accounts
     */
    List<SavingsAccount> getCustomerAccounts(Long customerId);
}
