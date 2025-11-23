package com.banking.core.service;

import com.banking.core.entity.Card;
import com.banking.core.entity.CardType;

import java.util.List;

public interface ICardService {
    Card createCard(Long accountId, String cardNumber, CardType cardType);

    Card getCard(String cardNumber);

    List<Card> getCardsByAccount(Long accountId);
}
