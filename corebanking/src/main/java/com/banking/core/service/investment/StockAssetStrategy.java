package com.banking.core.service.investment;

import com.banking.core.dto.InvestmentOrderRequestDto;
import com.banking.core.entity.AssetType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Strategy for equity/stock orders (US-51).
 */
@Component
public class StockAssetStrategy extends BaseAssetStrategy {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.0025");
    private static final BigDecimal MIN_FEE = new BigDecimal("2.00");

    @Override
    public AssetType supportedType() {
        return AssetType.STOCK;
    }

    @Override
    protected BigDecimal getFeeRate() {
        return FEE_RATE;
    }

    @Override
    protected BigDecimal getMinimumFee() {
        return MIN_FEE;
    }

    @Override
    protected void validateSpecificOrder(InvestmentOrderRequestDto request) {
        if (request.getQuantity().stripTrailingZeros().scale() > 4) {
            throw new IllegalArgumentException("Stock quantity supports at most 4 decimal places");
        }
    }
}
