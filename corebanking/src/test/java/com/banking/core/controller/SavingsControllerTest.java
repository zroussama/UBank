package com.banking.core.controller;

import com.banking.core.dto.SavingsAccountDto;
import com.banking.core.dto.SavingsDepositDto;
import com.banking.core.dto.SavingsWithdrawalDto;
import com.banking.core.entity.SavingsAccount;
import com.banking.core.entity.SavingsAccountType;
import com.banking.core.entity.SavingsTransaction;
import com.banking.core.service.IInterestService;
import com.banking.core.service.ISavingsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SavingsControllerTest {

    @Mock
    private ISavingsService savingsService;

    @Mock
    private IInterestService interestService;

    @InjectMocks
    private SavingsController savingsController;

    private SavingsAccount testAccount;

    @BeforeEach
    void setUp() {
        testAccount = SavingsAccount.builder()
                .id(1L)
                .customerId(1L)
                .accountNumber("SAV-001")
                .balance(new BigDecimal("1000.00"))
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Create account - success")
    void createAccount_Success() {
        // Arrange
        SavingsAccountDto dto = new SavingsAccountDto();
        dto.setAccountType(SavingsAccountType.SAVINGS);

        when(savingsService.createSavingsAccount(eq(1L), any(SavingsAccountDto.class))).thenReturn(testAccount);

        // Act
        ResponseEntity<SavingsAccount> response = savingsController.createAccount(1L, dto);

        // Assert
        assertNotNull(response.getBody());
        assertEquals(200, response.getStatusCode().value());
        verify(savingsService).createSavingsAccount(eq(1L), any(SavingsAccountDto.class));
    }

    @Test
    @DisplayName("Deposit - success")
    void deposit_Success() {
        // Arrange
        SavingsDepositDto dto = new SavingsDepositDto();
        dto.setAmount(new BigDecimal("500"));
        dto.setNotes("Test");

        when(savingsService.deposit(1L, dto.getAmount(), dto.getNotes())).thenReturn(testAccount);

        // Act
        ResponseEntity<SavingsAccount> response = savingsController.deposit(1L, dto);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        verify(savingsService).deposit(1L, dto.getAmount(), dto.getNotes());
    }

    @Test
    @DisplayName("Withdraw - success")
    void withdraw_Success() {
        // Arrange
        SavingsWithdrawalDto dto = new SavingsWithdrawalDto();
        dto.setAmount(new BigDecimal("200"));
        dto.setNotes("Test");

        when(savingsService.withdraw(1L, dto.getAmount(), dto.getNotes())).thenReturn(testAccount);

        // Act
        ResponseEntity<SavingsAccount> response = savingsController.withdraw(1L, dto);

        // Assert
        assertEquals(200, response.getStatusCode().value());
        verify(savingsService).withdraw(1L, dto.getAmount(), dto.getNotes());
    }

    @Test
    @DisplayName("Get transaction history - success")
    void getTransactionHistory_Success() {
        // Arrange
        when(savingsService.getTransactionHistory(1L)).thenReturn(Arrays.asList(new SavingsTransaction()));

        // Act
        ResponseEntity<List<SavingsTransaction>> response = savingsController.getTransactionHistory(1L);

        // Assert
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }
}
