package com.banking.core.controller;

import com.banking.core.entity.Card;
import com.banking.core.entity.CardType;
import com.banking.core.service.ICardService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final ICardService cardService;

    @PostMapping
    public Card createCard(@RequestBody CreateCardRequest request) {
        return cardService.createCard(
                request.getAccountId(),
                request.getCardNumber(),
                request.getCardType());
    }

    @GetMapping("/{cardNumber}")
    public Card getCard(@PathVariable String cardNumber) {
        return cardService.getCard(cardNumber);
    }

    @GetMapping("/account/{accountId}")
    public List<Card> getCardsByAccount(@PathVariable Long accountId) {
        return cardService.getCardsByAccount(accountId);
    }

    @Data
    public static class CreateCardRequest {
        private Long accountId;
        private String cardNumber;
        private CardType cardType;
    }
}
