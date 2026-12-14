package com.banking.core.service.investment;

import com.banking.core.dto.InvestmentOrderRequestDto;
import com.banking.core.entity.AssetType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Strategy for cryptocurrency wallet orders (US-52).
 */
@Component
public class CryptoAssetStrategy extends BaseAssetStrategy {

    private static final BigDecimal FEE_RATE = new BigDecimal("0.0075");
    private static final BigDecimal MIN_FEE = new BigDecimal("1.00");

    @Override
    public AssetType supportedType() {
        return AssetType.CRYPTO;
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
        if (request.getQuantity().stripTrailingZeros().scale() > 8) {
            throw new IllegalArgumentException("Crypto quantity supports at most 8 decimal places");
        }
        if (request.getWalletAddress() != null && request.getWalletAddress().trim().length() > 120) {
            throw new IllegalArgumentException("Wallet address exceeds maximum length of 120 characters");
        }
    }
}
