package com.banking.core.service;

import com.banking.core.dto.InterestSimulationDto;

import java.math.BigDecimal;

public interface IInterestService {

    /**
     * Calculate monthly interest for an account
     */
    BigDecimal calculateMonthlyInterest(Long accountId);

    /**
     * Post interest to account (credit the amount)
     */
    void postInterest(Long accountId);

    /**
     * Simulate interest earnings for future months
     */
    InterestSimulationDto simulateInterest(Long accountId, int months);

    /**
     * Adjust interest rate for an account
     */
    void adjustInterestRate(Long accountId, BigDecimal newRate);

    /**
     * Post interest to all active accounts (monthly batch)
     */
    void postInterestToAllAccounts();
}
