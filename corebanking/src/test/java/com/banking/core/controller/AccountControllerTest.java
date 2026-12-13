package com.banking.core.controller;

import com.banking.core.dto.CreateAccountRequest;
import com.banking.core.entity.Account;
import com.banking.core.entity.Customer;
import com.banking.core.service.IAccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "USER")
class AccountControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private IAccountService accountService;

        private Account testAccount;
        private CreateAccountRequest createRequest;

        @BeforeEach
        void setUp() {
                Customer customer = Customer.builder()
                                .firstName("Test")
                                .lastName("User")
                                .email("test@example.com")
                                .build();
                customer.setId(1L);

                testAccount = Account.builder()
                                .customer(customer)
                                .iban("TN5912345678901234567890")
                                .balance(BigDecimal.valueOf(1000))
                                .currency("TND")
                                .build();
                testAccount.setId(1L);

                createRequest = new CreateAccountRequest();
                createRequest.setCustomerId(1L);
                createRequest.setIban("TN5912345678901234567890");
                createRequest.setBalance(BigDecimal.valueOf(1000));
                createRequest.setCurrency("TND");
        }

        @Test
        void createAccount_Success() throws Exception {
                // Arrange
                when(accountService.createAccount(anyLong(), anyString(), any(BigDecimal.class), anyString()))
                                .thenReturn(testAccount);

                // Act & Assert
                mockMvc.perform(post("/api/accounts")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createRequest)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.iban").value("TN5912345678901234567890"))
                                .andExpect(jsonPath("$.balance").value(1000))
                                .andExpect(jsonPath("$.currency").value("TND"));
        }

        @Test
        void getAccount_Found() throws Exception {
                // Arrange
                when(accountService.getAccount("TN5912345678901234567890"))
                                .thenReturn(testAccount);

                // Act & Assert
                mockMvc.perform(get("/api/accounts/TN5912345678901234567890"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.iban").value("TN5912345678901234567890"))
                                .andExpect(jsonPath("$.balance").value(1000));
        }

        @Test
        void getAccountsByCustomer_Success() throws Exception {
                // Arrange
                when(accountService.getAccountsByCustomer(1L))
                                .thenReturn(Arrays.asList(testAccount));

                // Act & Assert
                mockMvc.perform(get("/api/accounts/customer/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].iban").value("TN5912345678901234567890"))
                                .andExpect(jsonPath("$[0].balance").value(1000));
        }

        @Test
        void getAccount_NotFound_Returns500() throws Exception {
                // Arrange
                when(accountService.getAccount("INVALID_IBAN"))
                                .thenThrow(new RuntimeException("Account not found"));

                // Act & Assert
                mockMvc.perform(get("/api/accounts/INVALID_IBAN"))
                                .andExpect(status().is5xxServerError());
        }
}
