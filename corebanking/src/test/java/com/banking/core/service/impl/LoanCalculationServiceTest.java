package com.banking.core.service.impl;

import com.banking.core.entity.*;
import com.banking.core.repository.*;
import com.banking.core.service.ILoanCalculationService;
import com.banking.core.service.ILoanRiskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Loan Calculation Service Tests")
class LoanCalculationServiceTest {

    @Mock
    private LoanScheduleRepository scheduleRepository;

    @InjectMocks
    private LoanCalculationService calculationService;

    private Loan testLoan;

    @BeforeEach
    void setUp() {
        testLoan = Loan.builder()
                .id(1L)
                .loanNumber("LOAN-2025-000001")
                .principalAmount(new BigDecimal("10000"))
                .interestRate(new BigDecimal("10.0"))
                .interestType(InterestType.COMPOUND_FIXED)
                .tenure(12)
                .startDate(LocalDate.now())
                .monthlyInstallment(new BigDecimal("879.16"))
                .build();
    }

    @Test
    @DisplayName("Calculate monthly installment - returns correct EMI")
    void calculateMonthlyInstallment_WithValidData_ReturnsCorrectEMI() {
        // Arrange
        BigDecimal principal = new BigDecimal("10000");
        BigDecimal annualRate = new BigDecimal("10.0");
        int tenure = 12;

        // Act
        BigDecimal emi = calculationService.calculateMonthlyInstallment(principal, annualRate, tenure);

        // Assert
        assertNotNull(emi, "EMI should not be null");
        assertTrue(emi.compareTo(new BigDecimal("870")) > 0, "EMI should be greater than 870");
        assertTrue(emi.compareTo(new BigDecimal("890")) < 0, "EMI should be less than 890");
    }

    @Test
    @DisplayName("Calculate monthly installment with zero rate - returns principal divided by tenure")
    void calculateMonthlyInstallment_WithZeroRate_ReturnsPrincipalDividedByTenure() {
        // Arrange
        BigDecimal principal = new BigDecimal("12000");
        BigDecimal annualRate = BigDecimal.ZERO;
        int tenure = 12;

        // Act
        BigDecimal emi = calculationService.calculateMonthlyInstallment(principal, annualRate, tenure);

        // Assert
        assertEquals(new BigDecimal("1000.00"), emi, "EMI should be 1000 for zero interest");
    }

    @Test
    @DisplayName("Generate amortization schedule - creates correct number of installments")
    void generateAmortizationSchedule_WithValidLoan_CreatesCorrectInstallments() {
        // Act
        List<LoanSchedule> schedule = calculationService.generateAmortizationSchedule(testLoan);

        // Assert
        assertNotNull(schedule, "Schedule should not be null");
        assertEquals(12, schedule.size(), "Should have 12 installments");
        assertEquals(1, schedule.get(0).getInstallmentNumber(), "First installment should be 1");
        assertEquals(12, schedule.get(11).getInstallmentNumber(), "Last installment should be 12");
    }

    @Test
    @DisplayName("Generate amortization schedule - first installment has correct structure")
    void generateAmortizationSchedule_FirstInstallment_HasCorrectStructure() {
        // Act
        List<LoanSchedule> schedule = calculationService.generateAmortizationSchedule(testLoan);
        LoanSchedule firstInstallment = schedule.get(0);

        // Assert
        assertNotNull(firstInstallment.getPrincipalDue(), "Principal due should not be null");
        assertNotNull(firstInstallment.getInterestDue(), "Interest due should not be null");
        assertEquals(firstInstallment.getPrincipalDue().add(firstInstallment.getInterestDue()),
                firstInstallment.getTotalDue(), "Total due should equal principal + interest");
        assertEquals(InstallmentStatus.PENDING, firstInstallment.getStatus(), "Status should be PENDING");
    }

    @Test
    @DisplayName("Calculate simple interest - returns correct amount")
    void calculateInterest_SimpleInterest_ReturnsCorrectAmount() {
        // Arrange
        BigDecimal principal = new BigDecimal("10000");
        BigDecimal annualRate = new BigDecimal("10.0");
        int days = 365;

        // Act
        BigDecimal interest = calculationService.calculateInterest(principal, annualRate, days,
                InterestType.SIMPLE_FIXED);

        // Assert
        assertNotNull(interest, "Interest should not be null");
        assertTrue(interest.compareTo(new BigDecimal("990")) > 0, "Interest should be around 1000");
        assertTrue(interest.compareTo(new BigDecimal("1010")) < 0, "Interest should be around 1000");
    }

    @Test
    @DisplayName("Calculate compound interest - returns higher than simple")
    void calculateInterest_CompoundInterest_ReturnsHigherThanSimple() {
        // Arrange
        BigDecimal principal = new BigDecimal("10000");
        BigDecimal annualRate = new BigDecimal("10.0");
        int days = 365;

        // Act
        BigDecimal simpleInterest = calculationService.calculateInterest(principal, annualRate, days,
                InterestType.SIMPLE_FIXED);
        BigDecimal compoundInterest = calculationService.calculateInterest(principal, annualRate, days,
                InterestType.COMPOUND_FIXED);

        // Assert
        assertTrue(compoundInterest.compareTo(simpleInterest) > 0,
                "Compound interest should be higher than simple interest");
    }

    @Test
    @DisplayName("Calculate total interest - returns correct total")
    void calculateTotalInterest_WithValidData_ReturnsCorrectTotal() {
        // Arrange
        BigDecimal principal = new BigDecimal("10000");
        BigDecimal annualRate = new BigDecimal("10.0");
        int tenure = 12;

        // Act
        BigDecimal totalInterest = calculationService.calculateTotalInterest(principal, annualRate, tenure,
                InterestType.COMPOUND_FIXED);

        // Assert
        assertNotNull(totalInterest, "Total interest should not be null");
        assertTrue(totalInterest.compareTo(BigDecimal.ZERO) > 0, "Total interest should be positive");
    }

    @Test
    @DisplayName("Calculate early closure amount - includes penalty")
    void calculateEarlyClosureAmount_WithActiveLoan_IncludesPenalty() {
        // Arrange
        testLoan.setOutstandingBalance(new BigDecimal("8000"));
        testLoan.setLastPaymentDate(OffsetDateTime.now().minusDays(30));

        // Act
        BigDecimal closureAmount = calculationService.calculateEarlyClosureAmount(testLoan);

        // Assert
        assertNotNull(closureAmount, "Closure amount should not be null");
        assertTrue(closureAmount.compareTo(new BigDecimal("8000")) > 0,
                "Closure amount should be greater than outstanding (includes interest + penalty)");
    }
}
