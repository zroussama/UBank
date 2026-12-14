package com.banking.core.service.investment;

import com.banking.core.dto.InvestmentOrderRequestDto;
import com.banking.core.entity.AssetType;
import com.banking.core.entity.InvestmentHolding;

import java.math.BigDecimal;

/**
 * Strategy contract encapsulating asset-class validation, fee, and yield rules (OCP / SRP).
 */
public interface AssetStrategy {

    AssetType supportedType();

    void validateOrder(InvestmentOrderRequestDto request);

    BigDecimal calculateFee(BigDecimal grossAmount);

    BigDecimal estimateAnnualYield(InvestmentHolding holding);
}
