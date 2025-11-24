package com.banking.core.service.impl;

import com.banking.core.dto.LoanApplicationDto;
import com.banking.core.dto.LoanApprovalDto;
import com.banking.core.entity.*;
import com.banking.core.repository.LoanApplicationRepository;
import com.banking.core.repository.LoanRepository;
import com.banking.core.service.ILoanApplicationService;
import com.banking.core.service.ILoanCalculationService;
import com.banking.core.service.ILoanRiskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanApplicationService implements ILoanApplicationService {

    private final LoanApplicationRepository applicationRepository;
    private final LoanRepository loanRepository;
    private final ILoanRiskService riskService;
    private final ILoanCalculationService calculationService;

    @Override
    @Transactional
    public LoanApplication submitApplication(Long customerId, LoanApplicationDto applicationDto) {
        log.info("Submitting loan application for customer: {}", customerId);

        // Check eligibility
        boolean eligible = riskService.checkEligibility(customerId, applicationDto.getLoanType(),
                applicationDto.getRequestedAmount());
        if (!eligible) {
            throw new RuntimeException("Customer not eligible for this loan");
        }

        // Calculate credit score
        int creditScore = riskService.calculateCreditScore(customerId);

        // Generate application number
        String applicationNumber = generateApplicationNumber();

        LoanApplication application = LoanApplication.builder()
                .applicationNumber(applicationNumber)
                .customerId(customerId)
                .accountId(applicationDto.getAccountId())
                .loanType(applicationDto.getLoanType())
                .requestedAmount(applicationDto.getRequestedAmount())
                .tenure(applicationDto.getTenure())
                .purpose(applicationDto.getPurpose())
                .monthlyIncome(applicationDto.getMonthlyIncome())
                .employmentType(applicationDto.getEmploymentType())
                .employerName(applicationDto.getEmployerName())
                .creditScore(creditScore)
                .status(LoanStatus.PENDING)
                .applicationDate(OffsetDateTime.now())
                .build();

        // Assess risk
        RiskLevel riskLevel = riskService.assessRisk(application);
        application.setRiskLevel(riskLevel);

        application = applicationRepository.save(application);
        log.info("Loan application submitted: {}", applicationNumber);

        return application;
    }

    @Override
    @Transactional
    public LoanApplication processApplication(LoanApprovalDto approvalDto, Long processedBy) {
        log.info("Processing loan application: {}", approvalDto.getApplicationId());

        LoanApplication application = applicationRepository.findById(approvalDto.getApplicationId())
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (application.getStatus() != LoanStatus.PENDING) {
            throw new RuntimeException("Application already processed");
        }

        application.setProcessedBy(processedBy);
        application.setProcessedDate(OffsetDateTime.now());

        if (approvalDto.isApprove()) {
            application.setStatus(LoanStatus.APPROVED);
            application.setApprovalNotes(approvalDto.getNotes());

            // Create loan
            Loan loan = createLoanFromApplication(application);
            application.setLoanId(loan.getId());

            log.info("Loan application approved: {}", application.getApplicationNumber());
        } else {
            application.setStatus(LoanStatus.REJECTED);
            application.setRejectionReason(approvalDto.getRejectionReason());

            log.info("Loan application rejected: {}", application.getApplicationNumber());
        }

        return applicationRepository.save(application);
    }

    @Override
    public LoanApplication getApplicationById(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

    @Override
    public List<LoanApplication> getPendingApplications() {
        return applicationRepository.findPendingApplications();
    }

    @Override
    public List<LoanApplication> getCustomerApplications(Long customerId) {
        return applicationRepository.findByCustomerId(customerId);
    }

    @Override
    public String getApplicationStatus(Long applicationId) {
        LoanApplication application = getApplicationById(applicationId);
        return application.getStatus().name();
    }

    private Loan createLoanFromApplication(LoanApplication application) {
        log.info("Creating loan from application: {}", application.getApplicationNumber());

        // Get interest rate based on loan type and risk
        BigDecimal interestRate = getInterestRate(application.getLoanType(), application.getRiskLevel());

        // Calculate monthly installment
        BigDecimal monthlyInstallment = calculationService.calculateMonthlyInstallment(
                application.getRequestedAmount(),
                interestRate,
                application.getTenure());

        // Calculate total interest
        BigDecimal totalInterest = calculationService.calculateTotalInterest(
                application.getRequestedAmount(),
                interestRate,
                application.getTenure(),
                InterestType.COMPOUND_FIXED);

        String loanNumber = generateLoanNumber();

        Loan loan = Loan.builder()
                .loanNumber(loanNumber)
                .customerId(application.getCustomerId())
                .accountId(application.getAccountId())
                .loanType(application.getLoanType())
                .status(LoanStatus.APPROVED)
                .riskLevel(application.getRiskLevel())
                .principalAmount(application.getRequestedAmount())
                .outstandingBalance(application.getRequestedAmount())
                .interestRate(interestRate)
                .interestType(InterestType.COMPOUND_FIXED)
                .tenure(application.getTenure())
                .startDate(LocalDate.now())
                .endDate(LocalDate.now().plusMonths(application.getTenure()))
                .maturityDate(LocalDate.now().plusMonths(application.getTenure()))
                .monthlyInstallment(monthlyInstallment)
                .totalInterest(totalInterest)
                .totalAmount(application.getRequestedAmount().add(totalInterest))
                .purpose(application.getPurpose())
                .build();

        loan = loanRepository.save(loan);
        log.info("Loan created: {}", loanNumber);

        return loan;
    }

    private BigDecimal getInterestRate(LoanType loanType, RiskLevel riskLevel) {
        BigDecimal baseRate;

        // Base rates by loan type
        switch (loanType) {
            case CONSUMER:
                baseRate = new BigDecimal("10.0"); // 8-12%
                break;
            case AUTO:
                baseRate = new BigDecimal("8.5"); // 7-10%
                break;
            case BUSINESS:
                baseRate = new BigDecimal("11.5"); // 9-14%
                break;
            case MORTGAGE:
                baseRate = new BigDecimal("6.0"); // 5-7%
                break;
            case CONSTRUCTION:
                baseRate = new BigDecimal("7.5"); // 6-9%
                break;
            case EDUCATION:
                baseRate = new BigDecimal("5.5"); // 4-7%
                break;
            case DEBT_CONSOLIDATION:
                baseRate = new BigDecimal("8.0"); // 6-10%
                break;
            default:
                baseRate = new BigDecimal("10.0");
        }

        // Risk adjustment
        if (riskLevel == RiskLevel.HIGH) {
            baseRate = baseRate.add(new BigDecimal("2.0"));
        } else if (riskLevel == RiskLevel.MEDIUM) {
            baseRate = baseRate.add(new BigDecimal("1.0"));
        }

        return baseRate;
    }

    private String generateApplicationNumber() {
        int year = OffsetDateTime.now().getYear();
        long count = applicationRepository.count() + 1;
        return String.format("APP-%d-%06d", year, count);
    }

    private String generateLoanNumber() {
        int year = OffsetDateTime.now().getYear();
        long count = loanRepository.count() + 1;
        return String.format("LOAN-%d-%06d", year, count);
    }
}
