package com.banking.core.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "interest_schedule")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterestSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "savings_account_id", nullable = false)
    private Long savingsAccountId;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Column(name = "interest_accrued", nullable = false, precision = 18, scale = 2)
    private BigDecimal interestAccrued;

    @Column(nullable = false)
    @Builder.Default
    private Boolean posted = false;

    @Column(name = "posted_date")
    private OffsetDateTime postedDate;
}
