package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.Customer;
import com.banking.core.entity.Transaction;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.CustomerRepository;
import com.banking.core.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createAccount_Success() {
        Customer customer = new Customer();
        customer.setId(1L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(accountRepository.findByIban("IBAN123")).thenReturn(Optional.empty());
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArguments()[0]);

        Account account = accountService.createAccount(1L, "IBAN123", BigDecimal.TEN, "USD");

        assertNotNull(account);
        assertEquals("IBAN123", account.getIban());
        assertEquals(BigDecimal.TEN, account.getBalance());
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void deposit_Success() {
        Account account = new Account();
        account.setIban("IBAN123");
        account.setBalance(BigDecimal.ZERO);
        when(accountRepository.findByIban("IBAN123")).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArguments()[0]);

        BigDecimal newBalance = accountService.deposit("IBAN123", BigDecimal.TEN);

        assertEquals(BigDecimal.TEN, newBalance);
        verify(transactionRepository).save(any(Transaction.class));
    }
}
