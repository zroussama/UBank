package com.banking.core.repository;

import com.banking.core.entity.ChequeTransaction;
import com.banking.core.entity.ChequeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChequeTransactionRepository extends JpaRepository<ChequeTransaction, Long> {

    Optional<ChequeTransaction> findByChequeNumber(String chequeNumber);

    List<ChequeTransaction> findByIssuerIban(String issuerIban);

    List<ChequeTransaction> findByBeneficiaryIban(String beneficiaryIban);

    List<ChequeTransaction> findByStatus(ChequeStatus status);

    Optional<ChequeTransaction> findByProcessingReference(String processingReference);

    List<ChequeTransaction> findByIssuerIbanAndStatus(String issuerIban, ChequeStatus status);
}
