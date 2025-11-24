package com.banking.core;

import com.banking.core.entity.*;
import com.banking.core.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class DomainExpansionTest {

        @Autowired
        private CustomerRepository customerRepository;

        @Autowired
        private AccountRepository accountRepository;

        @Autowired
        private BankBranchRepository bankBranchRepository;

        @Autowired
        private CardRepository cardRepository;

        @Test
        public void testDomainExpansion() {
                // Create Branch
                BankBranch branch = BankBranch.builder()
                                .branchCode("BR001")
                                .name("Main Branch")
                                .address("123 Main St")
                                .build();
                branch = bankBranchRepository.save(branch);
                assertThat(branch.getId()).isNotNull();

                // Create Customer
                Customer customer = Customer.builder()
                                .firstName("Jane")
                                .lastName("Doe")
                                .email("jane.doe@example.com")
                                .build();
                customer = customerRepository.save(customer);

                // Create Account linked to Branch
                Account account = Account.builder()
                                .iban("FR761234567890123456789012346")
                                .balance(BigDecimal.ZERO)
                                .currency("EUR")
                                .customer(customer)
                                .branch(branch)
                                .build();
                account = accountRepository.save(account);

                assertThat(account.getId()).isNotNull();
                assertThat(account.getBranch()).isEqualTo(branch);

                // Create Card linked to Account
                Card card = Card.builder()
                                .cardNumber("1234567890123456")
                                .expiryDate(LocalDate.of(2025, 12, 31))
                                .cvv("123")
                                .pin("1234")
                                .status(CardStatus.ACTIVE)
                                .cardType(CardType.DEBIT_CLASSIC)
                                .account(account)
                                .build();
                card = cardRepository.save(card);

                assertThat(card.getId()).isNotNull();
                assertThat(card.getAccount()).isEqualTo(account);
        }
}
