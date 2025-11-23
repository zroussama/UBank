package com.banking.core.controller;

import com.banking.core.dto.CreateAccountRequest;
import com.banking.core.entity.Customer;
import com.banking.core.repository.CustomerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Customer testCustomer;

    @BeforeEach
    void setUp() {
        customerRepository.deleteAll();
        testCustomer = Customer.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .build();
        testCustomer = customerRepository.save(testCustomer);
    }

    @Test
    void createAccount_Success() throws Exception {
        CreateAccountRequest request = new CreateAccountRequest();
        request.setCustomerId(testCustomer.getId());
        request.setIban("TN5912345678901234567890");
        request.setBalance(new BigDecimal("1000.00"));
        request.setCurrency("TND");

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.iban").value("TN5912345678901234567890"))
                .andExpect(jsonPath("$.balance").value(1000.00))
                .andExpect(jsonPath("$.currency").value("TND"));
    }

    @Test
    void getAccount_Success() throws Exception {
        // First create an account
        CreateAccountRequest request = new CreateAccountRequest();
        request.setCustomerId(testCustomer.getId());
        request.setIban("TN5912345678901234567890");
        request.setBalance(new BigDecimal("1000.00"));
        request.setCurrency("TND");

        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Then retrieve it
        mockMvc.perform(get("/api/accounts/TN5912345678901234567890"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.iban").value("TN5912345678901234567890"));
    }
}
