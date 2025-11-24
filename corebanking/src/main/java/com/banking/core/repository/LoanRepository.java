package com.banking.core.repository;

import com.banking.core.entity.Loan;
import com.banking.core.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    Optional<Loan> findByLoanNumber(String loanNumber);

    List<Loan> findByCustomerId(Long customerId);

    List<Loan> findByAccountId(Long accountId);

    List<Loan> findByStatus(LoanStatus status);

    @Query("SELECT l FROM Loan l WHERE l.status = 'ACTIVE'")
    List<Loan> findActiveLoans();

    @Query("SELECT l FROM Loan l WHERE l.customerId = ?1 AND l.status = 'ACTIVE'")
    List<Loan> findActiveLoansByCustomerId(Long customerId);
}
