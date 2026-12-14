package com.banking.core.controller;

import com.banking.core.dto.*;
import com.banking.core.entity.InvestmentPortfolio;
import com.banking.core.security.IAuthenticatedUserResolver;
import com.banking.core.service.IInvestmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for Sprint 16 Investment Portfolio (Stocks, Crypto, Bonds).
 */
@RestController
@RequestMapping("/api/v1/investments")
@RequiredArgsConstructor
public class InvestmentController {

    private final IInvestmentService investmentService;
    private final IAuthenticatedUserResolver authenticatedUserResolver;

    @PostMapping("/portfolios")
    @PreAuthorize("hasAnyRole('USER', 'CUSTOMER')")
    public ResponseEntity<InvestmentPortfolio> createPortfolio(
            @RequestBody CreatePortfolioDto request,
            Authentication authentication) {
        Long customerId = authenticatedUserResolver.getCurrentCustomerId(authentication);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(investmentService.createPortfolio(customerId, request));
    }

    @GetMapping("/portfolios/my")
    @PreAuthorize("hasAnyRole('USER', 'CUSTOMER')")
    public ResponseEntity<List<InvestmentPortfolio>> getMyPortfolios(Authentication authentication) {
        Long customerId = authenticatedUserResolver.getCurrentCustomerId(authentication);
        return ResponseEntity.ok(investmentService.getCustomerPortfolios(customerId));
    }

    @GetMapping("/portfolios/{portfolioId}")
    @PreAuthorize("hasAnyRole('USER', 'CUSTOMER')")
    public ResponseEntity<PortfolioSummaryDto> getPortfolioSummary(
            @PathVariable Long portfolioId,
            Authentication authentication) {
        Long customerId = authenticatedUserResolver.getCurrentCustomerId(authentication);
        return ResponseEntity.ok(investmentService.getPortfolioSummary(portfolioId, customerId));
    }

    @PostMapping("/portfolios/{portfolioId}/buy")
    @PreAuthorize("hasAnyRole('USER', 'CUSTOMER')")
    public ResponseEntity<InvestmentOrderResponseDto> buyAsset(
            @PathVariable Long portfolioId,
            @RequestBody InvestmentOrderRequestDto request,
            Authentication authentication) {
        Long customerId = authenticatedUserResolver.getCurrentCustomerId(authentication);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(investmentService.buyAsset(portfolioId, customerId, request));
    }

    @PostMapping("/portfolios/{portfolioId}/sell")
    @PreAuthorize("hasAnyRole('USER', 'CUSTOMER')")
    public ResponseEntity<InvestmentOrderResponseDto> sellAsset(
            @PathVariable Long portfolioId,
            @RequestBody InvestmentOrderRequestDto request,
            Authentication authentication) {
        Long customerId = authenticatedUserResolver.getCurrentCustomerId(authentication);
        return ResponseEntity.ok(investmentService.sellAsset(portfolioId, customerId, request));
    }

    @GetMapping("/portfolios/{portfolioId}/orders")
    @PreAuthorize("hasAnyRole('USER', 'CUSTOMER')")
    public ResponseEntity<List<InvestmentOrderResponseDto>> getOrderHistory(
            @PathVariable Long portfolioId,
            Authentication authentication) {
        Long customerId = authenticatedUserResolver.getCurrentCustomerId(authentication);
        return ResponseEntity.ok(investmentService.getOrderHistory(portfolioId, customerId));
    }
}
