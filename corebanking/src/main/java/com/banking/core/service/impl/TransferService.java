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
import com.banking.core.service.IRevenueService;
import com.banking.core.service.ITransferService;
import com.banking.core.entity.RevenueType;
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
    private final IRevenueService revenueService;
    private final AccountRepository accountRepository;
    private final InterbankTransferRepository interbankTransferRepository;
    private final AuditService auditService;
    private final MfaService mfaService;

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
            BigDecimal amount, String currency, String description, String mfaCode) {
        log.info("Executing interbank transfer: {} -> {}, amount: {} {}", fromIban, toIban, amount, currency);

        Account fromAccount = accountService.getAccount(fromIban);

        // MFA Check for high value transfers
        if (amount.compareTo(new BigDecimal("1000")) > 0) {
            com.banking.core.entity.Customer customer = fromAccount.getCustomer();
            if (customer.getMfaEnabled() != null && customer.getMfaEnabled()) {
                if (mfaCode == null || mfaCode.isEmpty()) {
                    throw new RuntimeException("MFA code required for transfers over 1000 TND");
                }
                if (!mfaService.verify(customer.getMfaSecret(), mfaCode)) {
                    throw new RuntimeException("Invalid MFA code");
                }
            } else {
                // Requirement says "Enforce MFA", so we might want to block if not enabled.
                // For now, let's log a warning or block. Let's block to be safe.
                throw new RuntimeException("MFA must be enabled for transfers over 1000 TND");
            }
        }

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

        // Record Revenue
        revenueService.recordRevenue(
                fromAccount.getId(),
                transfer.getId(),
                RevenueType.TRANSACTION_FEE,
                fee,
                fromAccount.getCurrency(),
                "TUNISIA" // Defaulting to Tunisia for now
        );

        log.info("Interbank transfer completed: {}", transfer.getReferenceNumber());

        // Audit Log
        auditService.log(
                "INTERBANK_TRANSFER",
                "InterbankTransfer",
                transfer.getId().toString(),
                fromIban, // Using IBAN as user identifier for now
                String.format("Transfer of %s %s to %s (%s)", amount, currency, toIban, toBankCode),
                "SUCCESS");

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
