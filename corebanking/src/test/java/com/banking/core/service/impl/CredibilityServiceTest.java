package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.AccountStatus;
import com.banking.core.entity.AccountType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Credibility Service Tests")
class CredibilityServiceTest {

    @InjectMocks
    private CredibilityService credibilityService;

    private Account eligibleAccount;
    private Account ineligibleAccount;

    @BeforeEach
    void setUp() {
        // Eligible account: old, good balance, active
        eligibleAccount = Account.builder()
                .id(1L)
                .iban("TN5912345678901234567890")
                .balance(new BigDecimal("1000.00"))
                .currency("TND")
                .status(AccountStatus.ACTIVE)
                .accountType(AccountType.CURRENT)
                .createdAt(OffsetDateTime.now().minusMonths(12))
                .transactions(new ArrayList<>())
                .build();

        // Ineligible account: new, low balance
        ineligibleAccount = Account.builder()
                .id(2L)
                .iban("TN5998765432109876543210")
                .balance(new BigDecimal("100.00"))
                .currency("TND")
                .status(AccountStatus.ACTIVE)
                .accountType(AccountType.CURRENT)
                .createdAt(OffsetDateTime.now().minusMonths(2))
                .transactions(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Calculate score for eligible account - returns high score")
    void calculateScore_EligibleAccount_ReturnsHighScore() {
        int score = credibilityService.calculateScore(eligibleAccount);

        assertTrue(score >= 80, "Eligible account should score >= 80");
        assertEquals(100, score); // 20 + 30 + 25 + 25
    }

    @Test
    @DisplayName("Calculate score for ineligible account - returns low score")
    void calculateScore_IneligibleAccount_ReturnsLowScore() {
        int score = credibilityService.calculateScore(ineligibleAccount);

        assertTrue(score < 80, "Ineligible account should score < 80");
        assertEquals(25, score); // Only ACTIVE status = 25
    }

    @Test
    @DisplayName("Is eligible - eligible account returns true")
    void isEligible_EligibleAccount_ReturnsTrue() {
        boolean eligible = credibilityService.isEligible(eligibleAccount);

        assertTrue(eligible);
    }

    @Test
    @DisplayName("Is eligible - ineligible account returns false")
    void isEligible_IneligibleAccount_ReturnsFalse() {
        boolean eligible = credibilityService.isEligible(ineligibleAccount);

        assertFalse(eligible);
    }

    @Test
    @DisplayName("Get score breakdown - returns detailed breakdown")
    void getScoreBreakdown_ValidAccount_ReturnsBreakdown() {
        Map<String, Integer> breakdown = credibilityService.getScoreBreakdown(eligibleAccount);

        assertNotNull(breakdown);
        assertEquals(4, breakdown.size());
        assertTrue(breakdown.containsKey("accountAge"));
        assertTrue(breakdown.containsKey("averageBalance"));
        assertTrue(breakdown.containsKey("noOverdrafts"));
        assertTrue(breakdown.containsKey("accountStatus"));
    }

    @Test
    @DisplayName("Account age factor - old account gets points")
    void accountAge_OldAccount_GetsPoints() {
        Map<String, Integer> breakdown = credibilityService.getScoreBreakdown(eligibleAccount);

        assertEquals(20, breakdown.get("accountAge"));
    }

    @Test
    @DisplayName("Account age factor - new account gets no points")
    void accountAge_NewAccount_GetsNoPoints() {
        Map<String, Integer> breakdown = credibilityService.getScoreBreakdown(ineligibleAccount);

        assertEquals(0, breakdown.get("accountAge"));
    }

    @Test
    @DisplayName("Balance factor - good balance gets points")
    void balance_GoodBalance_GetsPoints() {
        Map<String, Integer> breakdown = credibilityService.getScoreBreakdown(eligibleAccount);

        assertEquals(30, breakdown.get("averageBalance"));
    }

    @Test
    @DisplayName("Balance factor - low balance gets no points")
    void balance_LowBalance_GetsNoPoints() {
        Map<String, Integer> breakdown = credibilityService.getScoreBreakdown(ineligibleAccount);

        assertEquals(0, breakdown.get("averageBalance"));
    }

    @Test
    @DisplayName("Status factor - active account gets points")
    void status_ActiveAccount_GetsPoints() {
        Map<String, Integer> breakdown = credibilityService.getScoreBreakdown(eligibleAccount);

        assertEquals(25, breakdown.get("accountStatus"));
    }

    @Test
    @DisplayName("Status factor - frozen account gets no points")
    void status_FrozenAccount_GetsNoPoints() {
        Account frozenAccount = Account.builder()
                .status(AccountStatus.FROZEN)
                .balance(new BigDecimal("1000.00"))
                .createdAt(OffsetDateTime.now().minusMonths(12))
                .transactions(new ArrayList<>())
                .build();

        Map<String, Integer> breakdown = credibilityService.getScoreBreakdown(frozenAccount);

        assertEquals(0, breakdown.get("accountStatus"));
    }
}
