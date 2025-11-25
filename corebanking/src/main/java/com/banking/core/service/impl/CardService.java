package com.banking.core.service.impl;

import com.banking.core.dto.CardApplicationDto;
import com.banking.core.dto.CardLimitUpdateDto;
import com.banking.core.entity.*;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.CardRepository;
import com.banking.core.repository.CardTransactionRepository;
import com.banking.core.service.ICardService;
import com.banking.core.service.IRevenueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardService implements ICardService {

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final CardTransactionRepository cardTransactionRepository;
    private final PasswordEncoder passwordEncoder;
    private final IRevenueService revenueService;
    private final AuditService auditService;

    @Override
    @Transactional
    public Card issueCard(CardApplicationDto applicationDto) {
        log.info("Issuing new card for account: {}", applicationDto.getAccountId());

        Account account = accountRepository.findById(applicationDto.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new RuntimeException("Cannot issue card for inactive account");
        }

        String cardNumber = generateCardNumber(applicationDto.getCardType());
        String cvv = generateCVV();

        // Set default limits based on card type
        BigDecimal withdrawalLimit = new BigDecimal("2000");
        BigDecimal purchaseLimit = new BigDecimal("5000");

        if (applicationDto.getCardType() == CardType.DEBIT_PREMIUM
                || applicationDto.getCardType() == CardType.CREDIT_PREMIUM) {
            withdrawalLimit = new BigDecimal("5000");
            purchaseLimit = new BigDecimal("10000");
        }

        Card card = Card.builder()
                .account(account)
                .cardNumber(cardNumber)
                .cardType(applicationDto.getCardType())
                .expiryDate(LocalDate.now().plusYears(3))
                .cvv(cvv)
                .pin(passwordEncoder.encode(applicationDto.getPin()))
                .status(CardStatus.ACTIVE)
                .dailyWithdrawalLimit(withdrawalLimit)
                .dailyPurchaseLimit(purchaseLimit)
                .contactlessEnabled(true)
                .onlineEnabled(true)
                .build();

        card = cardRepository.save(card);

        card = cardRepository.save(card);

        // Charge issuance fee
        BigDecimal issuanceFee = new BigDecimal("10.00"); // Default fee
        if (applicationDto.getCardType().toString().contains("PREMIUM")) {
            issuanceFee = new BigDecimal("50.00");
        }

        revenueService.recordRevenue(
                account.getId(),
                card.getId(),
                RevenueType.CARD_FEE,
                issuanceFee,
                account.getCurrency(),
                "TUNISIA");

        log.info("Card issued successfully: {}", card.getId());
        return card;
    }

    @Override
    @Transactional
    public Card activateCard(Long cardId, String pin) {
        Card card = getCardDetails(cardId);
        if (card.getStatus() != CardStatus.INACTIVE) {
            throw new RuntimeException("Card is not in inactive state");
        }

        // Verify PIN if needed, or set status
        card.setStatus(CardStatus.ACTIVE);
        Card savedCard = cardRepository.save(card);

        auditService.log("ACTIVATE_CARD", "Card", savedCard.getId().toString(), "SYSTEM", "Card activated", "SUCCESS");

        return savedCard;
    }

    @Override
    @Transactional
    public Card freezeCard(Long cardId) {
        log.info("Freezing card: {}", cardId);
        Card card = getCardDetails(cardId);
        card.setStatus(CardStatus.FROZEN);
        Card savedCard = cardRepository.save(card);

        auditService.log("FREEZE_CARD", "Card", savedCard.getId().toString(), "SYSTEM", "Card frozen", "SUCCESS");

        return savedCard;
    }

    @Override
    @Transactional
    public Card unfreezeCard(Long cardId) {
        log.info("Unfreezing card: {}", cardId);
        Card card = getCardDetails(cardId);
        if (card.getStatus() != CardStatus.FROZEN) {
            throw new RuntimeException("Card is not frozen");
        }
        card.setStatus(CardStatus.ACTIVE);
        Card savedCard = cardRepository.save(card);

        auditService.log("UNFREEZE_CARD", "Card", savedCard.getId().toString(), "SYSTEM", "Card unfrozen", "SUCCESS");

        return savedCard;
    }

    @Override
    @Transactional
    public Card updateLimits(Long cardId, CardLimitUpdateDto limitDto) {
        log.info("Updating limits for card: {}", cardId);
        Card card = getCardDetails(cardId);

        if (limitDto.getDailyWithdrawalLimit() != null) {
            card.setDailyWithdrawalLimit(limitDto.getDailyWithdrawalLimit());
        }
        if (limitDto.getDailyPurchaseLimit() != null) {
            card.setDailyPurchaseLimit(limitDto.getDailyPurchaseLimit());
        }
        if (limitDto.getContactlessEnabled() != null) {
            card.setContactlessEnabled(limitDto.getContactlessEnabled());
        }
        if (limitDto.getOnlineEnabled() != null) {
            card.setOnlineEnabled(limitDto.getOnlineEnabled());
        }

        return cardRepository.save(card);
    }

    @Override
    public Card getCardDetails(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));
    }

    @Override
    public List<Card> getCustomerCards(Long customerId) {
        // This would ideally join with Account to filter by customer
        // For now, fetching all and filtering (inefficient but works for prototype)
        // Better: Add findByAccountCustomerId in Repository
        return cardRepository.findAll().stream()
                .filter(c -> c.getAccount().getCustomer().getId().equals(customerId))
                .toList();
    }

    @Override
    @Transactional
    public void changePin(Long cardId, String oldPin, String newPin) {
        Card card = getCardDetails(cardId);
        if (!passwordEncoder.matches(oldPin, card.getPin())) {
            throw new RuntimeException("Invalid old PIN");
        }
        card.setPin(passwordEncoder.encode(newPin));
        cardRepository.save(card);

        auditService.log("CHANGE_PIN", "Card", card.getId().toString(), "SYSTEM", "PIN changed", "SUCCESS");
    }

    @Override
    @Transactional
    public Card replaceCard(Long cardId, String reason) {
        log.info("Replacing card: {} due to {}", cardId, reason);
        Card oldCard = getCardDetails(cardId);

        // Block old card
        oldCard.setStatus(CardStatus.BLOCKED);
        cardRepository.save(oldCard);

        // Issue new card with same type and account
        CardApplicationDto newCardDto = CardApplicationDto.builder()
                .accountId(oldCard.getAccount().getId())
                .cardType(oldCard.getCardType())
                .pin("0000") // Temporary PIN, user must reset
                .build();

        return issueCard(newCardDto);
    }

    private String generateCardNumber(CardType type) {
        String prefix = "4"; // Visa
        if (type.toString().contains("PREMIUM"))
            prefix = "5"; // Mastercard

        Random random = new Random();
        StringBuilder sb = new StringBuilder(prefix);
        for (int i = 0; i < 15; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private String generateCVV() {
        return String.format("%03d", new Random().nextInt(1000));
    }
}
