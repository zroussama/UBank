package com.banking.core.service.impl;

import com.banking.core.entity.*;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.ChequeTransactionRepository;
import com.banking.core.service.ICredibilityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Cheque Transaction Service Tests")
class ChequeTransactionServiceTest {

    @Mock
    private ChequeTransactionRepository chequeTransactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ICredibilityService credibilityService;

    @InjectMocks
    private ChequeTransactionService chequeTransactionService;

    private Account eligibleAccount;
    private Account ineligibleAccount;

    @BeforeEach
    void setUp() {
        eligibleAccount = Account.builder()
                .id(1L)
                .iban("TN5912345678901234567890")
                .balance(new BigDecimal("5000.00"))
                .currency("TND")
                .status(AccountStatus.ACTIVE)
                .accountType(AccountType.CURRENT)
                .createdAt(OffsetDateTime.now().minusMonths(12))
                .build();

        ineligibleAccount = Account.builder()
                .id(2L)
                .iban("TN5998765432109876543210")
                .balance(new BigDecimal("100.00"))
                .currency("TND")
                .status(AccountStatus.ACTIVE)
                .accountType(AccountType.SAVINGS)
                .build();
    }

    @Test
    @DisplayName("Register cheque - eligible account succeeds")
    void registerCheque_EligibleAccount_Success() {
        when(accountRepository.findByIban("TN5912345678901234567890"))
                .thenReturn(Optional.of(eligibleAccount));
        when(credibilityService.isEligible(eligibleAccount)).thenReturn(true);
        when(chequeTransactionRepository.findByIssuerIbanAndStatus(anyString(), any()))
                .thenReturn(new ArrayList<>());
        when(chequeTransactionRepository.count()).thenReturn(0L);
        when(chequeTransactionRepository.save(any(ChequeTransaction.class)))
                .thenAnswer(invocation -> {
                    ChequeTransaction cheque = invocation.getArgument(0);
                    cheque.setId(1L);
                    return cheque;
                });

        ChequeTransaction result = chequeTransactionService.registerCheque(
                "CHQ123456",
                "TN5912345678901234567890",
                "TN5998765432109876543210",
                new BigDecimal("1000.00"));

        assertNotNull(result);
        assertEquals("CHQ123456", result.getChequeNumber());
        assertEquals(ChequeStatus.PENDING, result.getStatus());
        assertNotNull(result.getProcessingReference());
        assertTrue(result.getProcessingReference().startsWith("CHQ-"));
        verify(chequeTransactionRepository, times(1)).save(any(ChequeTransaction.class));
    }

    @Test
    @DisplayName("Register cheque - savings account throws exception")
    void registerCheque_SavingsAccount_ThrowsException() {
        when(accountRepository.findByIban("TN5998765432109876543210"))
                .thenReturn(Optional.of(ineligibleAccount));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> chequeTransactionService.registerCheque(
                        "CHQ123456",
                        "TN5998765432109876543210",
                        "TN5912345678901234567890",
                        new BigDecimal("1000.00")));

