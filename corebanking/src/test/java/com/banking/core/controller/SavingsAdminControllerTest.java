package com.banking.core.controller;

import com.banking.core.entity.InterestSchedule;
import com.banking.core.entity.SavingsAccount;
import com.banking.core.repository.InterestScheduleRepository;
import com.banking.core.repository.SavingsAccountRepository;
import com.banking.core.service.IInterestService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SavingsAdminControllerTest {

    @Mock
    private SavingsAccountRepository savingsAccountRepository;

    @Mock
    private InterestScheduleRepository interestScheduleRepository;

    @Mock
    private IInterestService interestService;

    @InjectMocks
    private SavingsAdminController savingsAdminController;

    @Test
    @DisplayName("Get all accounts - success")
    void getAllAccounts_Success() {
        // Arrange
        when(savingsAccountRepository.findAll()).thenReturn(Arrays.asList(new SavingsAccount()));

        // Act
        ResponseEntity<List<SavingsAccount>> response = savingsAdminController.getAllAccounts();

        // Assert
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
    }

    @Test
    @DisplayName("Get pending interest schedules - success")
    void getPendingInterestSchedules_Success() {
        // Arrange
        when(interestScheduleRepository.findPendingSchedules()).thenReturn(Arrays.asList(new InterestSchedule()));

        // Act
        ResponseEntity<?> response = savingsAdminController.getPendingInterestSchedules();

        // Assert
        assertNotNull(response.getBody());
    }

    @Test
    @DisplayName("Post interest to all accounts - triggers batch job")
    void postInterestToAllAccounts_TriggersBatchJob() {
        // Act
        ResponseEntity<String> response = savingsAdminController.postInterestToAllAccounts();

        // Assert
        assertEquals(200, response.getStatusCode().value());
        verify(interestService).postInterestToAllAccounts();
    }
}
