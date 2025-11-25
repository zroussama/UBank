package com.banking.core.controller;

import com.banking.core.entity.RevenueEntry;
import com.banking.core.entity.RevenueType;
import com.banking.core.service.IRevenueService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = RevenueController.class, excludeAutoConfiguration = { SecurityAutoConfiguration.class })
@ContextConfiguration(classes = RevenueController.class)
@AutoConfigureMockMvc(addFilters = false)
class RevenueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IRevenueService revenueService;

    @Test
    @DisplayName("Get monthly revenue - success")
    void getMonthlyRevenue_Success() throws Exception {
        when(revenueService.calculateMonthlyRevenue(anyString(), anyInt(), anyInt()))
                .thenReturn(new BigDecimal("5000.00"));

        mockMvc.perform(get("/api/v1/admin/revenue/monthly")
                .param("country", "TUNISIA")
                .param("month", "11")
                .param("year", "2025")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(5000.00));
    }

    @Test
    @DisplayName("Get revenue breakdown - success")
    void getRevenueBreakdown_Success() throws Exception {
        Map<RevenueType, BigDecimal> breakdown = new HashMap<>();
        breakdown.put(RevenueType.TRANSACTION_FEE, new BigDecimal("100.00"));

        when(revenueService.getRevenueBreakdown()).thenReturn(breakdown);

        mockMvc.perform(get("/api/v1/admin/revenue/breakdown")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.TRANSACTION_FEE").value(100.00));
    }
}
