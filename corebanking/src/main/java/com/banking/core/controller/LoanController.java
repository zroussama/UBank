package com.banking.core.controller;

import com.banking.core.dto.LoanApplicationDto;
import com.banking.core.dto.LoanRepaymentDto;
import com.banking.core.entity.Loan;
import com.banking.core.entity.LoanApplication;
import com.banking.core.entity.LoanSchedule;
import com.banking.core.security.IAuthenticatedUserResolver;
import com.banking.core.service.ILoanApplicationService;
import com.banking.core.service.ILoanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Customer-facing loan controller
 */
@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
@Slf4j
public class LoanController {

    private final ILoanService loanService;
    private final ILoanApplicationService applicationService;
    private final IAuthenticatedUserResolver authenticatedUserResolver;

    /**
     * Apply for a new loan
     */
    @PostMapping("/apply")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<LoanApplication> applyForLoan(
            @RequestBody LoanApplicationDto applicationDto,
            Authentication authentication) {

        log.info("Loan application request from user: {}", authentication.getName());

        Long customerId = authenticatedUserResolver.getCurrentCustomerId(authentication);

        LoanApplication application = applicationService.submitApplication(customerId, applicationDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(application);
    }

    /**
     * Get all loans for authenticated customer
     */
    @GetMapping("/my-loans")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<Loan>> getMyLoans(Authentication authentication) {
        log.info("Get loans request from user: {}", authentication.getName());

        Long customerId = authenticatedUserResolver.getCurrentCustomerId(authentication);
        List<Loan> loans = loanService.getCustomerLoans(customerId);
        return ResponseEntity.ok(loans);
    }

    /**
     * Get active loans for authenticated customer
     */
    @GetMapping("/my-loans/active")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<Loan>> getMyActiveLoans(Authentication authentication) {
        log.info("Get active loans request from user: {}", authentication.getName());

        Long customerId = authenticatedUserResolver.getCurrentCustomerId(authentication);
        List<Loan> loans = loanService.getActiveLoans(customerId);
        return ResponseEntity.ok(loans);
    }

    /**
     * Get loan details by ID
     */
    @GetMapping("/{loanId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Loan> getLoanById(@PathVariable Long loanId) {
        log.info("Get loan details request for loan: {}", loanId);

        Loan loan = loanService.getLoanById(loanId);
        return ResponseEntity.ok(loan);
    }

    /**
     * Get loan by loan number
     */
    @GetMapping("/number/{loanNumber}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Loan> getLoanByNumber(@PathVariable String loanNumber) {
        log.info("Get loan details request for loan number: {}", loanNumber);

        Loan loan = loanService.getLoanByNumber(loanNumber);
        return ResponseEntity.ok(loan);
    }

    /**
     * Get amortization schedule for a loan
     */
    @GetMapping("/{loanId}/schedule")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<LoanSchedule>> getLoanSchedule(@PathVariable Long loanId) {
        log.info("Get loan schedule request for loan: {}", loanId);

        List<LoanSchedule> schedule = loanService.getLoanSchedule(loanId);
        return ResponseEntity.ok(schedule);
    }

    /**
     * Make a loan repayment
     */
    @PostMapping("/{loanId}/repay")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Loan> makeRepayment(
            @PathVariable Long loanId,
            @RequestBody LoanRepaymentDto repaymentDto) {

        log.info("Repayment request for loan: {}, amount: {}", loanId, repaymentDto.getAmount());

        repaymentDto.setLoanId(loanId);
        Loan loan = loanService.makeRepayment(repaymentDto);
        return ResponseEntity.ok(loan);
    }

    /**
     * Calculate early closure amount
     */
    @GetMapping("/{loanId}/early-closure-amount")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<BigDecimal> getEarlyClosureAmount(@PathVariable Long loanId) {
        log.info("Early closure amount request for loan: {}", loanId);

        BigDecimal amount = loanService.calculateEarlyClosureAmount(loanId);
        return ResponseEntity.ok(amount);
    }

    /**
     * Close loan early
     */
    @PostMapping("/{loanId}/close")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Loan> closeLoan(@PathVariable Long loanId) {
        log.info("Early closure request for loan: {}", loanId);

        Loan loan = loanService.closeLoan(loanId);
        return ResponseEntity.ok(loan);
    }

    /**
     * Get all applications for authenticated customer
     */
    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<LoanApplication>> getMyApplications(Authentication authentication) {
        log.info("Get applications request from user: {}", authentication.getName());

        Long customerId = authenticatedUserResolver.getCurrentCustomerId(authentication);
        List<LoanApplication> applications = applicationService.getCustomerApplications(customerId);
        return ResponseEntity.ok(applications);
    }

    /**
     * Get application status
     */
    @GetMapping("/applications/{applicationId}/status")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> getApplicationStatus(@PathVariable Long applicationId) {
        log.info("Get application status request for: {}", applicationId);

        String status = applicationService.getApplicationStatus(applicationId);
        return ResponseEntity.ok(status);
    }

    /**
     * Get application details
     */
    @GetMapping("/applications/{applicationId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<LoanApplication> getApplicationById(@PathVariable Long applicationId) {
        log.info("Get application details request for: {}", applicationId);

        LoanApplication application = applicationService.getApplicationById(applicationId);
        return ResponseEntity.ok(application);
    }
}
