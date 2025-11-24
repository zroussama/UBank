package com.banking.core.dto;

import com.banking.core.entity.SavingsAccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SavingsAccountDto {

    private SavingsAccountType accountType;
    private BigDecimal initialDeposit;
    private String currency;
    private Integer tenureMonths; // For FIXED_TERM
    private Long guardianCustomerId; // For CHILDREN accounts
}
