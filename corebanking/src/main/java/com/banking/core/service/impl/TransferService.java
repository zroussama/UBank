package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.InterbankTransfer;
import com.banking.core.entity.TransferStatus;
import com.banking.core.entity.TransferType;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.InterbankTransferRepository;
import com.banking.core.service.IAccountService;
import com.banking.core.service.IBusinessRuleService;
import com.banking.core.service.IFXService;
import com.banking.core.service.ITransferService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferService implements ITransferService {

    private final IAccountService accountService;
    private final IBusinessRuleService businessRuleService;
    private final IFXService fxService;
    private final AccountRepository accountRepository;
    private final InterbankTransferRepository interbankTransferRepository;

    @Override
    @Transactional
    public void transferSameBank(String fromIban, String toIban, BigDecimal amount, String reference) {
        log.info("Executing same-bank transfer: {} -> {}, amount: {}", fromIban, toIban, amount);

        // Use existing transfer method from AccountService
        accountService.transfer(fromIban, toIban, amount);

        log.info("Same-bank transfer completed successfully");
    }

    @Override
    @Transactional
    public InterbankTransfer transferInterbank(String fromIban, String toIban, String toBankCode,
            BigDecimal amount, String currency, String description) {
        log.info("Executing interbank transfer: {} -> {}, amount: {} {}", fromIban, toIban, amount, currency);

        Account fromAccount = accountService.getAccount(fromIban);

        // Validate account status
        businessRuleService.validateAccountStatus(fromAccount);

        // Validate transfer amount
        businessRuleService.validateTransferAmount(amount);

        // Calculate FX conversion if needed
        BigDecimal convertedAmount = amount;
        if (!fromAccount.getCurrency().equals(currency)) {
            convertedAmount = fxService.convert(currency, fromAccount.getCurrency(), amount);
            log.info("FX conversion: {} {} = {} {}", amount, currency, convertedAmount, fromAccount.getCurrency());
        }

        // Calculate fee
        BigDecimal fee = calculateTransferFee(amount, fromAccount.getCurrency(), currency);
        BigDecimal totalAmount = convertedAmount.add(fee);

        // Validate sufficient balance (amount + fee)
        businessRuleService.validateSufficientBalance(fromAccount, totalAmount);

        // Validate daily limit
        businessRuleService.validateDailyLimit(fromAccount, totalAmount);

        // Deduct from account
        fromAccount.setBalance(fromAccount.getBalance().subtract(totalAmount));
        accountRepository.save(fromAccount);

        // Create transfer record
        InterbankTransfer transfer = InterbankTransfer.builder()
                .fromIban(fromIban)
                .toIban(toIban)
                .toBankCode(toBankCode)
                .amount(amount)
                .currency(currency)
                .fee(fee)
                .status(TransferStatus.COMPLETED) // Simulated instant completion
                .transferType(TransferType.INTERBANK)
                .referenceNumber(generateReferenceNumber())
                .description(description)
                .build();

        transfer.setCompletedAt(OffsetDateTime.now());
        transfer = interbankTransferRepository.save(transfer);

        log.info("Interbank transfer completed: {}", transfer.getReferenceNumber());
        return transfer;
    }

    @Override
    public List<InterbankTransfer> getTransferHistory(String iban) {
        List<InterbankTransfer> sent = interbankTransferRepository.findByFromIban(iban);
        List<InterbankTransfer> received = interbankTransferRepository.findByToIban(iban);

        List<InterbankTransfer> all = new ArrayList<>(sent);
        all.addAll(received);

        return all;
    }

    @Override
    public InterbankTransfer getTransferByReference(String referenceNumber) {
        return interbankTransferRepository.findByReferenceNumber(referenceNumber)
                .orElseThrow(() -> new RuntimeException("Transfer not found: " + referenceNumber));
    }

    private BigDecimal calculateTransferFee(BigDecimal amount, String fromCurrency, String toCurrency) {
        BigDecimal baseFee = new BigDecimal("10.00"); // 10 TND base fee

        if (!fromCurrency.equals(toCurrency)) {
            // Different currency: 15 TND + 0.5% FX fee
            baseFee = new BigDecimal("15.00");
            BigDecimal fxFee = amount.multiply(new BigDecimal("0.005")); // 0.5%
            baseFee = baseFee.add(fxFee);
        }

        // Minimum fee: 5 TND
        BigDecimal minFee = new BigDecimal("5.00");
        return baseFee.max(minFee);
    }

    private String generateReferenceNumber() {
        int year = Year.now().getValue();
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return String.format("IBT-%d-%s", year, uuid);
    }
}
