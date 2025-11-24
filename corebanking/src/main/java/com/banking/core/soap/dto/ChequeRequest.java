package com.banking.core.soap.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChequeRequest {
    private String chequeNumber;
    private String issuerIban;
    private String beneficiaryIban;
    private BigDecimal amount;
}
