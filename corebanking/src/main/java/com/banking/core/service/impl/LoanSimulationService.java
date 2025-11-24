package com.banking.core.service.impl;

import com.banking.core.dto.LoanSimulationRequest;
import com.banking.core.dto.LoanSimulationResponse;
import com.banking.core.entity.InterestType;
import com.banking.core.entity.LoanType;
import com.banking.core.entity.RiskLevel;
import com.banking.core.service.ILoanCalculationService;
import com.banking.core.service.ILoanSimulationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanSimulationService implements ILoanSimulationService {

    private final ILoanCalculationService calculationService;

    // Loan limits by type
    private static final Map<LoanType, BigDecimal> MIN_AMOUNTS = new HashMap<>();
    private static final Map<LoanType, BigDecimal> MAX_AMOUNTS = new HashMap<>();

    static {
        MIN_AMOUNTS.put(LoanType.CONSUMER, new BigDecimal("1000"));
        MIN_AMOUNTS.put(LoanType.AUTO, new BigDecimal("5000"));
        MIN_AMOUNTS.put(LoanType.BUSINESS, new BigDecimal("10000"));
        MIN_AMOUNTS.put(LoanType.MORTGAGE, new BigDecimal("50000"));
        MIN_AMOUNTS.put(LoanType.CONSTRUCTION, new BigDecimal("50000"));
        MIN_AMOUNTS.put(LoanType.EDUCATION, new BigDecimal("2000"));
        MIN_AMOUNTS.put(LoanType.DEBT_CONSOLIDATION, new BigDecimal("5000"));

        MAX_AMOUNTS.put(LoanType.CONSUMER, new BigDecimal("50000"));
        MAX_AMOUNTS.put(LoanType.AUTO, new BigDecimal("100000"));
        MAX_AMOUNTS.put(LoanType.BUSINESS, new BigDecimal("200000"));
        MAX_AMOUNTS.put(LoanType.MORTGAGE, new BigDecimal("500000"));
        MAX_AMOUNTS.put(LoanType.CONSTRUCTION, new BigDecimal("500000"));
        MAX_AMOUNTS.put(LoanType.EDUCATION, new BigDecimal("30000"));
        MAX_AMOUNTS.put(LoanType.DEBT_CONSOLIDATION, new BigDecimal("100000"));
    }

    @Override
    public LoanSimulationResponse simulateLoan(LoanSimulationRequest request) {
        log.info("Simulating loan: type={}, amount={}, tenure={}",
                request.getLoanType(), request.getAmount(), request.getTenure());

        // Get base interest rate (assuming MEDIUM risk for simulation)
        BigDecimal interestRate = getBaseInterestRate(request.getLoanType(), RiskLevel.MEDIUM);

        // Calculate monthly installment
        BigDecimal monthlyInstallment = calculationService.calculateMonthlyInstallment(
                request.getAmount(),
                interestRate,
                request.getTenure());

        // Calculate total interest
        BigDecimal totalInterest = calculationService.calculateTotalInterest(
                request.getAmount(),
                interestRate,
                request.getTenure(),
                InterestType.COMPOUND_FIXED);

        // Calculate total amount
        BigDecimal totalAmount = request.getAmount().add(totalInterest);

        // Calculate penalties
        BigDecimal earlyClosurePenalty = request.getAmount()
                .multiply(new BigDecimal("0.01"))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal latePaymentPenalty = monthlyInstallment
                .multiply(new BigDecimal("0.02"))
                .setScale(2, RoundingMode.HALF_UP);

        // Generate amortization preview (first 3 months)
        List<LoanSimulationResponse.InstallmentPreview> preview = generateAmortizationPreview(
                request.getAmount(),
                interestRate,
                request.getTenure(),
                monthlyInstallment);

        // Generate eligibility hint
        String eligibilityHint = generateEligibilityHint(request.getLoanType(), request.getAmount());

        return LoanSimulationResponse.builder()
                .loanType(request.getLoanType())
                .requestedAmount(request.getAmount())
                .tenure(request.getTenure())
                .monthlyInstallment(monthlyInstallment)
                .totalInterest(totalInterest)
                .totalAmount(totalAmount)
                .interestRate(interestRate)
                .earlyClosurePenalty(earlyClosurePenalty)
                .latePaymentPenalty(latePaymentPenalty)
                .amortizationPreview(preview)
                .eligibilityHint(eligibilityHint)
                .minAmount(MIN_AMOUNTS.get(request.getLoanType()))
                .maxAmount(MAX_AMOUNTS.get(request.getLoanType()))
                .build();
    }

    private BigDecimal getBaseInterestRate(LoanType loanType, RiskLevel riskLevel) {
        BigDecimal baseRate;

        switch (loanType) {
            case CONSUMER:
                baseRate = new BigDecimal("10.0");
                break;
            case AUTO:
                baseRate = new BigDecimal("8.5");
                break;
            case BUSINESS:
                baseRate = new BigDecimal("11.5");
                break;
            case MORTGAGE:
                baseRate = new BigDecimal("6.0");
                break;
            case CONSTRUCTION:
                baseRate = new BigDecimal("7.5");
                break;
            case EDUCATION:
                baseRate = new BigDecimal("5.5");
                break;
            case DEBT_CONSOLIDATION:
                baseRate = new BigDecimal("8.0");
                break;
            default:
                baseRate = new BigDecimal("10.0");
        }

        // Add risk adjustment (MEDIUM = +1%)
        if (riskLevel == RiskLevel.MEDIUM) {
            baseRate = baseRate.add(new BigDecimal("1.0"));
        }

        return baseRate;
    }

    private List<LoanSimulationResponse.InstallmentPreview> generateAmortizationPreview(
            BigDecimal principal, BigDecimal annualRate, int tenure, BigDecimal monthlyInstallment) {

        List<LoanSimulationResponse.InstallmentPreview> preview = new ArrayList<>();
        BigDecimal remainingPrincipal = principal;
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);

        // Generate first 3 months
        for (int i = 1; i <= Math.min(3, tenure); i++) {
            BigDecimal interestDue = remainingPrincipal.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principalDue = monthlyInstallment.subtract(interestDue);

            preview.add(LoanSimulationResponse.InstallmentPreview.builder()
                    .month(i)
                    .principalDue(principalDue)
                    .interestDue(interestDue)
                    .totalDue(principalDue.add(interestDue))
                    .build());

            remainingPrincipal = remainingPrincipal.subtract(principalDue);
        }

        return preview;
    }

    private String generateEligibilityHint(LoanType loanType, BigDecimal amount) {
        BigDecimal minAmount = MIN_AMOUNTS.get(loanType);
        BigDecimal maxAmount = MAX_AMOUNTS.get(loanType);

        if (amount.compareTo(minAmount) < 0) {
            return String.format("Amount below minimum (%s TND). Increase amount to apply.", minAmount);
        }

        if (amount.compareTo(maxAmount) > 0) {
            return String.format("Amount exceeds maximum (%s TND). Reduce amount to apply.", maxAmount);
        }

        return "Create an account to apply for this loan with personalized rates based on your credit profile.";
    }
}
