package com.banking.core.entity;

/**
 * Savings account types with different interest rates and rules
 */
public enum SavingsAccountType {
    SAVINGS, // Standard savings, 2-5% annual, withdraw anytime
    FIXED_TERM, // Fixed deposit, 4-8% annual, locked for tenure
    CHILDREN, // Minors account, 3-4% annual, guardian withdrawal
    PREMIUM, // High balance, 5-6% annual, requires 50K+ TND
    MULTI_CURRENCY // USD/EUR deposits, country-dependent rates
}
