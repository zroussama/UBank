package com.banking.core.service.impl;

import com.banking.core.dto.CardTransactionDto;
import com.banking.core.entity.*;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.CardRepository;
import com.banking.core.repository.CardTransactionRepository;
import com.banking.core.service.IATMService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ATMService implements IATMService {

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final CardTransactionRepository cardTransactionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public CardTransaction withdraw(CardTransactionDto transactionDto) {
        log.info("ATM Withdrawal request for card: {}", transactionDto.getCardNumber());

        Card card = cardRepository.findByCardNumber(transactionDto.getCardNumber())
                .orElseThrow(() -> new RuntimeException("Card not found"));

        validateCard(card, transactionDto.getPin());

        if (transactionDto.getAmount().compareTo(card.getDailyWithdrawalLimit()) > 0) {
            throw new RuntimeException("Amount exceeds daily withdrawal limit");
        }

        Account account = card.getAccount();
        if (account.getBalance().compareTo(transactionDto.getAmount()) < 0) {
            throw new RuntimeException("Insufficient funds");
        }

        // Deduct from account
        account.setBalance(account.getBalance().subtract(transactionDto.getAmount()));
        accountRepository.save(account);

        // Record transaction
        CardTransaction transaction = CardTransaction.builder()
                .cardId(card.getId())
                .transactionType(CardTransactionType.ATM_WITHDRAWAL)
                .amount(transactionDto.getAmount())
                .merchant(transactionDto.getMerchant() != null ? transactionDto.getMerchant() : "UBank ATM")
                .location(transactionDto.getLocation())
                .status("SUCCESS")
                .reference(UUID.randomUUID().toString())
                .transactionDate(OffsetDateTime.now())
                .build();

        return cardTransactionRepository.save(transaction);
    }

    @Override
    public BigDecimal checkBalance(String cardNumber, String pin) {
        Card card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        validateCard(card, pin);

        return card.getAccount().getBalance();
    }

    @Override
    @Transactional
    public CardTransaction deposit(CardTransactionDto transactionDto) {
        log.info("ATM Deposit request for card: {}", transactionDto.getCardNumber());

        Card card = cardRepository.findByCardNumber(transactionDto.getCardNumber())
                .orElseThrow(() -> new RuntimeException("Card not found"));

        // No PIN check strictly required for deposit usually, but good for security

        Account account = card.getAccount();
        account.setBalance(account.getBalance().add(transactionDto.getAmount()));
        accountRepository.save(account);

        CardTransaction transaction = CardTransaction.builder()
                .cardId(card.getId())
                .transactionType(CardTransactionType.POS_PURCHASE) // Reusing type or add DEPOSIT
                .amount(transactionDto.getAmount())
                .merchant("UBank ATM")
                .location(transactionDto.getLocation())
                .status("SUCCESS")
                .reference(UUID.randomUUID().toString())
                .transactionDate(OffsetDateTime.now())
                .build();

        return cardTransactionRepository.save(transaction);
    }

    private void validateCard(Card card, String pin) {
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new RuntimeException("Card is not active");
        }
        if (card.getExpiryDate().isBefore(java.time.LocalDate.now())) {
            throw new RuntimeException("Card has expired");
        }
        if (!passwordEncoder.matches(pin, card.getPin())) {
            throw new RuntimeException("Invalid PIN");
        }
    }
}
