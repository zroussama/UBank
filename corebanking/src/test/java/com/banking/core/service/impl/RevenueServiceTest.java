package com.banking.core.service.impl;

import com.banking.core.entity.RevenueEntry;
import com.banking.core.entity.RevenueType;
import com.banking.core.repository.RevenueRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RevenueServiceTest {

    @Mock
    private RevenueRepository revenueRepository;

    @InjectMocks
    private RevenueService revenueService;

    @Test
    @DisplayName("Record revenue - success")
    void recordRevenue_Success() {
        RevenueEntry entry = RevenueEntry.builder()
                .id(1L)
                .amount(new BigDecimal("10.00"))
                .type(RevenueType.TRANSACTION_FEE)
                .build();

        when(revenueRepository.save(any(RevenueEntry.class))).thenReturn(entry);

        RevenueEntry result = revenueService.recordRevenue(1L, 100L, RevenueType.TRANSACTION_FEE,
                new BigDecimal("10.00"), "TND", "TUNISIA");

        assertNotNull(result);
        assertEquals(new BigDecimal("10.00"), result.getAmount());
        verify(revenueRepository, times(1)).save(any(RevenueEntry.class));
    }

    @Test
    @DisplayName("Calculate monthly revenue - success")
    void calculateMonthlyRevenue_Success() {
        when(revenueRepository.sumRevenueByCountryAndDateRange(anyString(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new BigDecimal("1000.00"));

        BigDecimal total = revenueService.calculateMonthlyRevenue("TUNISIA", 11, 2025);

        assertEquals(new BigDecimal("1000.00"), total);
    }

    @Test
    @DisplayName("Get revenue breakdown - success")
    void getRevenueBreakdown_Success() {
        Object[] row = { RevenueType.TRANSACTION_FEE, new BigDecimal("500.00") };
        List<Object[]> results = Collections.singletonList(row);

        when(revenueRepository.sumRevenueByType()).thenReturn(results);

        Map<RevenueType, BigDecimal> breakdown = revenueService.getRevenueBreakdown();

        assertEquals(1, breakdown.size());
        assertEquals(new BigDecimal("500.00"), breakdown.get(RevenueType.TRANSACTION_FEE));
    }
}
