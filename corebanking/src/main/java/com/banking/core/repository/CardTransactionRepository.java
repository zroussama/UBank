package com.banking.core.repository;

import com.banking.core.entity.CardTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {
    List<CardTransaction> findByCardIdOrderByTransactionDateDesc(Long cardId);

    List<CardTransaction> findByReference(String reference);
}
