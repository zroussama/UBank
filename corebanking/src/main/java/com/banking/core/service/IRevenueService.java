package com.banking.core.service;

import com.banking.core.entity.RevenueEntry;
import com.banking.core.entity.RevenueType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface IRevenueService {
    RevenueEntry recordRevenue(Long accountId, Long transactionId, RevenueType type, BigDecimal amount, String currency,
            String country);

    BigDecimal calculateMonthlyRevenue(String country, int month, int year);

    Map<RevenueType, BigDecimal> getRevenueBreakdown();

    List<RevenueEntry> getRevenueHistory(LocalDate from, LocalDate to);
}
