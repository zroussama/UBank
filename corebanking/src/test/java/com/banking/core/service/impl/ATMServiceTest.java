package com.banking.core.service.impl;

import com.banking.core.dto.CardTransactionDto;
import com.banking.core.entity.*;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.CardRepository;
import com.banking.core.repository.CardTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ATMServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CardTransactionRepository cardTransactionRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ATMService atmService;

    private Card testCard;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        testAccount = Account.builder()
                .id(1L)
                .balance(new BigDecimal("1000.00"))
                .build();

        testCard = Card.builder()
                .id(1L)
                .account(testAccount)
                .cardNumber("4000000000000000")
                .status(CardStatus.ACTIVE)
                .expiryDate(LocalDate.now().plusYears(1))
                .dailyWithdrawalLimit(new BigDecimal("2000.00"))
                .pin("encodedPin")
                .build();
    }

    @Test
    @DisplayName("Withdraw - success")
    void withdraw_Success() {
        // Arrange
        CardTransactionDto dto = new CardTransactionDto();
        dto.setCardNumber("4000000000000000");
        dto.setPin("1234");
        dto.setAmount(new BigDecimal("100.00"));

        when(cardRepository.findByCardNumber(anyString())).thenReturn(Optional.of(testCard));
        when(passwordEncoder.matches("1234", "encodedPin")).thenReturn(true);
        when(cardTransactionRepository.save(any(CardTransaction.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        CardTransaction transaction = atmService.withdraw(dto);

        // Assert
        assertNotNull(transaction);
        assertEquals("SUCCESS", transaction.getStatus());
        assertEquals(new BigDecimal("900.00"), testAccount.getBalance());
    }

    @Test
    @DisplayName("Withdraw - insufficient funds")
    void withdraw_InsufficientFunds() {
        // Arrange
        CardTransactionDto dto = new CardTransactionDto();
        dto.setCardNumber("4000000000000000");
        dto.setPin("1234");
        dto.setAmount(new BigDecimal("2000.00")); // More than balance

        when(cardRepository.findByCardNumber(anyString())).thenReturn(Optional.of(testCard));
        when(passwordEncoder.matches("1234", "encodedPin")).thenReturn(true);

        // Act & Assert
        assertThrows(RuntimeException.class, () -> atmService.withdraw(dto));
    }
}
