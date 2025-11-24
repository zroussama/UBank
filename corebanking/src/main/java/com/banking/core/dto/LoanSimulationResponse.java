package com.banking.core.dto;

import com.banking.core.entity.LoanType;
import com.banking.core.entity.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanSimulationResponse {

    private LoanType loanType;
    private BigDecimal requestedAmount;
    private Integer tenure;

    // Calculation results
    private BigDecimal monthlyInstallment;
    private BigDecimal totalInterest;
    private BigDecimal totalAmount;
    private BigDecimal interestRate;

    // Additional info
    private BigDecimal earlyClosurePenalty; // 1% of principal
    private BigDecimal latePaymentPenalty; // 2% per overdue installment

    // Amortization preview (first 3 months)
    private List<InstallmentPreview> amortizationPreview;

    // Eligibility hint (without authentication)
    private String eligibilityHint;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InstallmentPreview {
        private Integer month;
        private BigDecimal principalDue;
        private BigDecimal interestDue;
        private BigDecimal totalDue;
    }
}
