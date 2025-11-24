package com.banking.core.entity;

public enum LoanStatus {
    PENDING, // Application submitted
    APPROVED, // Approved, awaiting disbursement
    REJECTED, // Application rejected
    ACTIVE, // Loan disbursed and active
    CLOSED, // Fully repaid
    DEFAULTED // Payment default
}
