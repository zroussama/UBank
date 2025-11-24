package com.banking.core.service;

import com.banking.core.entity.Account;

import java.util.Map;

public interface ICredibilityService {

    /**
     * Calculate credibility score for an account
     * 
     * @param account the account to score
     * @return credibility score (0-100)
     */
    int calculateScore(Account account);

    /**
     * Check if account is eligible for cheque book
     * 
     * @param account the account to check
     * @return true if eligible (score >= 80)
     */
    boolean isEligible(Account account);

    /**
     * Get detailed score breakdown
     * 
     * @param account the account to analyze
     * @return map of scoring factors and their points
     */
    Map<String, Integer> getScoreBreakdown(Account account);
}
