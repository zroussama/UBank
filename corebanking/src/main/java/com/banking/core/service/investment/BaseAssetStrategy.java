package com.banking.core.service.investment;

import com.banking.core.dto.InvestmentOrderRequestDto;
import com.banking.core.entity.InvestmentHolding;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Template base class providing shared validation and fee calculation across asset types (DRY).
 */
public abstract class BaseAssetStrategy implements AssetStrategy {

    @Override
    public final void validateOrder(InvestmentOrderRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Order request must not be null");
        }
        if (request.getSymbol() == null || request.getSymbol().isBlank()) {
            throw new IllegalArgumentException("Asset symbol is required");
        }
        if (request.getQuantity() == null || request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (request.getUnitPrice() == null || request.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero");
        }
        validateSpecificOrder(request);
    }

    @Override
    public BigDecimal calculateFee(BigDecimal grossAmount) {
        if (grossAmount == null || grossAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal computed = grossAmount.multiply(getFeeRate()).setScale(2, RoundingMode.HALF_UP);
        return computed.max(getMinimumFee()).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal estimateAnnualYield(InvestmentHolding holding) {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    protected abstract BigDecimal getFeeRate();

    protected abstract BigDecimal getMinimumFee();

    protected void validateSpecificOrder(InvestmentOrderRequestDto request) {
        // Default no-op; subclasses override for asset-specific invariants.
    }
}
