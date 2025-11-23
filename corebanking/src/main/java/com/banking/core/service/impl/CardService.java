package com.banking.core.service.impl;

import com.banking.core.entity.Card;
import com.banking.core.entity.CardType;
import com.banking.core.entity.Account;
import com.banking.core.repository.CardRepository;
import com.banking.core.repository.AccountRepository;
import com.banking.core.service.ICardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CardService implements ICardService {

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;

    @Override
    public Card createCard(Long accountId, String cardNumber, CardType cardType) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (cardRepository.findByCardNumber(cardNumber).isPresent()) {
            throw new RuntimeException("Card with number " + cardNumber + " already exists");
        }

        Card card = Card.builder()
                .account(account)
                .cardNumber(cardNumber)
                .cardType(cardType)
                .expiryDate(java.time.LocalDate.now().plusYears(3))
                .cvv("123")
                .build();
        return cardRepository.save(card);
    }

    @Override
    public Card getCard(String cardNumber) {
        return cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new RuntimeException("Card not found"));
    }

    @Override
    public List<Card> getCardsByAccount(Long accountId) {
        return cardRepository.findByAccountId(accountId);
    }
}
