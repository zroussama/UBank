package com.banking.core.service.impl;

import com.banking.core.entity.Account;
import com.banking.core.entity.AccountType;
import com.banking.core.entity.ChequeBookRequest;
import com.banking.core.entity.RequestStatus;
import com.banking.core.repository.AccountRepository;
import com.banking.core.repository.ChequeBookRequestRepository;
import com.banking.core.service.IChequeBookService;
import com.banking.core.service.ICredibilityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChequeBookService implements IChequeBookService {

    private final ChequeBookRequestRepository chequeBookRequestRepository;
    private final AccountRepository accountRepository;
    private final ICredibilityService credibilityService;

    @Override
    @Transactional
    public ChequeBookRequest requestChequeBook(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Check if account type is CURRENT
        if (account.getAccountType() != AccountType.CURRENT) {
            throw new RuntimeException("Only current accounts can request cheque books");
        }

        // Calculate credibility score
        int score = credibilityService.calculateScore(account);
        log.info("Credibility score for account {}: {}", accountId, score);

        // Check eligibility
        if (!credibilityService.isEligible(account)) {
            throw new RuntimeException(String.format(
                    "Account not eligible for cheque book. Score: %d (minimum: 80)", score));
        }

        // Create request
        ChequeBookRequest request = ChequeBookRequest.builder()
                .account(account)
                .status(RequestStatus.PENDING)
                .credibilityScore(score)
                .build();

        request = chequeBookRequestRepository.save(request);
        log.info("Cheque book request created: {}", request.getId());

        return request;
    }

    @Override
    @Transactional
    public ChequeBookRequest processRequest(Long requestId, boolean approve,
            String processedBy, String rejectionReason) {
        ChequeBookRequest request = chequeBookRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new RuntimeException("Request already processed");
        }

        request.setStatus(approve ? RequestStatus.APPROVED : RequestStatus.REJECTED);
        request.setProcessedAt(OffsetDateTime.now());
        request.setProcessedBy(processedBy);

        if (!approve && rejectionReason != null) {
            request.setRejectionReason(rejectionReason);
        }

        request = chequeBookRequestRepository.save(request);
        log.info("Cheque book request {} {}", requestId, approve ? "approved" : "rejected");

        return request;
    }

    @Override
    public List<ChequeBookRequest> getRequestsByAccount(Long accountId) {
        return chequeBookRequestRepository.findByAccountId(accountId);
    }

    @Override
    public List<ChequeBookRequest> getPendingRequests() {
        return chequeBookRequestRepository.findByStatus(RequestStatus.PENDING);
    }
}
