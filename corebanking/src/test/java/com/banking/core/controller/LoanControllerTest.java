package com.banking.core.controller;

import com.banking.core.dto.LoanApplicationDto;
import com.banking.core.entity.Loan;
import com.banking.core.entity.LoanApplication;
import com.banking.core.security.IAuthenticatedUserResolver;
import com.banking.core.service.ILoanApplicationService;
import com.banking.core.service.ILoanService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = LoanController.class, excludeAutoConfiguration = { SecurityAutoConfiguration.class })
@ContextConfiguration(classes = LoanController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Loan Controller Tests")
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ILoanService loanService;

    @MockitoBean
    private ILoanApplicationService applicationService;

    @MockitoBean
    private IAuthenticatedUserResolver authenticatedUserResolver;

    @Test
    void applyForLoan_UsesResolvedCustomerId() throws Exception {
        LoanApplicationDto dto = new LoanApplicationDto();
        LoanApplication application = LoanApplication.builder().id(10L).customerId(77L).build();

        when(authenticatedUserResolver.getCurrentCustomerId(any())).thenReturn(77L);
        when(applicationService.submitApplication(eq(77L), any(LoanApplicationDto.class))).thenReturn(application);

        mockMvc.perform(post("/api/v1/loans/apply")
                        .principal(new UsernamePasswordAuthenticationToken("client@ubank.com", "pwd"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));

        verify(applicationService).submitApplication(eq(77L), any(LoanApplicationDto.class));
    }

    @Test
    void getMyLoans_UsesResolvedCustomerId() throws Exception {
        Loan loan = Loan.builder().id(5L).customerId(77L).build();
        when(authenticatedUserResolver.getCurrentCustomerId(any())).thenReturn(77L);
        when(loanService.getCustomerLoans(77L)).thenReturn(List.of(loan));

        mockMvc.perform(get("/api/v1/loans/my-loans")
                        .principal(new UsernamePasswordAuthenticationToken("client@ubank.com", "pwd")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5));

        verify(loanService).getCustomerLoans(77L);
    }
}
