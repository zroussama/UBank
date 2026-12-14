package com.banking.core.service.handler;

import com.banking.core.entity.Account;
import com.banking.core.entity.Transaction;
import com.banking.core.entity.TransactionCategory;
import com.banking.core.entity.TransactionType;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.TransactionRepository;
import com.banking.core.service.impl.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Shared settlement and audit helper for inbound ISO 20022 handlers (DRY).
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class IsoSettlementService {

    private static final String SYSTEM_ACTOR = "SYSTEM_ISO20022";

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AuditService auditService;

    @Transactional
    public boolean settleAccountEntry(
            String iban,
            BigDecimal amount,
            boolean credit,
            String reference,
            String auditAction,
            String details) {
        if (iban == null || iban.isBlank() || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            log.warn("Skipping invalid ISO 20022 settlement entry: iban={}, amount={}", iban, amount);
            return false;
        }

        if (reference != null && !reference.isBlank() && transactionRepository.existsByReference(reference)) {
            log.info("Skipping duplicate ISO 20022 settlement reference={}", reference);
            return false;
        }

        Optional<Account> accountOpt = accountRepository.findByIban(iban);
        if (accountOpt.isEmpty()) {
            log.info("Account with IBAN {} not managed internally; skipping balance update", iban);
            return false;
        }

        Account account = accountOpt.get();
        BigDecimal currentBalance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
        BigDecimal updatedBalance = credit ? currentBalance.add(amount) : currentBalance.subtract(amount);
        account.setBalance(updatedBalance);
        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .account(account)
                .amount(amount)
                .type(credit ? TransactionType.DEPOSIT : TransactionType.WITHDRAWAL)
                .category(TransactionCategory.TRANSFER)
                .reference(reference)
                .build();
        transactionRepository.save(transaction);

        notify(auditAction, "Account", String.valueOf(account.getId()), details, "SUCCESS");
        return true;
    }

    public void notify(String action, String entityName, String entityId, String details, String status) {
        auditService.log(action, entityName, entityId, SYSTEM_ACTOR, details, status);
    }
}
