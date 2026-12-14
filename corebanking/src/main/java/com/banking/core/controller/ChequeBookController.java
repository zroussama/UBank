package com.banking.core.controller;

import com.banking.core.dto.ChequeBookRequestDto;
import com.banking.core.dto.ChequeBookResponseDto;
import com.banking.core.dto.CredibilityScoreDto;
import com.banking.core.entity.Account;
import com.banking.core.entity.ChequeBookRequest;
import com.banking.core.security.IAuthenticatedUserResolver;
import com.banking.core.service.IAccountService;
import com.banking.core.service.IChequeBookService;
import com.banking.core.service.ICredibilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cheque-books")
@RequiredArgsConstructor
public class ChequeBookController {

    private final IChequeBookService chequeBookService;
    private final ICredibilityService credibilityService;
    private final IAccountService accountService;
    private final IAuthenticatedUserResolver authenticatedUserResolver;

    @PostMapping("/request")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<ChequeBookResponseDto> requestChequeBook(@RequestBody ChequeBookRequestDto request) {
        ChequeBookRequest chequeBookRequest = chequeBookService.requestChequeBook(request.getAccountId());

        ChequeBookResponseDto response = ChequeBookResponseDto.builder()
                .requestId(chequeBookRequest.getId())
                .status(chequeBookRequest.getStatus().name())
                .credibilityScore(chequeBookRequest.getCredibilityScore())
                .requestedAt(chequeBookRequest.getRequestedAt())
                .message("Cheque book request submitted successfully")
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/process")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ChequeBookResponseDto> processRequest(
            @RequestParam Long requestId,
            @RequestParam boolean approve,
            @RequestParam(required = false) String rejectionReason,
            Authentication authentication) {

        String processedBy = authenticatedUserResolver.getCurrentUsername(authentication);

        ChequeBookRequest processed = chequeBookService.processRequest(
                requestId, approve, processedBy, rejectionReason);

        ChequeBookResponseDto response = ChequeBookResponseDto.builder()
                .requestId(processed.getId())
                .status(processed.getStatus().name())
                .credibilityScore(processed.getCredibilityScore())
                .requestedAt(processed.getRequestedAt())
                .message(approve ? "Request approved" : "Request rejected")
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-requests")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<ChequeBookRequest>> getMyRequests(@RequestParam Long accountId) {
        List<ChequeBookRequest> requests = chequeBookService.getRequestsByAccount(accountId);
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ChequeBookRequest>> getPendingRequests() {
        List<ChequeBookRequest> requests = chequeBookService.getPendingRequests();
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/credibility/{accountId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<CredibilityScoreDto> getCredibilityScore(@PathVariable Long accountId) {
        Account account = accountService.getAccount(accountId);

        int score = credibilityService.calculateScore(account);
        boolean eligible = credibilityService.isEligible(account);
        Map<String, Integer> breakdown = credibilityService.getScoreBreakdown(account);

        CredibilityScoreDto response = CredibilityScoreDto.builder()
                .accountId(accountId)
                .score(score)
                .eligible(eligible)
                .breakdown(breakdown)
                .build();

        return ResponseEntity.ok(response);
    }
}
