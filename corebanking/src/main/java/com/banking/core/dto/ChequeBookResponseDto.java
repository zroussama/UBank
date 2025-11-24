package com.banking.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChequeBookResponseDto {
    private Long requestId;
    private String status;
    private Integer credibilityScore;
    private OffsetDateTime requestedAt;
    private String message;
}
