package com.banking.core.dto;

import com.banking.core.entity.AssetType;
import com.banking.core.entity.InvestmentOrderSide;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentOrderResponseDto {
    private Long id;
    private Long portfolioId;
    private String symbol;
    private AssetType assetType;
    private InvestmentOrderSide side;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal fee;
    private BigDecimal totalAmount;
    private String reference;
    private OffsetDateTime executedAt;
}
