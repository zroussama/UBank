package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.Card;
import com.banking.core.entity.CardType;
import com.banking.core.entity.Customer;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private CardService cardService;

    private Card testCard;
    private Account testAccount;

    @BeforeEach
    void setUp() {
        Customer customer = Customer.builder()
                .firstName("Test")
                .lastName("User")
                .email("test@example.com")
                .build();
        customer.setId(1L);

        testAccount = Account.builder()
                .customer(customer)
                .iban("TN5912345678901234567890")
                .balance(BigDecimal.valueOf(1000))
                .currency("TND")
                .build();
        testAccount.setId(1L);

        testCard = Card.builder()
                .account(testAccount)
                .cardNumber("1234567890123456")
                .cardType(CardType.DEBIT)
                .expiryDate(LocalDate.now().plusYears(3))
                .cvv("123")
                .build();
        testCard.setId(1L);
    }

    @Test
    void createCard_Success() {
        // Arrange
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(cardRepository.findByCardNumber("1234567890123456")).thenReturn(Optional.empty());
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        // Act
        Card result = cardService.createCard(1L, "1234567890123456", CardType.DEBIT);

        // Assert
        assertNotNull(result);
        assertEquals("1234567890123456", result.getCardNumber());
        assertEquals(CardType.DEBIT, result.getCardType());
        verify(cardRepository, times(1)).save(any(Card.class));
    }

    @Test
    void createCard_AccountNotFound_ThrowsException() {
        // Arrange
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            cardService.createCard(999L, "1234567890123456", CardType.DEBIT);
        });
        assertTrue(exception.getMessage().contains("not found"));
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void createCard_DuplicateCardNumber_ThrowsException() {
        // Arrange
        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(cardRepository.findByCardNumber("1234567890123456")).thenReturn(Optional.of(testCard));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            cardService.createCard(1L, "1234567890123456", CardType.DEBIT);
        });
        assertTrue(exception.getMessage().contains("already exists"));
        verify(cardRepository, never()).save(any(Card.class));
    }

    @Test
    void getCard_Found() {
        // Arrange
        when(cardRepository.findByCardNumber("1234567890123456")).thenReturn(Optional.of(testCard));

        // Act
        Card result = cardService.getCard("1234567890123456");

        // Assert
        assertNotNull(result);
        assertEquals("1234567890123456", result.getCardNumber());
        assertEquals(CardType.DEBIT, result.getCardType());
    }

    @Test
    void getCard_NotFound_ThrowsException() {
        // Arrange
        when(cardRepository.findByCardNumber("9999999999999999")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            cardService.getCard("9999999999999999");
        });
        assertTrue(exception.getMessage().contains("not found"));
    }

    @Test
    void getCardsByAccount_Success() {
        // Arrange
        Card card2 = Card.builder()
                .account(testAccount)
                .cardNumber("9876543210987654")
                .cardType(CardType.CREDIT)
                .expiryDate(LocalDate.now().plusYears(2))
                .cvv("456")
                .build();
        when(cardRepository.findByAccountId(1L)).thenReturn(Arrays.asList(testCard, card2));

        // Act
        List<Card> results = cardService.getCardsByAccount(1L);

        // Assert
        assertNotNull(results);
        assertEquals(2, results.size());
        verify(cardRepository, times(1)).findByAccountId(1L);
    }

    @Test
    void getCardsByAccount_EmptyList() {
        // Arrange
        when(cardRepository.findByAccountId(999L)).thenReturn(Arrays.asList());

        // Act
        List<Card> results = cardService.getCardsByAccount(999L);

        // Assert
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }
}
