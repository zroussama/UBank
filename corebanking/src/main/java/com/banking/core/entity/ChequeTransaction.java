package com.banking.core.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "cheque_transaction")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChequeTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cheque_number", nullable = false, unique = true, length = 50)
    private String chequeNumber;

    @Column(name = "issuer_iban", nullable = false, length = 34)
    private String issuerIban;

    @Column(name = "beneficiary_iban", nullable = false, length = 34)
    private String beneficiaryIban;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type; // DEPOSIT or WITHDRAWAL

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ChequeStatus status = ChequeStatus.PENDING;

    @Column(name = "processing_reference", unique = true, length = 50)
    private String processingReference; // CHQ-YYYY-XXXXXX

    @Column(name = "payee_name", length = 255)
    private String payeeName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String reason; // Rejection/bounce reason

    @Column(name = "transaction_date")
    private OffsetDateTime transactionDate;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "processed_at")
    private OffsetDateTime processedAt;

    @Column(name = "cleared_at")
    private OffsetDateTime clearedAt;

    @Column(name = "expected_clearing_date")
    private OffsetDateTime expectedClearingDate;
}
