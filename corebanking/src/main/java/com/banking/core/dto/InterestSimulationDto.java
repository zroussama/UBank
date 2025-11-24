package com.banking.core.dto;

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
public class InterestSimulationDto {

    private Long savingsAccountId;
    private Integer months;
    private BigDecimal currentBalance;
    private BigDecimal interestRate;
    private BigDecimal totalInterestEarned;
    private BigDecimal finalBalance;
    private List<MonthlyInterest> monthlyBreakdown;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MonthlyInterest {
        private Integer month;
        private BigDecimal startingBalance;
        private BigDecimal interestEarned;
        private BigDecimal endingBalance;
    }
}
