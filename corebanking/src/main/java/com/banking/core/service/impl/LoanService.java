package com.banking.core.service.impl;

import com.banking.core.dto.LoanApplicationDto;
import com.banking.core.dto.LoanRepaymentDto;
import com.banking.core.entity.*;
import com.banking.core.repository.*;
import com.banking.core.service.ILoanCalculationService;
import com.banking.core.service.ILoanRiskService;
import com.banking.core.service.ILoanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanService implements ILoanService {

    private final LoanRepository loanRepository;
    private final LoanScheduleRepository scheduleRepository;
    private final LoanTransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final ILoanCalculationService calculationService;
    private final ILoanRiskService riskService;

    @Override
    @Transactional
    public Loan applyForLoan(Long customerId, LoanApplicationDto applicationDto) {
        // This method is handled by LoanApplicationService
        throw new UnsupportedOperationException("Use LoanApplicationService.submitApplication instead");
    }

    @Override
    public Loan getLoanById(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));
    }

    @Override
    public Loan getLoanByNumber(String loanNumber) {
        return loanRepository.findByLoanNumber(loanNumber)
                .orElseThrow(() -> new RuntimeException("Loan not found: " + loanNumber));
    }

    @Override
    public List<Loan> getCustomerLoans(Long customerId) {
        return loanRepository.findByCustomerId(customerId);
    }

    @Override
    public List<Loan> getActiveLoans(Long customerId) {
        return loanRepository.findActiveLoansByCustomerId(customerId);
    }

    @Override
    @Transactional
    public Loan makeRepayment(LoanRepaymentDto repaymentDto) {
        log.info("Processing repayment for loan: {}", repaymentDto.getLoanId());

        Loan loan = getLoanById(repaymentDto.getLoanId());

        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new RuntimeException("Loan is not active");
        }

        // Get pending installments
        List<LoanSchedule> pendingInstallments = scheduleRepository.findPendingInstallmentsByLoanId(loan.getId());
        if (pendingInstallments.isEmpty()) {
            throw new RuntimeException("No pending installments");
        }

        BigDecimal remainingAmount = repaymentDto.getAmount();
        BigDecimal totalPrincipalPaid = BigDecimal.ZERO;
        BigDecimal totalInterestPaid = BigDecimal.ZERO;

        // Apply payment to installments
        for (LoanSchedule installment : pendingInstallments) {
            if (remainingAmount.compareTo(BigDecimal.ZERO) <= 0)
                break;

            BigDecimal installmentDue = installment.getTotalDue().subtract(installment.getTotalPaid());

            if (remainingAmount.compareTo(installmentDue) >= 0) {
                // Full payment
                BigDecimal principalPaid = installment.getPrincipalDue().subtract(installment.getPrincipalPaid());
                BigDecimal interestPaid = installment.getInterestDue().subtract(installment.getInterestPaid());

                installment.setPrincipalPaid(installment.getPrincipalDue());
                installment.setInterestPaid(installment.getInterestDue());
                installment.setTotalPaid(installment.getTotalDue());
                installment.setStatus(InstallmentStatus.PAID);
                installment.setPaidDate(OffsetDateTime.now());

                totalPrincipalPaid = totalPrincipalPaid.add(principalPaid);
                totalInterestPaid = totalInterestPaid.add(interestPaid);
                remainingAmount = remainingAmount.subtract(installmentDue);
            } else {
                // Partial payment
                BigDecimal interestPortion = remainingAmount.multiply(installment.getInterestDue())
                        .divide(installment.getTotalDue(), 2, java.math.RoundingMode.HALF_UP);
                BigDecimal principalPortion = remainingAmount.subtract(interestPortion);

                installment.setPrincipalPaid(installment.getPrincipalPaid().add(principalPortion));
                installment.setInterestPaid(installment.getInterestPaid().add(interestPortion));
                installment.setTotalPaid(installment.getTotalPaid().add(remainingAmount));
                installment.setStatus(InstallmentStatus.PARTIAL);

                totalPrincipalPaid = totalPrincipalPaid.add(principalPortion);
                totalInterestPaid = totalInterestPaid.add(interestPortion);
                remainingAmount = BigDecimal.ZERO;
            }

            scheduleRepository.save(installment);
        }

        // Update loan
        loan.setOutstandingBalance(loan.getOutstandingBalance().subtract(totalPrincipalPaid));
        loan.setLastPaymentDate(OffsetDateTime.now());

        // Check if loan is fully paid
        if (loan.getOutstandingBalance().compareTo(BigDecimal.ZERO) <= 0) {
            loan.setStatus(LoanStatus.CLOSED);
            log.info("Loan {} fully repaid and closed", loan.getLoanNumber());
        }

        loan = loanRepository.save(loan);

        // Record transaction
        String reference = generateTransactionReference();
        LoanTransaction transaction = LoanTransaction.builder()
                .loanId(loan.getId())
                .transactionType(LoanTransactionType.PAYMENT)
                .amount(repaymentDto.getAmount())
                .principalPaid(totalPrincipalPaid)
                .interestPaid(totalInterestPaid)
                .balanceAfter(loan.getOutstandingBalance())
                .transactionDate(OffsetDateTime.now())
                .reference(reference)
                .notes(repaymentDto.getNotes())
                .build();

        transactionRepository.save(transaction);

        // Update credit profile
        riskService.updateCreditProfile(loan.getCustomerId());

        log.info("Repayment processed: {} - Principal: {}, Interest: {}", reference, totalPrincipalPaid,
                totalInterestPaid);
        return loan;
    }

    @Override
    @Transactional
    public Loan closeLoan(Long loanId) {
        log.info("Closing loan early: {}", loanId);

        Loan loan = getLoanById(loanId);

        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new RuntimeException("Loan is not active");
        }

        BigDecimal closureAmount = calculationService.calculateEarlyClosureAmount(loan);

        // Deduct from account
        Account account = accountRepository.findById(loan.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getBalance().compareTo(closureAmount) < 0) {
            throw new RuntimeException("Insufficient balance for early closure");
        }

        account.setBalance(account.getBalance().subtract(closureAmount));
        accountRepository.save(account);

        // Update loan
        loan.setOutstandingBalance(BigDecimal.ZERO);
        loan.setStatus(LoanStatus.CLOSED);
        loan.setLastPaymentDate(OffsetDateTime.now());
        loan = loanRepository.save(loan);

        // Record transaction
        String reference = generateTransactionReference();
        LoanTransaction transaction = LoanTransaction.builder()
                .loanId(loan.getId())
                .transactionType(LoanTransactionType.PREPAYMENT)
                .amount(closureAmount)
                .principalPaid(loan.getPrincipalAmount())
                .balanceAfter(BigDecimal.ZERO)
                .transactionDate(OffsetDateTime.now())
                .reference(reference)
                .notes("Early loan closure")
                .build();

        transactionRepository.save(transaction);

        // Update all pending installments to PAID
        List<LoanSchedule> pendingInstallments = scheduleRepository.findPendingInstallmentsByLoanId(loanId);
        pendingInstallments.forEach(installment -> {
            installment.setStatus(InstallmentStatus.PAID);
            installment.setPaidDate(OffsetDateTime.now());
        });
        scheduleRepository.saveAll(pendingInstallments);

        // Update credit profile
        riskService.updateCreditProfile(loan.getCustomerId());

        log.info("Loan {} closed early. Closure amount: {}", loan.getLoanNumber(), closureAmount);
        return loan;
    }

    @Override
    public List<LoanSchedule> getLoanSchedule(Long loanId) {
        return scheduleRepository.findByLoanIdOrderByInstallmentNumber(loanId);
    }

    @Override
    public BigDecimal calculateEarlyClosureAmount(Long loanId) {
        Loan loan = getLoanById(loanId);
        return calculationService.calculateEarlyClosureAmount(loan);
    }

    private String generateTransactionReference() {
        int year = OffsetDateTime.now().getYear();
        long count = transactionRepository.count() + 1;
        return String.format("LTX-%d-%08d", year, count);
    }
}
