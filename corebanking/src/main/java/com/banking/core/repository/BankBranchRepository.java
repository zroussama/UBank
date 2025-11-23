package com.banking.core.repository;

import com.banking.core.entity.BankBranch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BankBranchRepository extends JpaRepository<BankBranch, Long> {
    Optional<BankBranch> findByBranchCode(String branchCode);
}
