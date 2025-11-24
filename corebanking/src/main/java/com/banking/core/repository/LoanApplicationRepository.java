package com.banking.core.repository;

import com.banking.core.entity.LoanApplication;
import com.banking.core.entity.LoanStatus;
import com.banking.core.entity.LoanType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {

    Optional<LoanApplication> findByApplicationNumber(String applicationNumber);

    List<LoanApplication> findByCustomerId(Long customerId);

    List<LoanApplication> findByStatus(LoanStatus status);

    List<LoanApplication> findByLoanType(LoanType loanType);

    @Query("SELECT la FROM LoanApplication la WHERE la.status = 'PENDING' ORDER BY la.applicationDate")
    List<LoanApplication> findPendingApplications();

    @Query("SELECT la FROM LoanApplication la WHERE la.customerId = ?1 AND la.status = 'PENDING'")
    List<LoanApplication> findPendingApplicationsByCustomerId(Long customerId);
}
