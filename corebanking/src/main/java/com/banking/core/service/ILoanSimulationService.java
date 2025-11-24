package com.banking.core.service;

import com.banking.core.dto.LoanSimulationRequest;
import com.banking.core.dto.LoanSimulationResponse;

public interface ILoanSimulationService {

    /**
     * Simulate loan for non-authenticated users
     * Provides calculation preview without requiring login
     */
    LoanSimulationResponse simulateLoan(LoanSimulationRequest request);
}
