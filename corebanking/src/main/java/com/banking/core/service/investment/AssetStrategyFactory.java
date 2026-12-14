package com.banking.core.service.investment;

import com.banking.core.entity.AssetType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves {@link AssetStrategy} implementations by {@link AssetType} (O(1) lookup).
 */
@Component
public class AssetStrategyFactory {

    private final Map<AssetType, AssetStrategy> strategyByType;

    public AssetStrategyFactory(List<AssetStrategy> strategies) {
        Map<AssetType, AssetStrategy> map = new EnumMap<>(AssetType.class);
        for (AssetStrategy strategy : strategies) {
            map.put(strategy.supportedType(), strategy);
        }
        this.strategyByType = Map.copyOf(map);
    }

    public AssetStrategy getStrategy(AssetType assetType) {
        if (assetType == null) {
            throw new IllegalArgumentException("Asset type is required");
        }
        AssetStrategy strategy = strategyByType.get(assetType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported asset type: " + assetType);
        }
        return strategy;
    }
}
