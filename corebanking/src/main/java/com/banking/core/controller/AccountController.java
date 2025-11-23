package com.banking.core.controller;

import com.banking.core.dto.CreateAccountRequest;
import com.banking.core.entity.Account;
import com.banking.core.service.IAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final IAccountService accountService;

    @PostMapping
    public Account createAccount(@RequestBody CreateAccountRequest request) {
        return accountService.createAccount(
                request.getCustomerId(),
                request.getIban(),
                request.getBalance(),
                request.getCurrency());
    }

    @GetMapping("/{iban}")
    public Account getAccount(@PathVariable String iban) {
        return accountService.getAccount(iban);
    }

    @GetMapping("/customer/{customerId}")
    public List<Account> getAccountsByCustomer(@PathVariable Long customerId) {
        return accountService.getAccountsByCustomer(customerId);
    }
}
