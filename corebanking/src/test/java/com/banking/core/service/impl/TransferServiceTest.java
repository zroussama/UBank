package com.banking.core.service.impl;

import com.banking.core.entity.*;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.InterbankTransferRepository;
import com.banking.core.service.IAccountService;
import com.banking.core.service.IBusinessRuleService;
import com.banking.core.service.IRevenueService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Transfer Service Tests")
class TransferServiceTest {

        @Mock
        private IAccountService accountService;

        @Mock
        private IBusinessRuleService businessRuleService;

        @Mock
        private FXService fxService;

        @Mock
        private AccountRepository accountRepository;

        @Mock
        private InterbankTransferRepository interbankTransferRepository;

        @Mock
        private IRevenueService revenueService;

        @Mock
        private MfaService mfaService;

        @Mock
        private AuditService auditService;

        @InjectMocks
        private TransferService transferService;

        private Account fromAccount;
        private Account toAccount;

        @BeforeEach
        void setUp() {
                fromAccount = Account.builder()
                                .id(1L)
                                .iban("TN5912345678901234567890")
                                .balance(new BigDecimal("5000.00"))
                                .currency("TND")
                                .status(AccountStatus.ACTIVE)
                                .build();

                toAccount = Account.builder()
                                .id(2L)
                                .iban("TN5998765432109876543210")
                                .balance(new BigDecimal("1000.00"))
                                .currency("TND")
                                .status(AccountStatus.ACTIVE)
                                .build();
        }

        @Test
        @DisplayName("Same bank transfer - successful")
        void transferSameBank_ValidTransfer_Success() {
                doNothing().when(accountService).transfer(anyString(), anyString(), any(BigDecimal.class));

                assertDoesNotThrow(() -> transferService.transferSameBank(
                                "TN5912345678901234567890",
                                "TN5998765432109876543210",
                                new BigDecimal("500.00"),
                                "Payment"));

                verify(accountService, times(1)).transfer(anyString(), anyString(), any(BigDecimal.class));
        }

        @Test
        @DisplayName("Interbank transfer - same currency successful")
        void transferInterbank_SameCurrency_Success() {
                when(accountService.getAccount(anyString())).thenReturn(fromAccount);
                doNothing().when(businessRuleService).validateAccountStatus(any(Account.class));
                doNothing().when(businessRuleService).validateTransferAmount(any(BigDecimal.class));
                doNothing().when(businessRuleService).validateSufficientBalance(any(Account.class),
                                any(BigDecimal.class));
                doNothing().when(businessRuleService).validateDailyLimit(any(Account.class), any(BigDecimal.class));
                when(accountRepository.save(any(Account.class))).thenReturn(fromAccount);
                when(interbankTransferRepository.save(any(InterbankTransfer.class)))
                                .thenReturn(InterbankTransfer.builder().id(1L).referenceNumber("IBT-2025-12345")
                                                .build());

                InterbankTransfer result = transferService.transferInterbank(
                                "TN5912345678901234567890",
                                "FR7612345678901234567890123",
                                "BNPAFRPP",
                                new BigDecimal("1000.00"),
                                "TND",
                                "International payment",
                                null);

                assertNotNull(result);
                assertNotNull(result.getReferenceNumber());
                verify(interbankTransferRepository, times(1)).save(any(InterbankTransfer.class));
        }

        @Test
        @DisplayName("Interbank transfer - with FX conversion")
        void transferInterbank_WithFXConversion_Success() {
                when(accountService.getAccount(anyString())).thenReturn(fromAccount);
                when(fxService.convert(anyString(), anyString(), any(BigDecimal.class)))
                                .thenReturn(new BigDecimal("3270.00"));
                doNothing().when(businessRuleService).validateAccountStatus(any(Account.class));
                doNothing().when(businessRuleService).validateTransferAmount(any(BigDecimal.class));
                doNothing().when(businessRuleService).validateSufficientBalance(any(Account.class),
                                any(BigDecimal.class));
                doNothing().when(businessRuleService).validateDailyLimit(any(Account.class), any(BigDecimal.class));
                when(accountRepository.save(any(Account.class))).thenReturn(fromAccount);
                when(interbankTransferRepository.save(any(InterbankTransfer.class)))
                                .thenReturn(InterbankTransfer.builder().id(1L).referenceNumber("IBT-2025-12345")
                                                .build());

                InterbankTransfer result = transferService.transferInterbank(
                                "TN5912345678901234567890",
                                "FR7612345678901234567890123",
                                "BNPAFRPP",
                                new BigDecimal("1000.00"),
                                "EUR",
                                "International payment",
                                null);

                assertNotNull(result);
                verify(fxService, times(1)).convert(anyString(), anyString(), any(BigDecimal.class));
        }

        @Test
        @DisplayName("Get transfer history - returns transfers")
        void getTransferHistory_ValidIban_ReturnsTransfers() {
                List<InterbankTransfer> sent = new ArrayList<>();
                sent.add(InterbankTransfer.builder().id(1L).fromIban("TN5912345678901234567890").build());

                List<InterbankTransfer> received = new ArrayList<>();
                received.add(InterbankTransfer.builder().id(2L).toIban("TN5912345678901234567890").build());

                when(interbankTransferRepository.findByFromIban(anyString())).thenReturn(sent);
                when(interbankTransferRepository.findByToIban(anyString())).thenReturn(received);

                List<InterbankTransfer> result = transferService.getTransferHistory("TN5912345678901234567890");

                assertEquals(2, result.size());
        }

        @Test
        @DisplayName("Get transfer by reference - found")
        void getTransferByReference_ValidReference_ReturnsTransfer() {
                InterbankTransfer transfer = InterbankTransfer.builder()
                                .id(1L)
                                .referenceNumber("IBT-2025-12345")
                                .build();

                when(interbankTransferRepository.findByReferenceNumber("IBT-2025-12345"))
                                .thenReturn(Optional.of(transfer));

                InterbankTransfer result = transferService.getTransferByReference("IBT-2025-12345");

                assertNotNull(result);
                assertEquals("IBT-2025-12345", result.getReferenceNumber());
        }

        @Test
        @DisplayName("Get transfer by reference - not found throws exception")
        void getTransferByReference_NotFound_ThrowsException() {
                when(interbankTransferRepository.findByReferenceNumber("INVALID"))
                                .thenReturn(Optional.empty());

                RuntimeException exception = assertThrows(RuntimeException.class,
                                () -> transferService.getTransferByReference("INVALID"));

                assertTrue(exception.getMessage().contains("Transfer not found"));
        }
}
