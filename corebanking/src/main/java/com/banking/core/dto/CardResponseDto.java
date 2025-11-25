package com.banking.core.dto;

import com.banking.core.entity.CardStatus;
import com.banking.core.entity.CardType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
public class CardResponseDto {
    private Long id;
    private String maskedCardNumber;
    private LocalDate expiryDate;
    private String maskedCvv;
    private CardType cardType;
    private CardStatus status;
    private Long accountId;
    private BigDecimal dailyWithdrawalLimit;
    private BigDecimal dailyPurchaseLimit;
    private Boolean contactlessEnabled;
    private Boolean onlineEnabled;
}
