package com.banking.core.dto;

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
public class InterbankTransferResponse {
    private Long transferId;
    private String referenceNumber;
    private String status;
    private BigDecimal fee;
    private OffsetDateTime estimatedCompletion;
    private String message;
}
