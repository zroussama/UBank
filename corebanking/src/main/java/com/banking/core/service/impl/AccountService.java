package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.Customer;
import com.banking.core.entity.Transaction;
import com.banking.core.entity.TransactionCategory;
import com.banking.core.entity.TransactionType;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.CustomerRepository;
import com.banking.core.repository.TransactionRepository;
import com.banking.core.service.IAccountService;
import com.banking.core.service.IBusinessRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService implements IAccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final IBusinessRuleService businessRuleService;

    @Override
    @Transactional
    public Account createAccount(Long customerId, String iban, BigDecimal balance, String currency) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        if (accountRepository.findByIban(iban).isPresent()) {
            throw new RuntimeException("Account with IBAN " + iban + " already exists");
        }

        Account account = Account.builder()
                .customer(customer)
                .iban(iban)
                .balance(balance)
                .currency(currency)
                .build();

        return accountRepository.save(account);
    }

    @Override
    @Transactional
    public BigDecimal deposit(String iban, BigDecimal amount) {
        Account account = getAccount(iban);

        // Validate account status
        businessRuleService.validateAccountStatus(account);

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(account)
                .amount(amount)
                .type(TransactionType.DEPOSIT)
                .category(TransactionCategory.DEPOSIT)
                .reference("Deposit to " + iban)
                .build();
        transactionRepository.save(transaction);

        return account.getBalance();
    }

    @Override
    @Transactional
    public BigDecimal withdraw(String iban, BigDecimal amount) {
        Account account = getAccount(iban);

        // Validate account status
        businessRuleService.validateAccountStatus(account);

        // Validate transfer amount
        businessRuleService.validateTransferAmount(amount);

        // Validate sufficient balance
        businessRuleService.validateSufficientBalance(account, amount);

        // Validate daily limit
        businessRuleService.validateDailyLimit(account, amount);

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(account)
                .amount(amount)
                .type(TransactionType.WITHDRAWAL)
                .category(TransactionCategory.WITHDRAWAL)
                .reference("Withdrawal from " + iban)
                .build();
        transactionRepository.save(transaction);

        return account.getBalance();
    }

    @Override
    @Transactional
    public void transfer(String fromIban, String toIban, BigDecimal amount) {
        Account fromAccount = getAccount(fromIban);
        Account toAccount = getAccount(toIban);

        // Validate from account status
        businessRuleService.validateAccountStatus(fromAccount);

        // Validate to account status
        businessRuleService.validateAccountStatus(toAccount);

        // Validate transfer amount
        businessRuleService.validateTransferAmount(amount);

        // Validate sufficient balance
        businessRuleService.validateSufficientBalance(fromAccount, amount);

        // Validate daily limit
        businessRuleService.validateDailyLimit(fromAccount, amount);

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction debitTransaction = Transaction.builder()
                .account(fromAccount)
                .amount(amount)
                .type(TransactionType.TRANSFER)
                .category(TransactionCategory.TRANSFER)
                .reference("Transfer to " + toIban)
                .build();

        Transaction creditTransaction = Transaction.builder()
                .account(toAccount)
                .amount(amount)
                .type(TransactionType.TRANSFER)
                .category(TransactionCategory.TRANSFER)
                .reference("Transfer from " + fromIban)
                .build();

        transactionRepository.save(debitTransaction);
        transactionRepository.save(creditTransaction);
    }

    @Override
    public Account getAccount(String iban) {
        return accountRepository.findByIban(iban)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    @Override
    public Account getAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    @Override
    public List<Account> getAccountsByCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }
}
