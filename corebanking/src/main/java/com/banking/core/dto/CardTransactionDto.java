package com.banking.core.dto;

import com.banking.core.entity.CardTransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardTransactionDto {
    private String cardNumber;
    private BigDecimal amount;
    private String merchant;
    private String location;
    private CardTransactionType type;
    private String pin; // For verification
    private String cvv; // For online verification
}
