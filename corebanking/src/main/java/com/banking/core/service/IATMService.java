package com.banking.core.service;

import com.banking.core.dto.CardTransactionDto;
import com.banking.core.entity.CardTransaction;

import java.math.BigDecimal;

public interface IATMService {
    CardTransaction withdraw(CardTransactionDto transactionDto);

    BigDecimal checkBalance(String cardNumber, String pin);

    CardTransaction deposit(CardTransactionDto transactionDto);
}
