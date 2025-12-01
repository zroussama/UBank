package com.banking.core.service;

import com.banking.core.dto.*;
import com.banking.core.entity.Card;

import java.util.List;

public interface ICardService {
    Card issueCard(CardApplicationDto applicationDto);

    Card activateCard(Long cardId, String pin);

    Card freezeCard(Long cardId);

    Card unfreezeCard(Long cardId);

    Card updateLimits(Long cardId, CardLimitUpdateDto limitDto);

    Card getCardDetails(Long cardId);

    List<Card> getCustomerCards(Long customerId);

    void changePin(Long cardId, String oldPin, String newPin);

    Card replaceCard(Long cardId, String reason);
}
