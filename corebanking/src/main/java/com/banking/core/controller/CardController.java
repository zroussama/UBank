package com.banking.core.controller;

import com.banking.core.dto.CardApplicationDto;
import com.banking.core.dto.CardLimitUpdateDto;
import com.banking.core.dto.CardResponseDto;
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
    private final com.banking.core.util.CardMapper cardMapper;

    @PostMapping("/apply")
    public ResponseEntity<CardResponseDto> applyForCard(@RequestBody CardApplicationDto applicationDto) {
        Card card = cardService.issueCard(applicationDto);
        return ResponseEntity.ok(cardMapper.toDto(card));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<CardResponseDto> activateCard(
            @PathVariable Long id,
            @RequestParam String pin) {
        Card card = cardService.activateCard(id, pin);
        return ResponseEntity.ok(cardMapper.toDto(card));
    }

    @PostMapping("/{id}/freeze")
    public ResponseEntity<CardResponseDto> freezeCard(@PathVariable Long id) {
        Card card = cardService.freezeCard(id);
        return ResponseEntity.ok(cardMapper.toDto(card));
    }

    @PostMapping("/{id}/unfreeze")
    public ResponseEntity<CardResponseDto> unfreezeCard(@PathVariable Long id) {
        Card card = cardService.unfreezeCard(id);
        return ResponseEntity.ok(cardMapper.toDto(card));
    }

    @PutMapping("/{id}/limits")
    public ResponseEntity<CardResponseDto> updateLimits(
            @PathVariable Long id,
            @RequestBody CardLimitUpdateDto limitDto) {
        Card card = cardService.updateLimits(id, limitDto);
        return ResponseEntity.ok(cardMapper.toDto(card));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CardResponseDto> getCardDetails(@PathVariable Long id) {
        Card card = cardService.getCardDetails(id);
        return ResponseEntity.ok(cardMapper.toDto(card));
    }

    @GetMapping("/my-cards")
    public ResponseEntity<List<CardResponseDto>> getMyCards(@RequestParam Long customerId) {
        List<Card> cards = cardService.getCustomerCards(customerId);
        List<CardResponseDto> dtos = cards.stream()
                .map(cardMapper::toDto)
                .toList();
        return ResponseEntity.ok(dtos);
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
    public ResponseEntity<CardResponseDto> replaceCard(
            @PathVariable Long id,
            @RequestParam String reason) {
        Card card = cardService.replaceCard(id, reason);
        return ResponseEntity.ok(cardMapper.toDto(card));
    }
}
