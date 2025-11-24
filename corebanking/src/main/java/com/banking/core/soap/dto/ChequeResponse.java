package com.banking.core.soap.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChequeResponse {
    private String reference;
    private String status;
    private String message;
    private OffsetDateTime expectedClearingDate;
}
