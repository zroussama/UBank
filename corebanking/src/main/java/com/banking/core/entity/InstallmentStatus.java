package com.banking.core.entity;

public enum InstallmentStatus {
    PENDING, // Not yet due
    PAID, // Fully paid
    OVERDUE, // Past due date
    PARTIAL // Partially paid
}
