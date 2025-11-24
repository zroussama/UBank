package com.banking.core.repository;

import com.banking.core.entity.InstallmentStatus;
import com.banking.core.entity.LoanSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LoanScheduleRepository extends JpaRepository<LoanSchedule, Long> {

    List<LoanSchedule> findByLoanId(Long loanId);

    List<LoanSchedule> findByLoanIdOrderByInstallmentNumber(Long loanId);

    List<LoanSchedule> findByStatus(InstallmentStatus status);

    @Query("SELECT ls FROM LoanSchedule ls WHERE ls.status = 'OVERDUE' OR (ls.status = 'PENDING' AND ls.dueDate < ?1)")
    List<LoanSchedule> findOverdueInstallments(LocalDate currentDate);

    @Query("SELECT ls FROM LoanSchedule ls WHERE ls.loanId = ?1 AND ls.status = 'PENDING' ORDER BY ls.installmentNumber")
    List<LoanSchedule> findPendingInstallmentsByLoanId(Long loanId);
}
