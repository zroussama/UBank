package com.banking.core.service;

import com.banking.core.dto.LoanApplicationDto;
import com.banking.core.dto.LoanApprovalDto;
import com.banking.core.entity.LoanApplication;

import java.util.List;

public interface ILoanApplicationService {

    /**
     * Submit a new loan application
     */
    LoanApplication submitApplication(Long customerId, LoanApplicationDto applicationDto);

    /**
     * Process application (approve or reject)
     */
    LoanApplication processApplication(LoanApprovalDto approvalDto, Long processedBy);

    /**
     * Get application by ID
     */
    LoanApplication getApplicationById(Long applicationId);

    /**
     * Get all pending applications
     */
    List<LoanApplication> getPendingApplications();

    /**
     * Get customer's applications
     */
    List<LoanApplication> getCustomerApplications(Long customerId);

    /**
     * Get application status
     */
    String getApplicationStatus(Long applicationId);
}
