package com.banking.core.controller;

import com.banking.core.dto.*;
import com.banking.core.entity.SavingsAccount;
import com.banking.core.entity.SavingsTransaction;
import com.banking.core.service.IInterestService;
import com.banking.core.service.ISavingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/savings")
@RequiredArgsConstructor
public class SavingsController {

    private final ISavingsService savingsService;
    private final IInterestService interestService;

    @PostMapping("/create")
    public ResponseEntity<SavingsAccount> createAccount(
            @RequestParam Long customerId,
            @RequestBody SavingsAccountDto accountDto) {
        return ResponseEntity.ok(savingsService.createSavingsAccount(customerId, accountDto));
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<SavingsAccount> deposit(
            @PathVariable Long id,
            @RequestBody SavingsDepositDto depositDto) {
        return ResponseEntity.ok(savingsService.deposit(id, depositDto.getAmount(), depositDto.getNotes()));
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<SavingsAccount> withdraw(
            @PathVariable Long id,
            @RequestBody SavingsWithdrawalDto withdrawalDto) {
        return ResponseEntity.ok(savingsService.withdraw(id, withdrawalDto.getAmount(), withdrawalDto.getNotes()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SavingsAccount> getAccountDetails(@PathVariable Long id) {
        return ResponseEntity.ok(savingsService.getAccountDetails(id));
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<SavingsTransaction>> getTransactionHistory(@PathVariable Long id) {
        return ResponseEntity.ok(savingsService.getTransactionHistory(id));
    }

    @GetMapping("/{id}/simulate-interest")
    public ResponseEntity<InterestSimulationDto> simulateInterest(
            @PathVariable Long id,
            @RequestParam(defaultValue = "12") int months) {
        return ResponseEntity.ok(interestService.simulateInterest(id, months));
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<Void> closeAccount(@PathVariable Long id) {
        savingsService.closeAccount(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/my-accounts")
    public ResponseEntity<List<SavingsAccount>> getMyAccounts(@RequestParam Long customerId) {
        return ResponseEntity.ok(savingsService.getCustomerAccounts(customerId));
    }
}
