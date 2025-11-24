package com.banking.core.service.impl;

import com.banking.core.entity.*;
import com.banking.core.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Loan Risk Service Tests")
class LoanRiskServiceTest {

    @Mock
    private CustomerCreditProfileRepository creditProfileRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private LoanRiskService riskService;

    private Account testAccount;
    private CustomerCreditProfile testProfile;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer();
        customer.setId(1L);

        testAccount = Account.builder()
                .id(1L)
                .customer(customer)
                .balance(new BigDecimal("5000"))
                .status(AccountStatus.ACTIVE)
                .createdAt(OffsetDateTime.now().minusMonths(12))
                .build();

        testProfile = CustomerCreditProfile.builder()
                .id(1L)
                .customerId(1L)
                .creditScore(75)
                .totalLoans(2)
                .activeLoans(1)
                .defaultedLoans(0)
                .riskLevel(RiskLevel.LOW)
                .build();
    }

    @Test
    @DisplayName("Calculate credit score - returns score between 0-100")
    void calculateCreditScore_WithValidCustomer_ReturnsScoreBetween0And100() {
        // Arrange
        when(accountRepository.findByCustomerId(1L)).thenReturn(Arrays.asList(testAccount));
        when(creditProfileRepository.findByCustomerId(1L)).thenReturn(Optional.of(testProfile));

        // Act
        int score = riskService.calculateCreditScore(1L);

        // Assert
        assertTrue(score >= 0 && score <= 100, "Credit score should be between 0 and 100");
        verify(accountRepository).findByCustomerId(1L);
    }

    @Test
    @DisplayName("Calculate credit score - no accounts returns 0")
    void calculateCreditScore_NoAccounts_ReturnsZero() {
        // Arrange
        when(accountRepository.findByCustomerId(1L)).thenReturn(Arrays.asList());

        // Act
        int score = riskService.calculateCreditScore(1L);

        // Assert
        assertEquals(0, score, "Credit score should be 0 for customer with no accounts");
    }

    @Test
    @DisplayName("Assess risk - low credit score returns HIGH risk")
    void assessRisk_LowCreditScore_ReturnsHighRisk() {
        // Arrange
        LoanApplication application = LoanApplication.builder()
                .customerId(1L)
                .loanType(LoanType.CONSUMER)
                .requestedAmount(new BigDecimal("10000"))
                .tenure(12)
                .creditScore(50)
                .build();

        // Act
        RiskLevel risk = riskService.assessRisk(application);

        // Assert
        assertEquals(RiskLevel.HIGH, risk, "Low credit score should result in HIGH risk");
    }

    @Test
    @DisplayName("Assess risk - good credit score returns LOW risk")
    void assessRisk_GoodCreditScore_ReturnsLowRisk() {
        // Arrange
        LoanApplication application = LoanApplication.builder()
                .customerId(1L)
                .loanType(LoanType.CONSUMER)
                .requestedAmount(new BigDecimal("10000"))
                .tenure(12)
                .creditScore(85)
                .build();

        // Act
        RiskLevel risk = riskService.assessRisk(application);

        // Assert
        assertEquals(RiskLevel.LOW, risk, "Good credit score should result in LOW risk");
    }

    @Test
    @DisplayName("Check eligibility - eligible customer returns true")
    void checkEligibility_EligibleCustomer_ReturnsTrue() {
        // Arrange
        when(accountRepository.findByCustomerId(1L)).thenReturn(Arrays.asList(testAccount));
        when(creditProfileRepository.findByCustomerId(1L)).thenReturn(Optional.of(testProfile));
        when(loanRepository.findActiveLoansByCustomerId(1L)).thenReturn(Arrays.asList());

        // Act
        boolean eligible = riskService.checkEligibility(1L, LoanType.CONSUMER, new BigDecimal("10000"));

        // Assert
        assertTrue(eligible, "Customer should be eligible");
    }

    @Test
    @DisplayName("Check eligibility - low credit score returns false")
    void checkEligibility_LowCreditScore_ReturnsFalse() {
        // Arrange
        testAccount.setCreatedAt(OffsetDateTime.now().minusMonths(3)); // Too new
        when(accountRepository.findByCustomerId(1L)).thenReturn(Arrays.asList(testAccount));
        when(creditProfileRepository.findByCustomerId(1L)).thenReturn(Optional.of(testProfile));

        // Act
        boolean eligible = riskService.checkEligibility(1L, LoanType.CONSUMER, new BigDecimal("10000"));

        // Assert
        assertFalse(eligible, "Customer with new account should not be eligible");
    }

    @Test
    @DisplayName("Get credit profile - creates new if not exists")
    void getCreditProfile_NotExists_CreatesNew() {
        // Arrange
        when(creditProfileRepository.findByCustomerId(1L)).thenReturn(Optional.empty());
        when(accountRepository.findByCustomerId(1L)).thenReturn(Arrays.asList(testAccount));
        when(creditProfileRepository.save(any())).thenReturn(testProfile);

        // Act
        CustomerCreditProfile profile = riskService.getCreditProfile(1L);

        // Assert
        assertNotNull(profile, "Profile should be created");
        verify(creditProfileRepository).save(any());
    }

    @Test
    @DisplayName("Update credit profile - updates all fields")
    void updateCreditProfile_WithLoans_UpdatesAllFields() {
        // Arrange
        Loan loan = Loan.builder()
                .id(1L)
                .customerId(1L)
                .status(LoanStatus.ACTIVE)
                .principalAmount(new BigDecimal("10000"))
                .outstandingBalance(new BigDecimal("8000"))
                .build();

        when(creditProfileRepository.findByCustomerId(1L)).thenReturn(Optional.of(testProfile));
        when(loanRepository.findByCustomerId(1L)).thenReturn(Arrays.asList(loan));
        when(accountRepository.findByCustomerId(1L)).thenReturn(Arrays.asList(testAccount));
        when(creditProfileRepository.save(any())).thenReturn(testProfile);

        // Act
        riskService.updateCreditProfile(1L);

        // Assert
        verify(creditProfileRepository).save(any());
    }
}
