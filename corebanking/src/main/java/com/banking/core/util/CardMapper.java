package com.banking.core.util;

import com.banking.core.dto.CardResponseDto;
import com.banking.core.entity.Card;
import org.springframework.stereotype.Component;

@Component
public class CardMapper {

    public CardResponseDto toDto(Card card) {
        if (card == null) {
            return null;
        }

        return CardResponseDto.builder()
                .id(card.getId())
                .maskedCardNumber(maskPan(card.getCardNumber()))
                .expiryDate(card.getExpiryDate())
                .maskedCvv("***") // Always mask CVV in responses
                .cardType(card.getCardType())
                .status(card.getStatus())
                .accountId(card.getAccount() != null ? card.getAccount().getId() : null)
                .dailyWithdrawalLimit(card.getDailyWithdrawalLimit())
                .dailyPurchaseLimit(card.getDailyPurchaseLimit())
                .contactlessEnabled(card.getContactlessEnabled())
                .onlineEnabled(card.getOnlineEnabled())
                .build();
    }

    private String maskPan(String pan) {
        if (pan == null || pan.length() < 4) {
            return "****";
        }
        // Keep last 4 digits
        return "*".repeat(Math.max(0, pan.length() - 4)) + pan.substring(pan.length() - 4);
    }
}
