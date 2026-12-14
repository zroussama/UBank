package com.banking.core.controller;

import com.banking.core.dto.LoanApprovalDto;
import com.banking.core.entity.Loan;
import com.banking.core.entity.LoanApplication;
import com.banking.core.entity.LoanSchedule;
import com.banking.core.entity.LoanStatus;
import com.banking.core.repository.LoanRepository;
import com.banking.core.repository.LoanScheduleRepository;
import com.banking.core.security.IAuthenticatedUserResolver;
import com.banking.core.service.ILoanApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin/Officer loan management controller
 */
@RestController
@RequestMapping("/api/v1/admin/loans")
@RequiredArgsConstructor
@Slf4j
public class LoanAdminController {

    private final ILoanApplicationService applicationService;
    private final LoanRepository loanRepository;
    private final LoanScheduleRepository scheduleRepository;
    private final IAuthenticatedUserResolver authenticatedUserResolver;

    /**
     * Get all pending loan applications
     */
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'CREDIT_OFFICER')")
    public ResponseEntity<List<LoanApplication>> getPendingApplications() {
        log.info("Get pending applications request");

        List<LoanApplication> applications = applicationService.getPendingApplications();
        return ResponseEntity.ok(applications);
    }

    /**
     * Process loan application (approve/reject)
     */
    @PostMapping("/process/{applicationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CREDIT_OFFICER')")
    public ResponseEntity<LoanApplication> processApplication(
            @PathVariable Long applicationId,
            @RequestBody LoanApprovalDto approvalDto,
            Authentication authentication) {

        log.info("Process application request for: {}, by: {}", applicationId, authentication.getName());

        Long processedBy = authenticatedUserResolver.getCurrentUserId(authentication);

        approvalDto.setApplicationId(applicationId);
        LoanApplication application = applicationService.processApplication(approvalDto, processedBy);
        return ResponseEntity.ok(application);
    }

    /**
     * Get overdue loans
     */
    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'CREDIT_OFFICER')")
    public ResponseEntity<List<LoanSchedule>> getOverdueLoans() {
        log.info("Get overdue loans request");

        List<LoanSchedule> overdueInstallments = scheduleRepository.findOverdueInstallments(LocalDate.now());
        return ResponseEntity.ok(overdueInstallments);
    }

    /**
     * Get loan statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN', 'CREDIT_OFFICER')")
    public ResponseEntity<Map<String, Object>> getLoanStatistics() {
        log.info("Get loan statistics request");

        List<Loan> allLoans = loanRepository.findAll();
        List<Loan> activeLoans = loanRepository.findActiveLoans();

        BigDecimal totalDisbursed = allLoans.stream()
                .map(Loan::getPrincipalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalOutstanding = activeLoans.stream()
                .map(Loan::getOutstandingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long defaultedCount = allLoans.stream()
                .filter(loan -> loan.getStatus() == LoanStatus.DEFAULTED)
                .count();

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalLoans", allLoans.size());
        statistics.put("activeLoans", activeLoans.size());
        statistics.put("totalDisbursed", totalDisbursed);
        statistics.put("totalOutstanding", totalOutstanding);
        statistics.put("defaultedLoans", defaultedCount);
        statistics.put("pendingApplications", applicationService.getPendingApplications().size());

        return ResponseEntity.ok(statistics);
    }

    /**
     * Get risk report
     */
    @GetMapping("/risk-report")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getRiskReport() {
        log.info("Get risk report request");

        List<Loan> allLoans = loanRepository.findAll();

        long lowRisk = allLoans.stream().filter(l -> l.getRiskLevel() != null && l.getRiskLevel().name().equals("LOW"))
                .count();
        long mediumRisk = allLoans.stream()
                .filter(l -> l.getRiskLevel() != null && l.getRiskLevel().name().equals("MEDIUM")).count();
        long highRisk = allLoans.stream()
                .filter(l -> l.getRiskLevel() != null && l.getRiskLevel().name().equals("HIGH")).count();

        Map<String, Object> riskReport = new HashMap<>();
        riskReport.put("lowRiskLoans", lowRisk);
        riskReport.put("mediumRiskLoans", mediumRisk);
        riskReport.put("highRiskLoans", highRisk);
        riskReport.put("totalLoans", allLoans.size());

        return ResponseEntity.ok(riskReport);
    }
}
