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
public class LoanApplicationDto {

    private Long accountId;
    private LoanType loanType;
    private BigDecimal requestedAmount;
    private Integer tenure; // in months
    private String purpose;
    private BigDecimal monthlyIncome;
    private String employmentType;
    private String employerName;
}
