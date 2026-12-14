package com.banking.core.service.investment;

import com.banking.core.dto.InvestmentOrderRequestDto;
import com.banking.core.entity.AssetType;
import com.banking.core.entity.InvestmentHolding;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Strategy for fixed-income bond orders and annual coupon yield projections (US-53).
 */
@Component
public class BondAssetStrategy extends BaseAssetStrategy {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.0010");
    private static final BigDecimal MIN_FEE = new BigDecimal("5.00");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Override
    public AssetType supportedType() {
        return AssetType.BOND;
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
        if (request.getQuantity().stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Bond orders require whole unit quantities");
        }
        if (request.getCouponRate() != null && request.getCouponRate().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Bond coupon rate cannot be negative");
        }
        if (request.getMaturityDate() != null && !request.getMaturityDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Bond maturity date must be in the future");
        }
    }

    @Override
    public BigDecimal estimateAnnualYield(InvestmentHolding holding) {
        if (holding == null || holding.getCouponRate() == null || holding.getQuantity() == null
                || holding.getCurrentPrice() == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal marketValue = holding.getQuantity().multiply(holding.getCurrentPrice());
        return marketValue.multiply(holding.getCouponRate())
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}
