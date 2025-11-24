package com.banking.core.service.impl;

import com.banking.core.entity.FXRate;
import com.banking.core.repository.FXRateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FX Service Tests")
class FXServiceTest {

    @Mock
    private FXRateRepository fxRateRepository;

    @InjectMocks
    private FXService fxService;

    private FXRate tndEurRate;

    @BeforeEach
    void setUp() {
        tndEurRate = FXRate.builder()
                .id(1L)
                .currencyPair("TND/EUR")
                .rate(new BigDecimal("0.30581"))
                .build();
    }

    @Test
    @DisplayName("Get rate for valid currency pair - returns rate")
    void getRate_ValidPair_ReturnsRate() {
        when(fxRateRepository.findByCurrencyPair("TND/EUR")).thenReturn(Optional.of(tndEurRate));

        BigDecimal rate = fxService.getRate("TND", "EUR");

        assertEquals(new BigDecimal("0.30581"), rate);
        verify(fxRateRepository, times(1)).findByCurrencyPair("TND/EUR");
    }

    @Test
    @DisplayName("Get rate for same currency - returns 1")
    void getRate_SameCurrency_ReturnsOne() {
        BigDecimal rate = fxService.getRate("TND", "TND");

        assertEquals(BigDecimal.ONE, rate);
        verify(fxRateRepository, never()).findByCurrencyPair(any());
    }

    @Test
    @DisplayName("Get rate for unknown pair - throws exception")
    void getRate_UnknownPair_ThrowsException() {
        when(fxRateRepository.findByCurrencyPair("XXX/YYY")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> fxService.getRate("XXX", "YYY"));

        assertTrue(exception.getMessage().contains("Exchange rate not found"));
    }

    @Test
    @DisplayName("Convert amount with valid rate - returns converted amount")
    void convert_ValidRate_ReturnsConvertedAmount() {
        when(fxRateRepository.findByCurrencyPair("TND/EUR")).thenReturn(Optional.of(tndEurRate));

        BigDecimal converted = fxService.convert("TND", "EUR", new BigDecimal("1000.00"));

        assertEquals(new BigDecimal("305.81"), converted);
    }

    @Test
    @DisplayName("Convert same currency - returns same amount")
    void convert_SameCurrency_ReturnsSameAmount() {
        BigDecimal amount = new BigDecimal("1000.00");
        BigDecimal converted = fxService.convert("TND", "TND", amount);

        assertEquals(amount, converted);
    }

    @Test
    @DisplayName("Update existing rate - updates successfully")
    void updateRate_ExistingPair_UpdatesSuccessfully() {
        when(fxRateRepository.findByCurrencyPair("TND/EUR")).thenReturn(Optional.of(tndEurRate));
        when(fxRateRepository.save(any(FXRate.class))).thenReturn(tndEurRate);

        fxService.updateRate("TND/EUR", new BigDecimal("0.31000"));

        verify(fxRateRepository, times(1)).save(any(FXRate.class));
    }

    @Test
    @DisplayName("Update new rate - creates new record")
    void updateRate_NewPair_CreatesNewRecord() {
        when(fxRateRepository.findByCurrencyPair("USD/GBP")).thenReturn(Optional.empty());
        when(fxRateRepository.save(any(FXRate.class))).thenReturn(new FXRate());

        fxService.updateRate("USD/GBP", new BigDecimal("0.79000"));

        verify(fxRateRepository, times(1)).save(any(FXRate.class));
    }
}
