package com.banking.core.service.impl;

import com.banking.core.entity.FXRate;
import com.banking.core.repository.FXRateRepository;
import com.banking.core.service.IFXService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Slf4j
public class FXService implements IFXService {

    private final FXRateRepository fxRateRepository;

    @Override
    public BigDecimal getRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return BigDecimal.ONE;
        }

        String currencyPair = fromCurrency + "/" + toCurrency;
        FXRate fxRate = fxRateRepository.findByCurrencyPair(currencyPair)
                .orElseThrow(() -> new RuntimeException("Exchange rate not found for " + currencyPair));

        log.info("Retrieved FX rate for {}: {}", currencyPair, fxRate.getRate());
        return fxRate.getRate();
    }

    @Override
    public BigDecimal convert(String fromCurrency, String toCurrency, BigDecimal amount) {
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }

        BigDecimal rate = getRate(fromCurrency, toCurrency);
        BigDecimal convertedAmount = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);

        log.info("Converted {} {} to {} {}", amount, fromCurrency, convertedAmount, toCurrency);
        return convertedAmount;
    }

    @Override
    @Transactional
    public void updateRate(String currencyPair, BigDecimal rate) {
        FXRate fxRate = fxRateRepository.findByCurrencyPair(currencyPair)
                .orElse(FXRate.builder()
                        .currencyPair(currencyPair)
                        .build());

        fxRate.setRate(rate);
        fxRateRepository.save(fxRate);

        log.info("Updated FX rate for {}: {}", currencyPair, rate);
    }
}
