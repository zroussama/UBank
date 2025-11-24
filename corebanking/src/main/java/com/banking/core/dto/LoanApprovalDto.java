package com.banking.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanApprovalDto {

    private Long applicationId;
    private boolean approve;
    private String notes;
    private String rejectionReason;
}
