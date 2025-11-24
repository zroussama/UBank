package com.banking.core.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "customer_credit_profile")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerCreditProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", unique = true, nullable = false)
    private Long customerId;

    @Column(name = "credit_score", nullable = false)
    @Builder.Default
    private Integer creditScore = 0;

    @Column(name = "total_loans", nullable = false)
    @Builder.Default
    private Integer totalLoans = 0;

    @Column(name = "active_loans", nullable = false)
    @Builder.Default
    private Integer activeLoans = 0;

    @Column(name = "defaulted_loans", nullable = false)
    @Builder.Default
    private Integer defaultedLoans = 0;

    @Column(name = "total_borrowed", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal totalBorrowed = BigDecimal.ZERO;

    @Column(name = "total_repaid", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal totalRepaid = BigDecimal.ZERO;

    @Column(name = "current_debt", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal currentDebt = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", length = 20)
    @Builder.Default
    private RiskLevel riskLevel = RiskLevel.MEDIUM;

    @Column(name = "risk_flags", columnDefinition = "TEXT")
    private String riskFlags;

    @UpdateTimestamp
    @Column(name = "last_updated")
    private OffsetDateTime lastUpdated;
}
