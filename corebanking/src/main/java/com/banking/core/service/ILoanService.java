package com.banking.core.service;

import com.banking.core.dto.LoanApplicationDto;
import com.banking.core.dto.LoanRepaymentDto;
import com.banking.core.entity.Loan;
import com.banking.core.entity.LoanSchedule;

import java.math.BigDecimal;
import java.util.List;

public interface ILoanService {

    /**
     * Apply for a new loan
     */
    Loan applyForLoan(Long customerId, LoanApplicationDto applicationDto);

    /**
     * Get loan by ID
     */
    Loan getLoanById(Long loanId);

    /**
     * Get loan by loan number
     */
    Loan getLoanByNumber(String loanNumber);

    /**
     * Get all loans for a customer
     */
    List<Loan> getCustomerLoans(Long customerId);

    /**
     * Get active loans for a customer
     */
    List<Loan> getActiveLoans(Long customerId);

    /**
     * Make a loan repayment
     */
    Loan makeRepayment(LoanRepaymentDto repaymentDto);

    /**
     * Close loan early
     */
    Loan closeLoan(Long loanId);

    /**
     * Get loan amortization schedule
     */
    List<LoanSchedule> getLoanSchedule(Long loanId);

    /**
     * Calculate early closure amount
     */
    BigDecimal calculateEarlyClosureAmount(Long loanId);
}
