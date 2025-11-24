package com.banking.core.service;

import com.banking.core.entity.CustomerCreditProfile;
import com.banking.core.entity.LoanApplication;
import com.banking.core.entity.LoanType;
import com.banking.core.entity.RiskLevel;

import java.math.BigDecimal;

public interface ILoanRiskService {

    /**
     * Calculate internal credit score for a customer (0-100)
     */
    int calculateCreditScore(Long customerId);

    /**
     * Assess risk level for a loan application
     */
    RiskLevel assessRisk(LoanApplication application);

    /**
     * Check if customer is eligible for a loan
     */
    boolean checkEligibility(Long customerId, LoanType loanType, BigDecimal amount);

    /**
     * Get or create customer credit profile
     */
    CustomerCreditProfile getCreditProfile(Long customerId);

    /**
     * Update customer credit profile after loan activity
     */
    void updateCreditProfile(Long customerId);

    /**
     * Get maximum loan amount for customer based on risk
     */
    BigDecimal getMaxLoanAmount(Long customerId, LoanType loanType);
}
