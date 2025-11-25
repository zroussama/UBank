package com.banking.core.service.impl;

import com.banking.core.entity.RevenueEntry;
import com.banking.core.entity.RevenueType;
import com.banking.core.repository.RevenueRepository;
import com.banking.core.service.IRevenueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RevenueService implements IRevenueService {

    private final RevenueRepository revenueRepository;

    @Override
    @Transactional
    public RevenueEntry recordRevenue(Long accountId, Long transactionId, RevenueType type, BigDecimal amount,
            String currency, String country) {
        log.info("Recording revenue: {} {} for type {}", amount, currency, type);

        RevenueEntry entry = RevenueEntry.builder()
                .accountId(accountId)
                .transactionId(transactionId)
                .type(type)
                .amount(amount)
                .currency(currency)
                .country(country)
                .dateRecorded(LocalDate.now())
                .build();

        return revenueRepository.save(entry);
    }

    @Override
    public BigDecimal calculateMonthlyRevenue(String country, int month, int year) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        BigDecimal total = revenueRepository.sumRevenueByCountryAndDateRange(country, startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Override
    public Map<RevenueType, BigDecimal> getRevenueBreakdown() {
        List<Object[]> results = revenueRepository.sumRevenueByType();
        Map<RevenueType, BigDecimal> breakdown = new HashMap<>();

        for (Object[] result : results) {
            breakdown.put((RevenueType) result[0], (BigDecimal) result[1]);
        }
        return breakdown;
    }

    @Override
    public List<RevenueEntry> getRevenueHistory(LocalDate from, LocalDate to) {
        return revenueRepository.findByDateRecordedBetween(from, to);
    }
}
