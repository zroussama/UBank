package com.banking.core.repository;

import com.banking.core.entity.ChequeBookRequest;
import com.banking.core.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChequeBookRequestRepository extends JpaRepository<ChequeBookRequest, Long> {

    List<ChequeBookRequest> findByAccountId(Long accountId);

    List<ChequeBookRequest> findByStatus(RequestStatus status);

    List<ChequeBookRequest> findByAccountIdAndStatus(Long accountId, RequestStatus status);
}
