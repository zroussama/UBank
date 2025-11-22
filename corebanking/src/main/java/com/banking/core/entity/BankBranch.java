package com.banking.core.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "bank_branch")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankBranch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String branchCode; // TODO: branch code

    @Column(nullable = false)
    private String name; // TODO: branch name

    @Column(nullable = false)
    private String address; // TODO: branch address

    @Column(nullable = false, updatable = false)
    @CreationTimestamp // TODO: annotation to auto-set createdAt
    private OffsetDateTime createdAt;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL)
    private List<Account> accounts;
}
