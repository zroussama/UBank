package com.banking.core.service;

import java.math.BigDecimal;

public interface IFXService {

    /**
     * Get exchange rate for currency pair
     * 
     * @param fromCurrency source currency code
     * @param toCurrency   target currency code
     * @return exchange rate
     */
    BigDecimal getRate(String fromCurrency, String toCurrency);

    /**
     * Convert amount from one currency to another
     * 
     * @param fromCurrency source currency
     * @param toCurrency   target currency
     * @param amount       amount to convert
     * @return converted amount
     */
    BigDecimal convert(String fromCurrency, String toCurrency, BigDecimal amount);

    /**
     * Update exchange rate (admin only)
     * 
     * @param currencyPair currency pair (e.g., "USD/EUR")
     * @param rate         new exchange rate
     */
    void updateRate(String currencyPair, BigDecimal rate);
}
