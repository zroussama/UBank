package com.banking.core.soap;

import com.banking.core.entity.ChequeStatus;
import com.banking.core.entity.ChequeTransaction;
import com.banking.core.service.IChequeTransactionService;
import com.banking.core.soap.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Cheque Transaction SOAP Endpoint Tests")
class ChequeTransactionEndpointTest {

    @Mock
    private IChequeTransactionService chequeTransactionService;

    @InjectMocks
    private ChequeTransactionEndpoint endpoint;

    private ChequeTransaction mockCheque;

    @BeforeEach
    void setUp() {
        mockCheque = ChequeTransaction.builder()
                .id(1L)
                .chequeNumber("CHQ123456")
                .issuerIban("TN5912345678901234567890")
                .beneficiaryIban("TN5998765432109876543210")
                .amount(new BigDecimal("1000.00"))
                .status(ChequeStatus.PENDING)
                .processingReference("CHQ-2025-000001")
                .transactionDate(OffsetDateTime.now())
                .expectedClearingDate(OffsetDateTime.now().plusDays(2))
                .build();
    }

    @Test
    @DisplayName("Register cheque - success returns response")
    void registerCheque_Success_ReturnsResponse() {
        ChequeRequest request = ChequeRequest.builder()
                .chequeNumber("CHQ123456")
                .issuerIban("TN5912345678901234567890")
                .beneficiaryIban("TN5998765432109876543210")
                .amount(new BigDecimal("1000.00"))
                .build();

        when(chequeTransactionService.registerCheque(any(), any(), any(), any()))
                .thenReturn(mockCheque);

        ChequeResponse response = endpoint.registerCheque(request);

        assertNotNull(response);
        assertEquals("CHQ-2025-000001", response.getReference());
        assertEquals("PENDING", response.getStatus());
        assertTrue(response.getMessage().contains("registered successfully"));
        verify(chequeTransactionService, times(1)).registerCheque(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Register cheque - error returns error response")
    void registerCheque_Error_ReturnsErrorResponse() {
        ChequeRequest request = ChequeRequest.builder()
                .chequeNumber("CHQ123456")
                .issuerIban("TN5912345678901234567890")
                .beneficiaryIban("TN5998765432109876543210")
                .amount(new BigDecimal("1000.00"))
                .build();

        when(chequeTransactionService.registerCheque(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Account not eligible"));

        ChequeResponse response = endpoint.registerCheque(request);

        assertNotNull(response);
        assertEquals("ERROR", response.getReference());
        assertEquals("REJECTED", response.getStatus());
        assertTrue(response.getMessage().contains("Account not eligible"));
    }

    @Test
    @DisplayName("Process cheque - accepted returns success")
    void processCheque_Accepted_ReturnsSuccess() {
        ProcessChequeRequest request = ProcessChequeRequest.builder()
                .reference("CHQ-2025-000001")
                .build();

        mockCheque.setStatus(ChequeStatus.ACCEPTED);
        when(chequeTransactionService.processCheque("CHQ-2025-000001"))
                .thenReturn(mockCheque);

        ChequeResponse response = endpoint.processCheque(request);

        assertNotNull(response);
        assertEquals("CHQ-2025-000001", response.getReference());
        assertEquals("ACCEPTED", response.getStatus());
        assertTrue(response.getMessage().contains("cleared successfully"));
    }

    @Test
    @DisplayName("Process cheque - bounced returns bounce message")
    void processCheque_Bounced_ReturnsBounceMessage() {
        ProcessChequeRequest request = ProcessChequeRequest.builder()
                .reference("CHQ-2025-000001")
                .build();

        mockCheque.setStatus(ChequeStatus.BOUNCED);
        mockCheque.setReason("Insufficient funds");
        when(chequeTransactionService.processCheque("CHQ-2025-000001"))
                .thenReturn(mockCheque);

        ChequeResponse response = endpoint.processCheque(request);

        assertNotNull(response);
        assertEquals("BOUNCED", response.getStatus());
        assertTrue(response.getMessage().contains("bounced"));
        assertTrue(response.getMessage().contains("Insufficient funds"));
    }

    @Test
    @DisplayName("Get cheque status - returns status response")
    void getChequeStatus_ValidReference_ReturnsStatus() {
        ChequeStatusRequest request = ChequeStatusRequest.builder()
                .reference("CHQ-2025-000001")
                .build();

        when(chequeTransactionService.getChequeStatus("CHQ-2025-000001"))
                .thenReturn(mockCheque);

        ChequeStatusResponse response = endpoint.getChequeStatus(request);

        assertNotNull(response);
        assertEquals("CHQ-2025-000001", response.getReference());
        assertEquals("CHQ123456", response.getChequeNumber());
        assertEquals("PENDING", response.getStatus());
        assertEquals(new BigDecimal("1000.00"), response.getAmount());
    }

    @Test
    @DisplayName("Get cheque status - not found throws exception")
    void getChequeStatus_NotFound_ThrowsException() {
        ChequeStatusRequest request = ChequeStatusRequest.builder()
                .reference("INVALID")
                .build();

        when(chequeTransactionService.getChequeStatus("INVALID"))
                .thenThrow(new RuntimeException("Cheque not found"));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> endpoint.getChequeStatus(request));

        assertTrue(exception.getMessage().contains("Cheque not found"));
    }
}
