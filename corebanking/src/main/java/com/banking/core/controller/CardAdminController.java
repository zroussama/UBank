package com.banking.core.controller;

import com.banking.core.entity.Card;
import com.banking.core.entity.CardStatus;
import com.banking.core.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/cards")
@RequiredArgsConstructor
public class CardAdminController {

    private final CardRepository cardRepository;

    @GetMapping
    public ResponseEntity<List<Card>> getAllCards() {
        return ResponseEntity.ok(cardRepository.findAll());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Card>> getCardsByStatus(@PathVariable CardStatus status) {
        return ResponseEntity.ok(cardRepository.findByStatus(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Card> getCardDetails(@PathVariable Long id) {
        return cardRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
