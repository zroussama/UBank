package com.banking.core.service;

import com.banking.core.entity.ChequeBookRequest;

import java.util.List;

public interface IChequeBookService {

    /**
     * Request a cheque book for an account
     * 
     * @param accountId the account ID
     * @return created cheque book request
     * @throws RuntimeException if account not eligible
     */
    ChequeBookRequest requestChequeBook(Long accountId);

    /**
     * Process a cheque book request (admin only)
     * 
     * @param requestId       the request ID
     * @param approve         true to approve, false to reject
     * @param processedBy     admin username
     * @param rejectionReason reason if rejected
     * @return updated request
     */
    ChequeBookRequest processRequest(Long requestId, boolean approve, String processedBy, String rejectionReason);

    /**
     * Get all requests for an account
     * 
     * @param accountId the account ID
     * @return list of requests
     */
    List<ChequeBookRequest> getRequestsByAccount(Long accountId);

    /**
     * Get all pending requests (admin only)
     * 
     * @return list of pending requests
     */
    List<ChequeBookRequest> getPendingRequests();
}
