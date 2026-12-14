package com.banking.core.controller;

import com.banking.core.config.TestSecurityConfig;
import com.banking.core.dto.ChequeBookRequestDto;
import com.banking.core.entity.*;
import com.banking.core.security.IAuthenticatedUserResolver;
import com.banking.core.security.JwtTokenProvider;
import com.banking.core.service.IAccountService;
import com.banking.core.service.IChequeBookService;
import com.banking.core.service.ICredibilityService;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ChequeBookController.class)
@Import(TestSecurityConfig.class)
@DisplayName("Cheque Book Controller Tests")
class ChequeBookControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private IChequeBookService chequeBookService;

        @MockitoBean
        private ICredibilityService credibilityService;

        @MockitoBean
        private IAccountService accountService;

        @MockitoBean
        private IAuthenticatedUserResolver authenticatedUserResolver;

        @MockitoBean
        private JwtTokenProvider jwtTokenProvider;

        @Test
        @WithMockUser(roles = "USER")
        @DisplayName("Request cheque book - returns success")
        void requestChequeBook_ValidRequest_ReturnsSuccess() throws Exception {
                ChequeBookRequestDto request = ChequeBookRequestDto.builder()
                                .accountId(1L)
                                .build();

                ChequeBookRequest chequeBookRequest = ChequeBookRequest.builder()
                                .id(1L)
                                .status(RequestStatus.PENDING)
                                .credibilityScore(85)
                                .requestedAt(OffsetDateTime.now())
                                .build();

                when(chequeBookService.requestChequeBook(1L)).thenReturn(chequeBookRequest);

                mockMvc.perform(post("/api/cheque-books/request")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.requestId").value(1))
                                .andExpect(jsonPath("$.status").value("PENDING"))
                                .andExpect(jsonPath("$.credibilityScore").value(85));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Process request - approve returns success")
        void processRequest_Approve_ReturnsSuccess() throws Exception {
                ChequeBookRequest processed = ChequeBookRequest.builder()
                                .id(1L)
                                .status(RequestStatus.APPROVED)
                                .credibilityScore(85)
                                .requestedAt(OffsetDateTime.now())
                                .processedAt(OffsetDateTime.now())
                                .build();

                when(authenticatedUserResolver.getCurrentUsername(any())).thenReturn("admin");
                when(chequeBookService.processRequest(eq(1L), eq(true), anyString(), isNull()))
                                .thenReturn(processed);

                mockMvc.perform(post("/api/cheque-books/process")
                                .with(csrf())
                                .param("requestId", "1")
                                .param("approve", "true"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.status").value("APPROVED"));
        }

        @Test
        @WithMockUser(roles = "USER")
        @DisplayName("Get my requests - returns list")
        void getMyRequests_ValidAccount_ReturnsList() throws Exception {
                List<ChequeBookRequest> requests = Arrays.asList(
                                ChequeBookRequest.builder().id(1L).status(RequestStatus.PENDING).build(),
                                ChequeBookRequest.builder().id(2L).status(RequestStatus.APPROVED).build());

                when(chequeBookService.getRequestsByAccount(1L)).thenReturn(requests);

                mockMvc.perform(get("/api/cheque-books/my-requests")
                                .with(csrf())
                                .param("accountId", "1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(2));
        }

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Get pending requests - returns pending only")
        void getPendingRequests_ReturnsPendingOnly() throws Exception {
                List<ChequeBookRequest> pending = Arrays.asList(
                                ChequeBookRequest.builder().id(1L).status(RequestStatus.PENDING).build(),
                                ChequeBookRequest.builder().id(2L).status(RequestStatus.PENDING).build());

                when(chequeBookService.getPendingRequests()).thenReturn(pending);

                mockMvc.perform(get("/api/cheque-books/pending")
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(2));
        }

        @Test
        @WithMockUser(roles = "USER")
        @DisplayName("Get credibility score - returns score breakdown")
        void getCredibilityScore_ValidAccount_ReturnsScoreBreakdown() throws Exception {
                Account account = Account.builder()
                                .id(1L)
                                .iban("TN5912345678901234567890")
                                .balance(new BigDecimal("1000.00"))
                                .status(AccountStatus.ACTIVE)
                                .build();

                Map<String, Integer> breakdown = new HashMap<>();
                breakdown.put("accountAge", 20);
                breakdown.put("averageBalance", 30);
                breakdown.put("noOverdrafts", 25);
                breakdown.put("accountStatus", 25);

                when(accountService.getAccount(1L)).thenReturn(account);
                when(credibilityService.calculateScore(account)).thenReturn(100);
                when(credibilityService.isEligible(account)).thenReturn(true);
                when(credibilityService.getScoreBreakdown(account)).thenReturn(breakdown);

                mockMvc.perform(get("/api/cheque-books/credibility/1")
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.score").value(100))
                                .andExpect(jsonPath("$.eligible").value(true))
                                .andExpect(jsonPath("$.breakdown.accountAge").value(20));
        }
}
