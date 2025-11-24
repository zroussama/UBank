package com.banking.core.entity;

/**
 * Comprehensive loan types for world-class banking system
 */
public enum LoanType {
    CONSUMER, // Personal consumption (travel, electronics, weddings) - Unsecured
    AUTO, // Vehicle purchase - Secured with vehicle
    BUSINESS, // Working capital, expansion, equipment - May require collateral
    MORTGAGE, // Home purchase - Secured with property
    CONSTRUCTION, // Real estate development - Secured with property
    EDUCATION, // Student loans - Usually with co-signer
    DEBT_CONSOLIDATION // Consolidate multiple debts - Unsecured
}
