package com.banking.core.soap.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChequeStatusResponse {
    private String reference;
    private String chequeNumber;
    private String status;
    private BigDecimal amount;
    private OffsetDateTime transactionDate;
    private String reason;
}
