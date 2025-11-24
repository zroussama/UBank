package com.banking.core.controller;

import com.banking.core.dto.CardApplicationDto;
import com.banking.core.dto.CardLimitUpdateDto;
import com.banking.core.entity.Card;
import com.banking.core.service.ICardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
public class CardController {

    private final ICardService cardService;

    @PostMapping("/apply")
    public ResponseEntity<Card> applyForCard(@RequestBody CardApplicationDto applicationDto) {
        return ResponseEntity.ok(cardService.issueCard(applicationDto));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<Card> activateCard(
            @PathVariable Long id,
            @RequestParam String pin) {
        return ResponseEntity.ok(cardService.activateCard(id, pin));
    }

    @PostMapping("/{id}/freeze")
    public ResponseEntity<Card> freezeCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.freezeCard(id));
    }

    @PostMapping("/{id}/unfreeze")
    public ResponseEntity<Card> unfreezeCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.unfreezeCard(id));
    }

    @PutMapping("/{id}/limits")
    public ResponseEntity<Card> updateLimits(
            @PathVariable Long id,
            @RequestBody CardLimitUpdateDto limitDto) {
        return ResponseEntity.ok(cardService.updateLimits(id, limitDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Card> getCardDetails(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.getCardDetails(id));
    }

    @GetMapping("/my-cards")
    public ResponseEntity<List<Card>> getMyCards(@RequestParam Long customerId) {
        return ResponseEntity.ok(cardService.getCustomerCards(customerId));
    }

    @PostMapping("/{id}/change-pin")
    public ResponseEntity<Void> changePin(
            @PathVariable Long id,
            @RequestParam String oldPin,
            @RequestParam String newPin) {
        cardService.changePin(id, oldPin, newPin);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/replace")
    public ResponseEntity<Card> replaceCard(
            @PathVariable Long id,
            @RequestParam String reason) {
        return ResponseEntity.ok(cardService.replaceCard(id, reason));
    }
}
