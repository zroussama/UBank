package com.banking.core.repository;

import com.banking.core.entity.SavingsTransaction;
import com.banking.core.entity.SavingsTransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SavingsTransactionRepository extends JpaRepository<SavingsTransaction, Long> {

    List<SavingsTransaction> findBySavingsAccountId(Long savingsAccountId);

    List<SavingsTransaction> findByTransactionType(SavingsTransactionType transactionType);

    List<SavingsTransaction> findBySavingsAccountIdOrderByTransactionDateDesc(Long savingsAccountId);
}
