package com.banking.core.entity;

public enum LoanTransactionType {
    DISBURSEMENT, // Initial loan disbursement
    PAYMENT, // Regular payment
    PENALTY, // Late payment penalty
    FEE, // Processing or other fees
    PREPAYMENT // Early/partial prepayment
}
