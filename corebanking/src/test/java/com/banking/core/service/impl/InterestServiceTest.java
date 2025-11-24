package com.banking.core.service.impl;

import com.banking.core.dto.InterestSimulationDto;
import com.banking.core.entity.*;
import com.banking.core.repository.InterestScheduleRepository;
import com.banking.core.repository.SavingsAccountRepository;
import com.banking.core.repository.SavingsTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterestServiceTest {

    @Mock
    private SavingsAccountRepository savingsAccountRepository;

    @Mock
    private SavingsTransactionRepository savingsTransactionRepository;

    @Mock
    private InterestScheduleRepository interestScheduleRepository;

    @InjectMocks
    private InterestService interestService;

    private SavingsAccount testAccount;

    @BeforeEach
    void setUp() {
        testAccount = SavingsAccount.builder()
                .id(1L)
                .customerId(1L)
                .balance(new BigDecimal("10000.00"))
                .interestRate(new BigDecimal("6.00")) // 6% annual = 0.5% monthly
                .accountType(SavingsAccountType.FIXED_TERM)
                .active(true)
                .minimumBalance(new BigDecimal("50.00"))
                .build();
    }

    @Test
    @DisplayName("Calculate monthly interest - correct calculation")
    void calculateMonthlyInterest_CorrectCalculation() {
        // Arrange
        when(savingsAccountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

        // Act
        BigDecimal interest = interestService.calculateMonthlyInterest(1L);

        // Assert
        // 10000 * (6/12/100) = 10000 * 0.005 = 50.00
        assertEquals(new BigDecimal("50.00"), interest);
    }

    @Test
    @DisplayName("Post interest - updates balance and creates transaction")
    void postInterest_UpdatesBalanceAndCreatesTransaction() {
        // Arrange
        when(savingsAccountRepository.findById(1L)).thenReturn(Optional.of(testAccount));
        when(savingsAccountRepository.save(any(SavingsAccount.class))).thenReturn(testAccount);

        // Act
        interestService.postInterest(1L);

        // Assert
        // Balance should increase by 50.00
        assertEquals(new BigDecimal("10050.00"), testAccount.getBalance());
        verify(savingsTransactionRepository).save(any(SavingsTransaction.class));
        verify(interestScheduleRepository).save(any(InterestSchedule.class));
    }

    @Test
    @DisplayName("Simulate interest - returns correct breakdown")
    void simulateInterest_ReturnsCorrectBreakdown() {
        // Arrange
        when(savingsAccountRepository.findById(1L)).thenReturn(Optional.of(testAccount));

        // Act
        InterestSimulationDto simulation = interestService.simulateInterest(1L, 2);

        // Assert
        assertNotNull(simulation);
        assertEquals(2, simulation.getMonthlyBreakdown().size());

        // Month 1: 10000 * 0.005 = 50.00. End Balance: 10050.00
        assertEquals(new BigDecimal("50.00"), simulation.getMonthlyBreakdown().get(0).getInterestEarned());
        assertEquals(new BigDecimal("10050.00"), simulation.getMonthlyBreakdown().get(0).getEndingBalance());

        // Month 2: 10050 * 0.005 = 50.25. End Balance: 10100.25
        assertEquals(new BigDecimal("50.25"), simulation.getMonthlyBreakdown().get(1).getInterestEarned());
        assertEquals(new BigDecimal("10100.25"), simulation.getMonthlyBreakdown().get(1).getEndingBalance());
    }
}
