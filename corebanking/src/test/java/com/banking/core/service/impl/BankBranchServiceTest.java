package com.banking.core.service.impl;

import com.banking.core.entity.BankBranch;
import com.banking.core.repository.BankBranchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BankBranchServiceTest {

    @Mock
    private BankBranchRepository bankBranchRepository;

    @InjectMocks
    private BankBranchService bankBranchService;

    private BankBranch testBranch;

    @BeforeEach
    void setUp() {
        testBranch = BankBranch.builder()
                .name("Main Branch Tunis")
                .address("Avenue Habib Bourguiba, Tunis")
                .build();
        testBranch.setId(1L);
    }

    @Test
    void createBranch_Success() {
        // Arrange
        when(bankBranchRepository.save(any(BankBranch.class))).thenReturn(testBranch);

        // Act
        BankBranch result = bankBranchService.createBranch("Main Branch Tunis", "Avenue Habib Bourguiba, Tunis");

        // Assert
        assertNotNull(result);
        assertEquals("Main Branch Tunis", result.getName());
        assertEquals("Avenue Habib Bourguiba, Tunis", result.getAddress());
        verify(bankBranchRepository, times(1)).save(any(BankBranch.class));
    }

    @Test
    void getBranch_Found() {
        // Arrange
        when(bankBranchRepository.findById(1L)).thenReturn(Optional.of(testBranch));

        // Act
        BankBranch result = bankBranchService.getBranch(1L);

        // Assert
        assertNotNull(result);
        assertEquals("Main Branch Tunis", result.getName());
        assertEquals(1L, result.getId());
    }

    @Test
    void getBranch_NotFound_ThrowsException() {
        // Arrange
        when(bankBranchRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            bankBranchService.getBranch(999L);
        });
        assertTrue(exception.getMessage().contains("not found"));
    }

    @Test
    void getAllBranches_Success() {
        // Arrange
        BankBranch branch2 = BankBranch.builder()
                .name("Sfax Branch")
                .address("Sfax Center")
                .build();
        when(bankBranchRepository.findAll()).thenReturn(Arrays.asList(testBranch, branch2));

        // Act
        List<BankBranch> results = bankBranchService.getAllBranches();

        // Assert
        assertNotNull(results);
        assertEquals(2, results.size());
        verify(bankBranchRepository, times(1)).findAll();
    }

    @Test
    void getAllBranches_EmptyList() {
        // Arrange
        when(bankBranchRepository.findAll()).thenReturn(Arrays.asList());

        // Act
        List<BankBranch> results = bankBranchService.getAllBranches();

        // Assert
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }
}
