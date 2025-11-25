package com.banking.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "revenue_entry")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RevenueEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RevenueType type;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal amount; // profit made

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "account_id")
    private Long accountId; // optional: who generated

    @Column(name = "transaction_id")
    private Long transactionId; // optional link

    @Column(name = "date_recorded", nullable = false)
    private LocalDate dateRecorded;

    @Column(length = 50)
    private String country; // optional for country-specific

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;
}
