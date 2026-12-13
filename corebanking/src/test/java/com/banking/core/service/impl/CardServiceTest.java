package com.banking.core.service.impl;

import com.banking.core.dto.CardApplicationDto;
import com.banking.core.entity.*;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.CardRepository;
import com.banking.core.service.IRevenueService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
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

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private IRevenueService revenueService;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private CardService cardService;

    private Account testAccount;
    private Card testCard;

    @BeforeEach
    void setUp() {
        testAccount = Account.builder()
                .id(1L)
                .status(AccountStatus.ACTIVE)
                .build();

        testCard = Card.builder()
                .id(1L)
                .account(testAccount)
                .cardNumber("4000000000000000")
                .status(CardStatus.ACTIVE)
                .pin("encodedPin")
                .build();
    }

    @Test
    @DisplayName("Issue card - success")
    void issueCard_Success() {
        // Arrange
        CardApplicationDto dto = new CardApplicationDto();
        dto.setAccountId(1L);
        dto.setCardType(CardType.DEBIT_CLASSIC);
        dto.setPin("1234");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(passwordEncoder.encode("1234")).thenReturn("encodedPin");
        when(cardRepository.save(any(Card.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Card card = cardService.issueCard(dto);

        // Assert
        assertNotNull(card);
        assertEquals(CardStatus.ACTIVE, card.getStatus());
        assertEquals(new BigDecimal("2000"), card.getDailyWithdrawalLimit());
    }

    @Test
    @DisplayName("Freeze card - success")
    void freezeCard_Success() {
        // Arrange
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        // Act
        Card card = cardService.freezeCard(1L);

        // Assert
        assertEquals(CardStatus.FROZEN, card.getStatus());
    }

    @Test
    @DisplayName("Change PIN - success")
    void changePin_Success() {
        // Arrange
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(passwordEncoder.matches("1234", "encodedPin")).thenReturn(true);
        when(passwordEncoder.encode("5678")).thenReturn("newEncodedPin");

        // Act
        cardService.changePin(1L, "1234", "5678");

        // Assert
        verify(cardRepository).save(any(Card.class));
    }
}
