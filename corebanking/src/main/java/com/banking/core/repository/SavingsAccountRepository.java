package com.banking.core.repository;

import com.banking.core.entity.SavingsAccount;
import com.banking.core.entity.SavingsAccountType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavingsAccountRepository extends JpaRepository<SavingsAccount, Long> {

    List<SavingsAccount> findByCustomerId(Long customerId);

    List<SavingsAccount> findByAccountType(SavingsAccountType accountType);

    @Query("SELECT s FROM SavingsAccount s WHERE s.active = true")
    List<SavingsAccount> findActiveAccounts();

    Optional<SavingsAccount> findByAccountNumber(String accountNumber);

    Optional<SavingsAccount> findByIban(String iban);
}
