package com.banking.core.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CredibilityScoreDto {
    private Long accountId;
    private Integer score;
    private Boolean eligible;
    private Map<String, Integer> breakdown;
}
