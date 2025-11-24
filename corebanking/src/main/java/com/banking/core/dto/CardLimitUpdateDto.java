package com.banking.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardLimitUpdateDto {
    private BigDecimal dailyWithdrawalLimit;
    private BigDecimal dailyPurchaseLimit;
    private Boolean contactlessEnabled;
    private Boolean onlineEnabled;
}
