package com.banking.core.service.impl;

import com.banking.core.dto.*;
import com.banking.core.entity.*;
import com.banking.core.repository.*;
import com.banking.core.service.IBusinessRuleService;
import com.banking.core.service.IInvestmentService;
import com.banking.core.service.IRevenueService;
import com.banking.core.service.investment.AssetStrategy;
import com.banking.core.service.investment.AssetStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Investment portfolio service handling Stocks (US-51), Crypto (US-52), and Bonds (US-53).
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class InvestmentService implements IInvestmentService {

    private static final String DEFAULT_CURRENCY = "EUR";
    private static final String DEFAULT_COUNTRY = "TUNISIA";

    private final InvestmentPortfolioRepository portfolioRepository;
    private final InvestmentHoldingRepository holdingRepository;
    private final InvestmentOrderRepository orderRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final IBusinessRuleService businessRuleService;
    private final IRevenueService revenueService;
    private final AuditService auditService;
    private final AssetStrategyFactory assetStrategyFactory;

    @Override
    @Transactional
    public InvestmentPortfolio createPortfolio(Long customerId, CreatePortfolioDto request) {
        if (request == null || request.getAccountId() == null) {
            throw new IllegalArgumentException("Funding account ID is required");
        }

        Account account = loadOwnedFundingAccount(request.getAccountId(), customerId);
        businessRuleService.validateAccountStatus(account);

        String currency = (request.getCurrency() != null && !request.getCurrency().isBlank())
                ? request.getCurrency().trim().toUpperCase(Locale.ROOT)
                : (account.getCurrency() != null ? account.getCurrency() : DEFAULT_CURRENCY);

        InvestmentPortfolio portfolio = InvestmentPortfolio.builder()
                .customerId(customerId)
                .accountId(account.getId())
                .currency(currency)
                .active(true)
                .build();

        InvestmentPortfolio saved = portfolioRepository.save(portfolio);
        auditService.log("CREATE_PORTFOLIO", "InvestmentPortfolio", String.valueOf(saved.getId()),
                String.valueOf(customerId), "Created investment portfolio linked to account " + account.getId(), "SUCCESS");
        return saved;
    }

    @Override
    public List<InvestmentPortfolio> getCustomerPortfolios(Long customerId) {
        return portfolioRepository.findByCustomerId(customerId);
    }

    @Override
    public PortfolioSummaryDto getPortfolioSummary(Long portfolioId, Long customerId) {
        InvestmentPortfolio portfolio = loadOwnedPortfolio(portfolioId, customerId);
        List<HoldingResponseDto> holdings = holdingRepository.findByPortfolioId(portfolio.getId()).stream()
                .map(this::toHoldingResponse)
                .toList();

        BigDecimal totalCostBasis = holdings.stream()
                .map(h -> h.getQuantity().multiply(h.getAverageBuyPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalMarketValue = holdings.stream()
                .map(HoldingResponseDto::getMarketValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal projectedAnnualYield = holdings.stream()
                .map(HoldingResponseDto::getEstimatedAnnualYield)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return PortfolioSummaryDto.builder()
                .portfolioId(portfolio.getId())
                .customerId(portfolio.getCustomerId())
                .accountId(portfolio.getAccountId())
                .currency(portfolio.getCurrency())
                .active(portfolio.isActive())
                .totalCostBasis(totalCostBasis)
                .totalMarketValue(totalMarketValue)
                .totalUnrealizedPnL(totalMarketValue.subtract(totalCostBasis).setScale(2, RoundingMode.HALF_UP))
                .projectedAnnualYield(projectedAnnualYield)
                .holdings(holdings)
                .build();
    }

    @Override
    @Transactional
    public InvestmentOrderResponseDto buyAsset(Long portfolioId, Long customerId, InvestmentOrderRequestDto request) {
        InvestmentPortfolio portfolio = loadOwnedPortfolio(portfolioId, customerId);
        AssetStrategy strategy = validateActiveAndResolveStrategy(portfolio, request);

        Account account = loadOwnedFundingAccount(portfolio.getAccountId(), customerId);
        businessRuleService.validateAccountStatus(account);

        String symbol = normalizeSymbol(request.getSymbol());
        BigDecimal grossAmount = request.getQuantity().multiply(request.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = strategy.calculateFee(grossAmount);
        BigDecimal totalDebit = grossAmount.add(fee);

        businessRuleService.validateSufficientBalance(account, totalDebit);

        account.setBalance(account.getBalance().subtract(totalDebit));
        accountRepository.save(account);

        upsertHoldingOnBuy(portfolio.getId(), symbol, request);

        InvestmentOrder order = recordCashAndOrder(
                portfolio, account, symbol, request, InvestmentOrderSide.BUY, fee, totalDebit, TransactionType.WITHDRAWAL);
        return toOrderResponse(order);
    }

    @Override
    @Transactional
    public InvestmentOrderResponseDto sellAsset(Long portfolioId, Long customerId, InvestmentOrderRequestDto request) {
        InvestmentPortfolio portfolio = loadOwnedPortfolio(portfolioId, customerId);
        AssetStrategy strategy = validateActiveAndResolveStrategy(portfolio, request);

        Account account = loadOwnedFundingAccount(portfolio.getAccountId(), customerId);
        businessRuleService.validateAccountStatus(account);

        String symbol = normalizeSymbol(request.getSymbol());
        InvestmentHolding holding = holdingRepository
                .findByPortfolioIdAndSymbolAndAssetType(portfolio.getId(), symbol, request.getAssetType())
                .orElseThrow(() -> new IllegalStateException("Holding not found for symbol: " + symbol));

        if (holding.getQuantity().compareTo(request.getQuantity()) < 0) {
            throw new IllegalStateException("Insufficient asset quantity to sell");
        }

        BigDecimal grossAmount = request.getQuantity().multiply(request.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal fee = strategy.calculateFee(grossAmount);
        BigDecimal netProceeds = grossAmount.subtract(fee);
        if (netProceeds.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Sell proceeds must exceed brokerage fee");
        }

        account.setBalance(account.getBalance().add(netProceeds));
        accountRepository.save(account);

        reduceOrDeleteHolding(holding, request.getQuantity(), request.getUnitPrice());

        InvestmentOrder order = recordCashAndOrder(
                portfolio, account, symbol, request, InvestmentOrderSide.SELL, fee, netProceeds, TransactionType.DEPOSIT);
        return toOrderResponse(order);
    }

    @Override
    public List<InvestmentOrderResponseDto> getOrderHistory(Long portfolioId, Long customerId) {
        InvestmentPortfolio portfolio = loadOwnedPortfolio(portfolioId, customerId);
        return orderRepository.findByPortfolioIdOrderByExecutedAtDesc(portfolio.getId()).stream()
                .map(this::toOrderResponse)
                .toList();
    }

    private AssetStrategy validateActiveAndResolveStrategy(
            InvestmentPortfolio portfolio, InvestmentOrderRequestDto request) {
        if (!portfolio.isActive()) {
            throw new IllegalStateException("Investment portfolio is inactive");
        }
        AssetStrategy strategy = assetStrategyFactory.getStrategy(request != null ? request.getAssetType() : null);
        strategy.validateOrder(request);
        return strategy;
    }

    private void upsertHoldingOnBuy(Long portfolioId, String symbol, InvestmentOrderRequestDto request) {
        InvestmentHolding holding = holdingRepository
                .findByPortfolioIdAndSymbolAndAssetType(portfolioId, symbol, request.getAssetType())
                .orElse(null);

        if (holding == null) {
            String assetName = (request.getAssetName() != null && !request.getAssetName().isBlank())
                    ? request.getAssetName().trim()
                    : symbol;
            holding = InvestmentHolding.builder()
                    .portfolioId(portfolioId)
                    .symbol(symbol)
                    .assetName(assetName)
                    .assetType(request.getAssetType())
                    .quantity(request.getQuantity())
                    .averageBuyPrice(request.getUnitPrice())
                    .currentPrice(request.getUnitPrice())
                    .couponRate(request.getCouponRate())
                    .maturityDate(request.getMaturityDate())
                    .walletAddress(request.getWalletAddress())
                    .build();
        } else {
            BigDecimal existingCost = holding.getQuantity().multiply(holding.getAverageBuyPrice());
            BigDecimal newCost = request.getQuantity().multiply(request.getUnitPrice());
            BigDecimal newQty = holding.getQuantity().add(request.getQuantity());
            holding.setAverageBuyPrice(existingCost.add(newCost).divide(newQty, 4, RoundingMode.HALF_UP));
            holding.setQuantity(newQty);
            holding.setCurrentPrice(request.getUnitPrice());
            if (request.getWalletAddress() != null && !request.getWalletAddress().isBlank()) {
                holding.setWalletAddress(request.getWalletAddress());
            }
        }
        holdingRepository.save(holding);
    }

    private void reduceOrDeleteHolding(InvestmentHolding holding, BigDecimal soldQuantity, BigDecimal marketPrice) {
        BigDecimal remaining = holding.getQuantity().subtract(soldQuantity);
        if (remaining.compareTo(BigDecimal.ZERO) == 0) {
            holdingRepository.delete(holding);
        } else {
            holding.setQuantity(remaining);
            holding.setCurrentPrice(marketPrice);
            holdingRepository.save(holding);
        }
    }

    private InvestmentOrder recordCashAndOrder(
            InvestmentPortfolio portfolio,
            Account account,
            String symbol,
            InvestmentOrderRequestDto request,
            InvestmentOrderSide side,
            BigDecimal fee,
            BigDecimal cashAmount,
            TransactionType cashTxType) {

        String reference = "INV-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase(Locale.ROOT);

        Transaction cashTx = transactionRepository.save(Transaction.builder()
                .account(account)
                .amount(cashAmount)
                .type(cashTxType)
                .category(TransactionCategory.INVESTMENT)
                .reference(reference)
                .build());

        InvestmentOrder order = orderRepository.save(InvestmentOrder.builder()
                .portfolioId(portfolio.getId())
                .symbol(symbol)
                .assetType(request.getAssetType())
                .side(side)
                .quantity(request.getQuantity())
                .unitPrice(request.getUnitPrice())
                .fee(fee)
                .totalAmount(cashAmount)
                .reference(reference)
                .build());

        revenueService.recordRevenue(
                account.getId(),
                cashTx.getId(),
                RevenueType.TRANSACTION_FEE,
                fee,
                portfolio.getCurrency(),
                DEFAULT_COUNTRY);

        auditService.log(
                "INVESTMENT_" + side.name(),
                "InvestmentOrder",
                String.valueOf(order.getId()),
                String.valueOf(portfolio.getCustomerId()),
                String.format("%s %s %s (%s) @ %s, fee=%s",
                        side, request.getQuantity(), symbol, request.getAssetType(), request.getUnitPrice(), fee),
                "SUCCESS");

        log.info("Executed {} order ref={} for portfolio={}", side, reference, portfolio.getId());
        return order;
    }

    private InvestmentPortfolio loadOwnedPortfolio(Long portfolioId, Long customerId) {
        InvestmentPortfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new IllegalArgumentException("Investment portfolio not found: " + portfolioId));
        if (!portfolio.getCustomerId().equals(customerId)) {
            throw new IllegalStateException("Portfolio does not belong to the authenticated customer");
        }
        return portfolio;
    }

    private Account loadOwnedFundingAccount(Long accountId, Long customerId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Funding account not found: " + accountId));
        if (account.getCustomer() == null || !account.getCustomer().getId().equals(customerId)) {
            throw new IllegalStateException("Funding account does not belong to the authenticated customer");
        }
        return account;
    }

    private String normalizeSymbol(String symbol) {
        return symbol.trim().toUpperCase(Locale.ROOT);
    }

    private HoldingResponseDto toHoldingResponse(InvestmentHolding holding) {
        BigDecimal marketValue = holding.getQuantity().multiply(holding.getCurrentPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal costBasis = holding.getQuantity().multiply(holding.getAverageBuyPrice()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal annualYield = assetStrategyFactory.getStrategy(holding.getAssetType()).estimateAnnualYield(holding);

        return HoldingResponseDto.builder()
                .symbol(holding.getSymbol())
                .assetName(holding.getAssetName())
                .assetType(holding.getAssetType())
                .quantity(holding.getQuantity())
                .averageBuyPrice(holding.getAverageBuyPrice())
                .currentPrice(holding.getCurrentPrice())
                .marketValue(marketValue)
                .unrealizedPnL(marketValue.subtract(costBasis))
                .estimatedAnnualYield(annualYield)
                .couponRate(holding.getCouponRate())
                .maturityDate(holding.getMaturityDate())
                .walletAddress(holding.getWalletAddress())
                .build();
    }

    private InvestmentOrderResponseDto toOrderResponse(InvestmentOrder order) {
        return InvestmentOrderResponseDto.builder()
                .id(order.getId())
                .portfolioId(order.getPortfolioId())
                .symbol(order.getSymbol())
                .assetType(order.getAssetType())
                .side(order.getSide())
                .quantity(order.getQuantity())
                .unitPrice(order.getUnitPrice())
                .fee(order.getFee())
                .totalAmount(order.getTotalAmount())
                .reference(order.getReference())
                .executedAt(order.getExecutedAt())
                .build();
    }
}
