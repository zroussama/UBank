package com.banking.core.service;

import com.banking.core.entity.InterestType;
import com.banking.core.entity.Loan;
import com.banking.core.entity.LoanSchedule;

import java.math.BigDecimal;
import java.util.List;

public interface ILoanCalculationService {

    /**
     * Calculate monthly installment using reducing balance method
     */
    BigDecimal calculateMonthlyInstallment(BigDecimal principal, BigDecimal annualRate, int tenureMonths);

    /**
     * Generate complete amortization schedule
     */
    List<LoanSchedule> generateAmortizationSchedule(Loan loan);

    /**
     * Calculate interest for a period
     */
    BigDecimal calculateInterest(BigDecimal principal, BigDecimal annualRate, int days, InterestType interestType);

    /**
     * Calculate total interest over loan tenure
     */
    BigDecimal calculateTotalInterest(BigDecimal principal, BigDecimal annualRate, int tenureMonths,
            InterestType interestType);

    /**
     * Calculate early closure amount (outstanding principal + accrued interest +
     * penalty)
     */
    BigDecimal calculateEarlyClosureAmount(Loan loan);

    /**
     * Recalculate schedule after prepayment
     */
    List<LoanSchedule> recalculateSchedule(Loan loan, BigDecimal prepaymentAmount);
}
