package com.banking.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterbankTransferRequest {
    private String fromIban;
    private String toIban;
    private String toBankCode;
    private BigDecimal amount;
    private String currency;
    private String description;
    private String mfaCode;
}
