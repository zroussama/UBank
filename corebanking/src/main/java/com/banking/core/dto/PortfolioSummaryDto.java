package com.banking.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioSummaryDto {
    private Long portfolioId;
    private Long customerId;
    private Long accountId;
    private String currency;
    private boolean active;
    private BigDecimal totalCostBasis;
    private BigDecimal totalMarketValue;
    private BigDecimal totalUnrealizedPnL;
    private BigDecimal projectedAnnualYield;
    private List<HoldingResponseDto> holdings;
}
