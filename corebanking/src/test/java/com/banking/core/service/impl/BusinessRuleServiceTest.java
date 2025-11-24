package com.banking.core.service.impl;

import com.banking.core.config.BusinessRuleConstants;
import com.banking.core.entity.Account;
import com.banking.core.entity.AccountStatus;
import com.banking.core.entity.Transaction;
import com.banking.core.entity.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
// import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Business Rule Service Tests")
class BusinessRuleServiceTest {

    @InjectMocks
    private BusinessRuleService businessRuleService;

    private Account activeAccount;
    private Account frozenAccount;
    private Account closedAccount;

    @BeforeEach
    void setUp() {
        activeAccount = Account.builder()
                .id(1L)
                .iban("TN5912345678901234567890")
                .balance(new BigDecimal("5000.00"))
                .currency("TND")
                .status(AccountStatus.ACTIVE)
                .dailyLimit(new BigDecimal("50000.00"))
                .minimumBalance(new BigDecimal("100.00"))
                .transactions(new ArrayList<>())
                .build();

        frozenAccount = Account.builder()
                .id(2L)
                .iban("TN5998765432109876543210")
                .balance(new BigDecimal("1000.00"))
                .currency("TND")
                .status(AccountStatus.FROZEN)
                .build();

        closedAccount = Account.builder()
                .id(3L)
                .iban("TN5911111111111111111111")
                .balance(BigDecimal.ZERO)
                .currency("TND")
                .status(AccountStatus.CLOSED)
                .build();
    }

    @Test
    @DisplayName("Validate account status - ACTIVE account passes")
    void validateAccountStatus_ActiveAccount_Passes() {
        assertDoesNotThrow(() -> businessRuleService.validateAccountStatus(activeAccount));
    }

    @Test
    @DisplayName("Validate account status - FROZEN account throws exception")
    void validateAccountStatus_FrozenAccount_ThrowsException() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> businessRuleService.validateAccountStatus(frozenAccount));
        assertEquals(BusinessRuleConstants.ERR_ACCOUNT_FROZEN, exception.getMessage());
    }

    @Test
    @DisplayName("Validate account status - CLOSED account throws exception")
    void validateAccountStatus_ClosedAccount_ThrowsException() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> businessRuleService.validateAccountStatus(closedAccount));
        assertEquals(BusinessRuleConstants.ERR_ACCOUNT_CLOSED, exception.getMessage());
    }

    @Test
    @DisplayName("Validate transfer amount - valid amount passes")
    void validateTransferAmount_ValidAmount_Passes() {
        BigDecimal validAmount = new BigDecimal("100.00");
        assertDoesNotThrow(() -> businessRuleService.validateTransferAmount(validAmount));
    }

    @Test
    @DisplayName("Validate transfer amount - amount too small throws exception")
    void validateTransferAmount_TooSmall_ThrowsException() {
        BigDecimal tooSmall = new BigDecimal("0.50");
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> businessRuleService.validateTransferAmount(tooSmall));
        assertEquals(BusinessRuleConstants.ERR_TRANSFER_TOO_SMALL, exception.getMessage());
    }

    @Test
    @DisplayName("Validate transfer amount - amount too large throws exception")
    void validateTransferAmount_TooLarge_ThrowsException() {
        BigDecimal tooLarge = new BigDecimal("15000.00");
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> businessRuleService.validateTransferAmount(tooLarge));
        assertEquals(BusinessRuleConstants.ERR_TRANSFER_TOO_LARGE, exception.getMessage());
    }

    @Test
    @DisplayName("Validate sufficient balance - sufficient balance passes")
    void validateSufficientBalance_SufficientBalance_Passes() {
        BigDecimal amount = new BigDecimal("1000.00");
        assertDoesNotThrow(() -> businessRuleService.validateSufficientBalance(activeAccount, amount));
    }

    @Test
    @DisplayName("Validate sufficient balance - insufficient balance throws exception")
    void validateSufficientBalance_InsufficientBalance_ThrowsException() {
        BigDecimal amount = new BigDecimal("6000.00");
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> businessRuleService.validateSufficientBalance(activeAccount, amount));
        assertEquals(BusinessRuleConstants.ERR_INSUFFICIENT_BALANCE, exception.getMessage());
    }

    @Test
    @DisplayName("Validate sufficient balance - below minimum balance throws exception")
    void validateSufficientBalance_BelowMinimum_ThrowsException() {
        BigDecimal amount = new BigDecimal("4950.00"); // Would leave 50 TND, below 100 minimum
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> businessRuleService.validateSufficientBalance(activeAccount, amount));
        assertEquals(BusinessRuleConstants.ERR_BELOW_MINIMUM_BALANCE, exception.getMessage());
    }

    @Test
    @DisplayName("Validate daily limit - within limit passes")
    void validateDailyLimit_WithinLimit_Passes() {
        BigDecimal amount = new BigDecimal("1000.00");
        assertDoesNotThrow(() -> businessRuleService.validateDailyLimit(activeAccount, amount));
    }

    @Test
    @DisplayName("Validate daily limit - exceeds limit throws exception")
    void validateDailyLimit_ExceedsLimit_ThrowsException() {
        // Add today's transactions
        Transaction t1 = Transaction.builder()
                .amount(new BigDecimal("30000.00"))
                .type(TransactionType.WITHDRAWAL)
                .transactionDate(OffsetDateTime.now())
                .build();
        Transaction t2 = Transaction.builder()
                .amount(new BigDecimal("15000.00"))
                .type(TransactionType.TRANSFER)
                .transactionDate(OffsetDateTime.now())
                .build();

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(t1);
        transactions.add(t2);
        activeAccount.setTransactions(transactions);

        BigDecimal amount = new BigDecimal("10000.00"); // Total would be 55000, exceeds 50000 limit
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> businessRuleService.validateDailyLimit(activeAccount, amount));
        assertEquals(BusinessRuleConstants.ERR_DAILY_LIMIT_EXCEEDED, exception.getMessage());
    }

    @Test
    @DisplayName("Get today transfer total - calculates correctly")
    void getTodayTransferTotal_CalculatesCorrectly() {
        Transaction t1 = Transaction.builder()
                .amount(new BigDecimal("1000.00"))
                .type(TransactionType.WITHDRAWAL)
                .transactionDate(OffsetDateTime.now())
                .build();
        Transaction t2 = Transaction.builder()
                .amount(new BigDecimal("500.00"))
                .type(TransactionType.TRANSFER)
                .transactionDate(OffsetDateTime.now())
                .build();
        Transaction t3 = Transaction.builder()
                .amount(new BigDecimal("200.00"))
                .type(TransactionType.DEPOSIT) // Should not be counted
                .transactionDate(OffsetDateTime.now())
                .build();
        Transaction t4 = Transaction.builder()
                .amount(new BigDecimal("300.00"))
                .type(TransactionType.WITHDRAWAL)
                .transactionDate(OffsetDateTime.now().minusDays(1)) // Yesterday, should not count
                .build();

        List<Transaction> transactions = new ArrayList<>();
        transactions.add(t1);
        transactions.add(t2);
        transactions.add(t3);
        transactions.add(t4);
        activeAccount.setTransactions(transactions);

        BigDecimal total = businessRuleService.getTodayTransferTotal(activeAccount);
        assertEquals(new BigDecimal("1500.00"), total);
    }
}
