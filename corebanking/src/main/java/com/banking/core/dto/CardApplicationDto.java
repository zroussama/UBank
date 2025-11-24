package com.banking.core.dto;

import com.banking.core.entity.CardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardApplicationDto {
    private Long accountId;
    private CardType cardType;
    private String pin;
}
