package com.banking.core.repository;

import com.banking.core.entity.InterbankTransfer;
import com.banking.core.entity.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InterbankTransferRepository extends JpaRepository<InterbankTransfer, Long> {

    Optional<InterbankTransfer> findByReferenceNumber(String referenceNumber);

    List<InterbankTransfer> findByFromIban(String fromIban);

    List<InterbankTransfer> findByToIban(String toIban);

    List<InterbankTransfer> findByStatus(TransferStatus status);
}
