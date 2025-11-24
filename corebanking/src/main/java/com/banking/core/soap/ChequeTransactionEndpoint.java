package com.banking.core.soap;

import com.banking.core.entity.ChequeTransaction;
import com.banking.core.service.IChequeTransactionService;
import com.banking.core.soap.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

/**
 * SOAP Endpoint for Cheque Transaction Operations
 * Namespace: http://ubank.com/soap/cheques
 * WSDL: http://localhost:8085/ws/cheques.wsdl
 */
@Endpoint
@RequiredArgsConstructor
@Slf4j
public class ChequeTransactionEndpoint {

    private static final String NAMESPACE = "http://ubank.com/soap/cheques";

    private final IChequeTransactionService chequeTransactionService;

    @PayloadRoot(namespace = NAMESPACE, localPart = "ChequeRequest")
    @ResponsePayload
    public ChequeResponse registerCheque(@RequestPayload ChequeRequest request) {
        log.info("SOAP: Registering cheque {}", request.getChequeNumber());

        try {
            ChequeTransaction cheque = chequeTransactionService.registerCheque(
                    request.getChequeNumber(),
                    request.getIssuerIban(),
                    request.getBeneficiaryIban(),
                    request.getAmount());

            return ChequeResponse.builder()
                    .reference(cheque.getProcessingReference())
                    .status(cheque.getStatus().name())
                    .message("Cheque registered successfully for clearing")
                    .expectedClearingDate(cheque.getExpectedClearingDate())
                    .build();

        } catch (Exception e) {
            log.error("Error registering cheque: {}", e.getMessage());
            return ChequeResponse.builder()
                    .reference("ERROR")
                    .status("REJECTED")
                    .message("Error: " + e.getMessage())
                    .build();
        }
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "ProcessChequeRequest")
    @ResponsePayload
    public ChequeResponse processCheque(@RequestPayload ProcessChequeRequest request) {
        log.info("SOAP: Processing cheque {}", request.getReference());

        try {
            ChequeTransaction cheque = chequeTransactionService.processCheque(request.getReference());

            String message;
            if ("ACCEPTED".equals(cheque.getStatus().name())) {
                message = "Cheque cleared successfully. Funds transferred.";
            } else if ("BOUNCED".equals(cheque.getStatus().name())) {
                message = "Cheque bounced: " + cheque.getReason();
            } else {
                message = "Cheque rejected: " + cheque.getReason();
            }

            return ChequeResponse.builder()
                    .reference(cheque.getProcessingReference())
                    .status(cheque.getStatus().name())
                    .message(message)
                    .build();

        } catch (Exception e) {
            log.error("Error processing cheque: {}", e.getMessage());
            return ChequeResponse.builder()
                    .reference(request.getReference())
                    .status("REJECTED")
                    .message("Error: " + e.getMessage())
                    .build();
        }
    }

    @PayloadRoot(namespace = NAMESPACE, localPart = "ChequeStatusRequest")
    @ResponsePayload
    public ChequeStatusResponse getChequeStatus(@RequestPayload ChequeStatusRequest request) {
        log.info("SOAP: Getting cheque status {}", request.getReference());

        try {
            ChequeTransaction cheque = chequeTransactionService.getChequeStatus(request.getReference());

            return ChequeStatusResponse.builder()
                    .reference(cheque.getProcessingReference())
                    .chequeNumber(cheque.getChequeNumber())
                    .status(cheque.getStatus().name())
                    .amount(cheque.getAmount())
                    .transactionDate(cheque.getTransactionDate())
                    .reason(cheque.getReason())
                    .build();

        } catch (Exception e) {
            log.error("Error getting cheque status: {}", e.getMessage());
            throw new RuntimeException("Cheque not found: " + request.getReference());
        }
    }
}
