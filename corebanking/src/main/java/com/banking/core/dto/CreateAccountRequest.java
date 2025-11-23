package com.banking.core.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateAccountRequest {
    private Long customerId;
    private String iban;
    private BigDecimal balance;
    private String currency;
}
