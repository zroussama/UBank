package com.banking.core.service.impl;

import com.banking.core.entity.*;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.ChequeTransactionRepository;
import com.banking.core.service.IChequeTransactionService;
import com.banking.core.service.ICredibilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChequeTransactionService implements IChequeTransactionService {

    private final ChequeTransactionRepository chequeTransactionRepository;
    private final AccountRepository accountRepository;
    private final ICredibilityService credibilityService;

    @Override
    @Transactional
    public ChequeTransaction registerCheque(String chequeNumber, String issuerIban,
            String beneficiaryIban, BigDecimal amount) {
        log.info("Registering cheque: {} from {} to {}", chequeNumber, issuerIban, beneficiaryIban);

        // Validate issuer account
        Account issuerAccount = accountRepository.findByIban(issuerIban)
                .orElseThrow(() -> new RuntimeException("Issuer account not found: " + issuerIban));

        // Validate account type
        if (issuerAccount.getAccountType() != AccountType.CURRENT) {
            throw new RuntimeException("Only CURRENT accounts can issue cheques");
        }

        // Check credibility
        if (!credibilityService.isEligible(issuerAccount)) {
            throw new RuntimeException("Account not eligible for cheque operations");
        }

        // Check for pending cheques (fraud detection)
        List<ChequeTransaction> pendingCheques = chequeTransactionRepository
                .findByIssuerIbanAndStatus(issuerIban, ChequeStatus.PENDING);
        if (pendingCheques.size() >= 3) {
            throw new RuntimeException("Too many pending cheques. Maximum 3 allowed.");
        }

        // Generate processing reference
        String reference = generateReference();

        // Calculate expected clearing date (2 working days for local)
        OffsetDateTime expectedClearing = OffsetDateTime.now().plusDays(2);

        // Create cheque transaction
        ChequeTransaction cheque = ChequeTransaction.builder()
                .chequeNumber(chequeNumber)
                .issuerIban(issuerIban)
                .beneficiaryIban(beneficiaryIban)
                .amount(amount)
                .type(TransactionType.WITHDRAWAL)
                .status(ChequeStatus.PENDING)
                .processingReference(reference)
                .transactionDate(OffsetDateTime.now())
                .expectedClearingDate(expectedClearing)
                .build();

        cheque = chequeTransactionRepository.save(cheque);
        log.info("Cheque registered with reference: {}", reference);

        return cheque;
    }

    @Override
    @Transactional
    public ChequeTransaction processCheque(String reference) {
        log.info("Processing cheque: {}", reference);

        ChequeTransaction cheque = chequeTransactionRepository.findByProcessingReference(reference)
                .orElseThrow(() -> new RuntimeException("Cheque not found: " + reference));

        if (cheque.getStatus() != ChequeStatus.PENDING) {
            throw new RuntimeException("Cheque already processed");
        }

        // Get issuer account
        Account issuerAccount = accountRepository.findByIban(cheque.getIssuerIban())
                .orElseThrow(() -> new RuntimeException("Issuer account not found"));

        // Check account status
        if (issuerAccount.getStatus() != AccountStatus.ACTIVE) {
            cheque.setStatus(ChequeStatus.REJECTED);
            cheque.setReason("Account not active");
            cheque.setProcessedAt(OffsetDateTime.now());
            return chequeTransactionRepository.save(cheque);
        }

        // Check balance
        if (issuerAccount.getBalance().compareTo(cheque.getAmount()) < 0) {
            cheque.setStatus(ChequeStatus.BOUNCED);
            cheque.setReason("Insufficient funds");
            cheque.setProcessedAt(OffsetDateTime.now());

            // Apply penalty
            issuerAccount.setBalance(issuerAccount.getBalance().subtract(new BigDecimal("50.00")));
            accountRepository.save(issuerAccount);

            log.warn("Cheque bounced: {} - Insufficient funds", reference);
            return chequeTransactionRepository.save(cheque);
        }

        // Process the cheque - deduct from issuer
        issuerAccount.setBalance(issuerAccount.getBalance().subtract(cheque.getAmount()));
        accountRepository.save(issuerAccount);

        // Update beneficiary if local
        accountRepository.findByIban(cheque.getBeneficiaryIban()).ifPresent(beneficiaryAccount -> {
            beneficiaryAccount.setBalance(beneficiaryAccount.getBalance().add(cheque.getAmount()));
            accountRepository.save(beneficiaryAccount);
        });

        cheque.setStatus(ChequeStatus.ACCEPTED);
        cheque.setProcessedAt(OffsetDateTime.now());
        cheque.setClearedAt(OffsetDateTime.now());

        ChequeTransaction savedCheque = chequeTransactionRepository.save(cheque);
        log.info("Cheque processed successfully: {}", reference);

        return savedCheque;
    }

    @Override
    public ChequeTransaction getChequeStatus(String reference) {
        return chequeTransactionRepository.findByProcessingReference(reference)
                .orElseThrow(() -> new RuntimeException("Cheque not found: " + reference));
    }

    private String generateReference() {
        int year = OffsetDateTime.now().getYear();
        long count = chequeTransactionRepository.count() + 1;
        return String.format("CHQ-%d-%06d", year, count);
    }
}
