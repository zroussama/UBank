package com.banking.core.dto;

import com.banking.core.entity.LoanType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanSimulationRequest {

    private LoanType loanType;
    private BigDecimal amount;
    private Integer tenure; // in months
    private String country; // Optional: for FX conversion
}