        assertTrue(exception.getMessage().contains("Only CURRENT accounts"));
    }

    @Test
    @DisplayName("Register cheque - ineligible account throws exception")
    void registerCheque_IneligibleAccount_ThrowsException() {
        when(accountRepository.findByIban("TN5912345678901234567890"))
                .thenReturn(Optional.of(eligibleAccount));
        when(credibilityService.isEligible(eligibleAccount)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> chequeTransactionService.registerCheque(
                        "CHQ123456",
                        "TN5912345678901234567890",
                        "TN5998765432109876543210",
                        new BigDecimal("1000.00")));

        assertTrue(exception.getMessage().contains("not eligible"));
    }

    @Test
    @DisplayName("Register cheque - too many pending throws exception")
    void registerCheque_TooManyPending_ThrowsException() {
        List<ChequeTransaction> pendingCheques = List.of(
                ChequeTransaction.builder().build(),
                ChequeTransaction.builder().build(),
                ChequeTransaction.builder().build());

        when(accountRepository.findByIban("TN5912345678901234567890"))
                .thenReturn(Optional.of(eligibleAccount));
        when(credibilityService.isEligible(eligibleAccount)).thenReturn(true);
        when(chequeTransactionRepository.findByIssuerIbanAndStatus(anyString(), any()))
                .thenReturn(pendingCheques);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> chequeTransactionService.registerCheque(
                        "CHQ123456",
                        "TN5912345678901234567890",
                        "TN5998765432109876543210",
                        new BigDecimal("1000.00")));

        assertTrue(exception.getMessage().contains("Too many pending cheques"));
    }

    @Test
    @DisplayName("Process cheque - sufficient balance succeeds")
    void processCheque_SufficientBalance_Success() {
        ChequeTransaction pendingCheque = ChequeTransaction.builder()
                .id(1L)
                .processingReference("CHQ-2025-000001")
                .issuerIban("TN5912345678901234567890")
                .beneficiaryIban("TN5998765432109876543210")
                .amount(new BigDecimal("1000.00"))
                .status(ChequeStatus.PENDING)
                .build();

        when(chequeTransactionRepository.findByProcessingReference("CHQ-2025-000001"))
                .thenReturn(Optional.of(pendingCheque));
        when(accountRepository.findByIban("TN5912345678901234567890"))
                .thenReturn(Optional.of(eligibleAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(eligibleAccount);
        when(chequeTransactionRepository.save(any(ChequeTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ChequeTransaction result = chequeTransactionService.processCheque("CHQ-2025-000001");

        assertEquals(ChequeStatus.ACCEPTED, result.getStatus());
        assertNotNull(result.getProcessedAt());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    @DisplayName("Process cheque - insufficient balance bounces")
    void processCheque_InsufficientBalance_Bounces() {
        Account poorAccount = Account.builder()
                .iban("TN5912345678901234567890")
                .balance(new BigDecimal("100.00"))
                .status(AccountStatus.ACTIVE)
                .build();

        ChequeTransaction pendingCheque = ChequeTransaction.builder()
                .id(1L)
                .processingReference("CHQ-2025-000001")
                .issuerIban("TN5912345678901234567890")
                .amount(new BigDecimal("1000.00"))
                .status(ChequeStatus.PENDING)
                .build();

        when(chequeTransactionRepository.findByProcessingReference("CHQ-2025-000001"))
                .thenReturn(Optional.of(pendingCheque));
        when(accountRepository.findByIban("TN5912345678901234567890"))
                .thenReturn(Optional.of(poorAccount));
        when(accountRepository.save(any(Account.class))).thenReturn(poorAccount);
        when(chequeTransactionRepository.save(any(ChequeTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ChequeTransaction result = chequeTransactionService.processCheque("CHQ-2025-000001");

        assertEquals(ChequeStatus.BOUNCED, result.getStatus());
        assertEquals("Insufficient funds", result.getReason());
        assertNotNull(result.getProcessedAt());
    }

    @Test
    @DisplayName("Get cheque status - returns cheque")
    void getChequeStatus_ValidReference_ReturnsCheque() {
        ChequeTransaction cheque = ChequeTransaction.builder()
                .processingReference("CHQ-2025-000001")
                .status(ChequeStatus.ACCEPTED)
                .build();

        when(chequeTransactionRepository.findByProcessingReference("CHQ-2025-000001"))
                .thenReturn(Optional.of(cheque));

        ChequeTransaction result = chequeTransactionService.getChequeStatus("CHQ-2025-000001");

        assertNotNull(result);
        assertEquals("CHQ-2025-000001", result.getProcessingReference());
    }

    @Test
    @DisplayName("Get cheque status - not found throws exception")
    void getChequeStatus_NotFound_ThrowsException() {
        when(chequeTransactionRepository.findByProcessingReference("INVALID"))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> chequeTransactionService.getChequeStatus("INVALID"));

        assertTrue(exception.getMessage().contains("Cheque not found"));
    }
}
