package com.banking.core.controller;

import com.banking.core.entity.SavingsAccount;
import com.banking.core.repository.InterestScheduleRepository;
import com.banking.core.repository.SavingsAccountRepository;
import com.banking.core.service.IInterestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/savings")
@RequiredArgsConstructor
public class SavingsAdminController {

    private final SavingsAccountRepository savingsAccountRepository;
    private final InterestScheduleRepository interestScheduleRepository;
    private final IInterestService interestService;

    @GetMapping("/accounts")
    public ResponseEntity<List<SavingsAccount>> getAllAccounts() {
        return ResponseEntity.ok(savingsAccountRepository.findAll());
    }

    @GetMapping("/interest/pending")
    public ResponseEntity<?> getPendingInterestSchedules() {
        return ResponseEntity.ok(interestScheduleRepository.findPendingSchedules());
    }

    @PostMapping("/interest/post")
    public ResponseEntity<String> postInterestToAllAccounts() {
        interestService.postInterestToAllAccounts();
        return ResponseEntity.ok("Interest posting batch job triggered successfully");
    }

    @PostMapping("/accounts/{id}/adjust-rate")
    public ResponseEntity<Void> adjustInterestRate(
            @PathVariable Long id,
            @RequestParam BigDecimal newRate) {
        interestService.adjustInterestRate(id, newRate);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics() {
        long totalAccounts = savingsAccountRepository.count();
        long activeAccounts = savingsAccountRepository.findActiveAccounts().size();
        // Simple stats for now
        return ResponseEntity.ok(String.format("Total Accounts: %d, Active: %d", totalAccounts, activeAccounts));
    }
}
