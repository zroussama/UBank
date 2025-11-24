package com.banking.core.service.impl;

import com.banking.core.entity.*;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.ChequeBookRequestRepository;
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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Cheque Book Service Tests")
class ChequeBookServiceTest {

    @Mock
    private ChequeBookRequestRepository chequeBookRequestRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CredibilityService credibilityService;

    @InjectMocks
    private ChequeBookService chequeBookService;

    private Account eligibleAccount;
    private Account ineligibleAccount;
    private Account savingsAccount;

    @BeforeEach
    void setUp() {
        eligibleAccount = Account.builder()
                .id(1L)
                .iban("TN5912345678901234567890")
                .balance(new BigDecimal("1000.00"))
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
                .accountType(AccountType.CURRENT)
                .createdAt(OffsetDateTime.now().minusMonths(2))
                .build();

        savingsAccount = Account.builder()
                .id(3L)
                .iban("TN5911111111111111111111")
                .balance(new BigDecimal("5000.00"))
                .currency("TND")
                .status(AccountStatus.ACTIVE)
                .accountType(AccountType.SAVINGS)
                .createdAt(OffsetDateTime.now().minusMonths(12))
                .build();
    }

    @Test
    @DisplayName("Request cheque book - eligible account succeeds")
    void requestChequeBook_EligibleAccount_Success() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(eligibleAccount));
        when(credibilityService.calculateScore(eligibleAccount)).thenReturn(85);
        when(credibilityService.isEligible(eligibleAccount)).thenReturn(true);
        when(chequeBookRequestRepository.save(any(ChequeBookRequest.class)))
                .thenReturn(ChequeBookRequest.builder().id(1L).credibilityScore(85).build());

        ChequeBookRequest result = chequeBookService.requestChequeBook(1L);

        assertNotNull(result);
        assertEquals(85, result.getCredibilityScore());
        verify(chequeBookRequestRepository, times(1)).save(any(ChequeBookRequest.class));
    }

    @Test
    @DisplayName("Request cheque book - ineligible account throws exception")
    void requestChequeBook_IneligibleAccount_ThrowsException() {
        when(accountRepository.findById(2L)).thenReturn(Optional.of(ineligibleAccount));
        when(credibilityService.calculateScore(ineligibleAccount)).thenReturn(55);
        when(credibilityService.isEligible(ineligibleAccount)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> chequeBookService.requestChequeBook(2L));

        assertTrue(exception.getMessage().contains("not eligible"));
        verify(chequeBookRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Request cheque book - savings account throws exception")
    void requestChequeBook_SavingsAccount_ThrowsException() {
        when(accountRepository.findById(3L)).thenReturn(Optional.of(savingsAccount));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> chequeBookService.requestChequeBook(3L));

        assertTrue(exception.getMessage().contains("Only current accounts"));
        verify(chequeBookRequestRepository, never()).save(any());
    }

    @Test
    @DisplayName("Request cheque book - account not found throws exception")
    void requestChequeBook_AccountNotFound_ThrowsException() {
        when(accountRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> chequeBookService.requestChequeBook(999L));

        assertTrue(exception.getMessage().contains("Account not found"));
    }

    @Test
    @DisplayName("Process request - approve pending request succeeds")
    void processRequest_ApprovePending_Success() {
        ChequeBookRequest request = ChequeBookRequest.builder()
                .id(1L)
                .account(eligibleAccount)
                .status(RequestStatus.PENDING)
                .credibilityScore(85)
                .build();

        when(chequeBookRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(chequeBookRequestRepository.save(any(ChequeBookRequest.class))).thenReturn(request);

        ChequeBookRequest result = chequeBookService.processRequest(1L, true, "admin", null);

        assertEquals(RequestStatus.APPROVED, result.getStatus());
        assertEquals("admin", result.getProcessedBy());
        assertNotNull(result.getProcessedAt());
    }

    @Test
    @DisplayName("Process request - reject pending request succeeds")
    void processRequest_RejectPending_Success() {
        ChequeBookRequest request = ChequeBookRequest.builder()
                .id(1L)
                .account(eligibleAccount)
                .status(RequestStatus.PENDING)
                .credibilityScore(85)
                .build();

        when(chequeBookRequestRepository.findById(1L)).thenReturn(Optional.of(request));
        when(chequeBookRequestRepository.save(any(ChequeBookRequest.class))).thenReturn(request);

        ChequeBookRequest result = chequeBookService.processRequest(
                1L, false, "admin", "Insufficient documentation");

        assertEquals(RequestStatus.REJECTED, result.getStatus());
        assertEquals("Insufficient documentation", result.getRejectionReason());
    }

    @Test
    @DisplayName("Process request - already processed throws exception")
    void processRequest_AlreadyProcessed_ThrowsException() {
        ChequeBookRequest request = ChequeBookRequest.builder()
                .id(1L)
                .status(RequestStatus.APPROVED)
                .build();

        when(chequeBookRequestRepository.findById(1L)).thenReturn(Optional.of(request));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> chequeBookService.processRequest(1L, true, "admin", null));

        assertTrue(exception.getMessage().contains("already processed"));
    }

    @Test
    @DisplayName("Get requests by account - returns requests")
    void getRequestsByAccount_ValidAccount_ReturnsRequests() {
        List<ChequeBookRequest> requests = Arrays.asList(
                ChequeBookRequest.builder().id(1L).build(),
                ChequeBookRequest.builder().id(2L).build());

        when(chequeBookRequestRepository.findByAccountId(1L)).thenReturn(requests);

        List<ChequeBookRequest> result = chequeBookService.getRequestsByAccount(1L);

        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("Get pending requests - returns pending only")
    void getPendingRequests_ReturnsPendingOnly() {
        List<ChequeBookRequest> pending = Arrays.asList(
                ChequeBookRequest.builder().id(1L).status(RequestStatus.PENDING).build(),
                ChequeBookRequest.builder().id(2L).status(RequestStatus.PENDING).build());

        when(chequeBookRequestRepository.findByStatus(RequestStatus.PENDING)).thenReturn(pending);

        List<ChequeBookRequest> result = chequeBookService.getPendingRequests();

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(r -> r.getStatus() == RequestStatus.PENDING));
    }
}
