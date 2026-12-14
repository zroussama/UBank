package com.banking.core.repository;

import com.banking.core.entity.AssetType;
import com.banking.core.entity.InvestmentHolding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvestmentHoldingRepository extends JpaRepository<InvestmentHolding, Long> {
    List<InvestmentHolding> findByPortfolioId(Long portfolioId);

    Optional<InvestmentHolding> findByPortfolioIdAndSymbolAndAssetType(Long portfolioId, String symbol, AssetType assetType);
}
