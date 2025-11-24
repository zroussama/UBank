package com.banking.core.config;

import java.math.BigDecimal;

public final class BusinessRuleConstants {

    private BusinessRuleConstants() {
        // Utility class
    }

    // Transfer Limits
    public static final BigDecimal MIN_TRANSFER_AMOUNT = new BigDecimal("1.00");
    public static final BigDecimal MAX_SINGLE_TRANSFER = new BigDecimal("10000.00");
    public static final BigDecimal MAX_DAILY_TRANSFER = new BigDecimal("50000.00");

    // Account Limits
    public static final BigDecimal MINIMUM_BALANCE = new BigDecimal("100.00");
    public static final BigDecimal DEFAULT_DAILY_LIMIT = new BigDecimal("50000.00");

    // Transaction Limits
    public static final int MAX_DAILY_TRANSACTIONS = 100;

    // Error Messages
    public static final String ERR_ACCOUNT_FROZEN = "Account is frozen and cannot perform transactions";
    public static final String ERR_ACCOUNT_CLOSED = "Account is closed";
    public static final String ERR_INSUFFICIENT_BALANCE = "Insufficient balance";
    public static final String ERR_BELOW_MINIMUM_BALANCE = "Transaction would result in balance below minimum required";
    public static final String ERR_TRANSFER_TOO_SMALL = "Transfer amount is below minimum";
    public static final String ERR_TRANSFER_TOO_LARGE = "Transfer amount exceeds maximum single transfer limit";
    public static final String ERR_DAILY_LIMIT_EXCEEDED = "Daily transfer limit exceeded";
    public static final String ERR_MAX_TRANSACTIONS_EXCEEDED = "Maximum daily transactions exceeded";
}
