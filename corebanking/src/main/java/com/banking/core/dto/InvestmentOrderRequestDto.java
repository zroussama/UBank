package com.banking.core.dto;

import com.banking.core.entity.AssetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentOrderRequestDto {
    private String symbol;
    private String assetName;
    private AssetType assetType;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal couponRate;
    private LocalDate maturityDate;
    private String walletAddress;
}
