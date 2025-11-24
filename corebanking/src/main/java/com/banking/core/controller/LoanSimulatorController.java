package com.banking.core.controller;

import com.banking.core.dto.LoanSimulationRequest;
import com.banking.core.dto.LoanSimulationResponse;
import com.banking.core.service.ILoanSimulationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Public loan simulator controller (no authentication required)
 * Allows users to explore loan options before creating an account
 */
@RestController
@RequestMapping("/api/v1/public/loans")
@RequiredArgsConstructor
@Slf4j
public class LoanSimulatorController {

    private final ILoanSimulationService simulationService;

    /**
     * Simulate loan calculation (public endpoint)
     * No authentication required - encourages user engagement
     */
    @PostMapping("/simulate")
    public ResponseEntity<LoanSimulationResponse> simulateLoan(
            @RequestBody LoanSimulationRequest request) {

        log.info("Public loan simulation request: type={}, amount={}, tenure={}",
                request.getLoanType(), request.getAmount(), request.getTenure());

        LoanSimulationResponse response = simulationService.simulateLoan(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Get loan information (public endpoint)
     * Provides general information about loan types
     */
    @GetMapping("/info")
    public ResponseEntity<String> getLoanInfo() {
        String info = """
                UBank Loan Types:

                1. CONSUMER (Personal): 1,000-50,000 TND, 8-12%, 12-60 months
                2. AUTO (Vehicle): 5,000-100,000 TND, 7-10%, 12-84 months
                3. BUSINESS (SME): 10,000-200,000 TND, 9-14%, 12-120 months
                4. MORTGAGE (Home): 50,000-500,000 TND, 5-7%, 120-300 months
                5. CONSTRUCTION: 50,000-500,000 TND, 6-9%, 120-300 months
                6. EDUCATION (Student): 2,000-30,000 TND, 4-7%, 24-120 months
                7. DEBT_CONSOLIDATION: 5,000-100,000 TND, 6-10%, 12-60 months

                Note: Rates shown are base rates. Actual rates depend on your credit profile.
                Create an account to get personalized rates and apply for loans.
                """;

        return ResponseEntity.ok(info);
    }
}
