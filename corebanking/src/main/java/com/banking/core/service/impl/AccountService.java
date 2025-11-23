package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.Customer;
import com.banking.core.entity.Transaction;
import com.banking.core.entity.TransactionType;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.CustomerRepository;
import com.banking.core.repository.TransactionRepository;
import com.banking.core.service.IAccountService;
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
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(account)
                .amount(amount)
                .transactionType(TransactionType.DEPOSIT)
                .reference("Deposit to " + iban)
                .build();
        transactionRepository.save(transaction);

        return account.getBalance();
    }

    @Override
    @Transactional
    public BigDecimal withdraw(String iban, BigDecimal amount) {
        Account account = getAccount(iban);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(account)
                .amount(amount)
                .transactionType(TransactionType.WITHDRAWAL)
                .reference("Withdrawal from " + iban)
                .build();
        transactionRepository.save(transaction);

        return account.getBalance();
    }

    @Override
    @Transactional
    public void transfer(String fromIban, String toIban, BigDecimal amount) {
        withdraw(fromIban, amount);
        deposit(toIban, amount);

        // Optionally update transaction references or create a transfer transaction
        // record
        // For now, we rely on the individual withdraw/deposit transactions
    }

    @Override
    public Account getAccount(String iban) {
        return accountRepository.findByIban(iban)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    @Override
    public List<Account> getAccountsByCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }
}
