package com.banking.core.repository;

import com.banking.core.entity.LoanTransaction;
import com.banking.core.entity.LoanTransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanTransactionRepository extends JpaRepository<LoanTransaction, Long> {

    List<LoanTransaction> findByLoanId(Long loanId);

    Optional<LoanTransaction> findByReference(String reference);

    List<LoanTransaction> findByLoanIdAndTransactionType(Long loanId, LoanTransactionType transactionType);

    List<LoanTransaction> findByLoanIdOrderByTransactionDateDesc(Long loanId);
}
