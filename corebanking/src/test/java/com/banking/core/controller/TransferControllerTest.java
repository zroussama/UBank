package com.banking.core.controller;

import com.banking.core.config.TestSecurityConfig;
import com.banking.core.dto.*;
import com.banking.core.entity.InterbankTransfer;
import com.banking.core.entity.TransferStatus;
import com.banking.core.service.IFXService;
import com.banking.core.service.ITransferService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransferController.class)
@Import(TestSecurityConfig.class)
@DisplayName("Transfer Controller Tests")
class TransferControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private ITransferService transferService;

        @MockitoBean
        private IFXService fxService;

        @MockitoBean
        private com.banking.core.security.JwtTokenProvider jwtTokenProvider;

        @MockitoBean
        private org.springframework.security.core.userdetails.UserDetailsService userDetailsService;

        @Test
        @WithMockUser(roles = "USER")
        @DisplayName("Same bank transfer - returns success")
        void sameBankTransfer_ValidRequest_ReturnsSuccess() throws Exception {
                TransferRequest request = TransferRequest.builder()
                                .fromIban("TN5912345678901234567890")
                                .toIban("TN5998765432109876543210")
                                .amount(new BigDecimal("500.00"))
                                .reference("Payment")
                                .build();

                doNothing().when(transferService).transferSameBank(anyString(), anyString(), any(BigDecimal.class),
                                anyString());

                mockMvc.perform(post("/api/transfer/same-bank")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("COMPLETED"));

                verify(transferService, times(1)).transferSameBank(anyString(), anyString(), any(BigDecimal.class),
                                anyString());
        }

        @Test
        @WithMockUser(roles = "USER")
        @DisplayName("Interbank transfer - returns transfer details")
        void interbankTransfer_ValidRequest_ReturnsTransferDetails() throws Exception {
                InterbankTransferRequest request = InterbankTransferRequest.builder()
                                .fromIban("TN5912345678901234567890")
                                .toIban("FR7612345678901234567890123")
                                .toBankCode("BNPAFRPP")
                                .amount(new BigDecimal("1000.00"))
                                .currency("EUR")
                                .description("International payment")
                                .build();

                InterbankTransfer transfer = InterbankTransfer.builder()
                                .id(1L)
                                .referenceNumber("IBT-2025-12345")
                                .status(TransferStatus.COMPLETED)
                                .fee(new BigDecimal("15.00"))
                                .completedAt(OffsetDateTime.now())
                                .build();

                when(transferService.transferInterbank(anyString(), anyString(), anyString(),
                                any(BigDecimal.class), anyString(), anyString(), any())).thenReturn(transfer);

                mockMvc.perform(post("/api/transfer/interbank")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.referenceNumber").value("IBT-2025-12345"))
                                .andExpect(jsonPath("$.status").value("COMPLETED"));
        }

        @Test
        @WithMockUser(roles = "USER")
        @DisplayName("Get transfer history - returns list")
        void getTransferHistory_ValidIban_ReturnsList() throws Exception {
                List<InterbankTransfer> history = Arrays.asList(
                                InterbankTransfer.builder().id(1L).referenceNumber("IBT-2025-001").build(),
                                InterbankTransfer.builder().id(2L).referenceNumber("IBT-2025-002").build());

                when(transferService.getTransferHistory(anyString())).thenReturn(history);

                mockMvc.perform(get("/api/transfer/history/TN5912345678901234567890")
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(2));
        }

        @Test
        @WithMockUser(roles = "USER")
        @DisplayName("FX convert - returns conversion result")
        void fxConvert_ValidRequest_ReturnsConversion() throws Exception {
                FXConversionRequest request = FXConversionRequest.builder()
                                .fromCurrency("TND")
                                .toCurrency("EUR")
                                .amount(new BigDecimal("1000.00"))
                                .build();

                when(fxService.getRate("TND", "EUR")).thenReturn(new BigDecimal("0.30581"));
                when(fxService.convert("TND", "EUR", new BigDecimal("1000.00")))
                                .thenReturn(new BigDecimal("305.81"));

                mockMvc.perform(post("/api/transfer/fx/convert")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.toAmount").value(305.81))
                                .andExpect(jsonPath("$.rate").value(0.30581));
        }

        @Test
        @WithMockUser(roles = "USER")
        @DisplayName("Get FX rate - returns rate")
        void getFXRate_ValidPair_ReturnsRate() throws Exception {
                when(fxService.getRate("TND", "EUR")).thenReturn(new BigDecimal("0.30581"));

                mockMvc.perform(get("/api/transfer/fx/rate/TND-EUR")
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(content().string("0.30581"));
        }
}
