package com.banking.core.service;

import com.banking.core.dto.CreatePortfolioDto;
import com.banking.core.dto.InvestmentOrderRequestDto;
import com.banking.core.dto.InvestmentOrderResponseDto;
import com.banking.core.dto.PortfolioSummaryDto;
import com.banking.core.entity.InvestmentPortfolio;

import java.util.List;

public interface IInvestmentService {

    InvestmentPortfolio createPortfolio(Long customerId, CreatePortfolioDto request);

    List<InvestmentPortfolio> getCustomerPortfolios(Long customerId);

    PortfolioSummaryDto getPortfolioSummary(Long portfolioId, Long customerId);

    InvestmentOrderResponseDto buyAsset(Long portfolioId, Long customerId, InvestmentOrderRequestDto request);

    InvestmentOrderResponseDto sellAsset(Long portfolioId, Long customerId, InvestmentOrderRequestDto request);

    List<InvestmentOrderResponseDto> getOrderHistory(Long portfolioId, Long customerId);
}
