package com.banking.core.service;

import com.banking.core.entity.Account;
import java.math.BigDecimal;
import java.util.List;

public interface IAccountService {
    Account createAccount(Long customerId, String iban, BigDecimal balance, String currency);

    BigDecimal deposit(String iban, BigDecimal amount);

    BigDecimal withdraw(String iban, BigDecimal amount);

    void transfer(String fromIban, String toIban, BigDecimal amount);

    Account getAccount(String iban);

    Account getAccount(Long accountId);

    List<Account> getAccountsByCustomer(Long customerId);
}
