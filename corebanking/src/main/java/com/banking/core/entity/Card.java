package com.banking.core.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.banking.core.util.AttributeEncryptor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "card")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_number", nullable = false, unique = true, length = 100)
    @Convert(converter = AttributeEncryptor.class)
    private String cardNumber;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(nullable = false, length = 100)
    @Convert(converter = AttributeEncryptor.class)
    private String cvv;

    @Column(nullable = false)
    private String pin; // Hashed

    @Enumerated(EnumType.STRING)
    @Column(name = "card_type", nullable = false, length = 20)
    private CardType cardType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "daily_withdrawal_limit", precision = 18, scale = 2)
    private BigDecimal dailyWithdrawalLimit;

    @Column(name = "daily_purchase_limit", precision = 18, scale = 2)
    private BigDecimal dailyPurchaseLimit;

    @Column(name = "contactless_enabled")
    private Boolean contactlessEnabled;

    @Column(name = "online_enabled")
    private Boolean onlineEnabled;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
