package com.banking.core;

import com.banking.core.entity.Account;
import com.banking.core.entity.Customer;
import com.banking.core.entity.Transaction;
import com.banking.core.entity.TransactionType;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.CustomerRepository;
import com.banking.core.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class EntityMappingTest {

        @Autowired
        private CustomerRepository customerRepository;

        @Autowired
        private AccountRepository accountRepository;

        @Autowired
        private TransactionRepository transactionRepository;

        @Test
        public void testEntityMapping() {
                Customer customer = Customer.builder()
                                .firstName("John")
                                .lastName("Doe")
                                .email("john.doe@example.com")
                                .build();
                customer = customerRepository.save(customer);

                assertThat(customer.getId()).isNotNull();

                Account account = Account.builder()
                                .iban("FR761234567890123456789012345")
                                .balance(BigDecimal.ZERO)
                                .currency("EUR")
                                .customer(customer)
                                .build();
                account = accountRepository.save(account);

                assertThat(account.getId()).isNotNull();
                assertThat(account.getCustomer()).isEqualTo(customer);

                Transaction transaction = Transaction.builder()
                                .account(account)
                                .amount(new BigDecimal("100.00"))
                                .type(TransactionType.DEPOSIT)
                                .reference("Initial Deposit")
                                .build();
                transaction = transactionRepository.save(transaction);

                assertThat(transaction.getId()).isNotNull();
                assertThat(transaction.getAccount()).isEqualTo(account);
        }
}
