package com.banking.core.soap;

import com.banking.core.service.IAccountService;
import com.banking.core.soap.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.math.BigDecimal;

@Endpoint
@RequiredArgsConstructor
public class TransactionEndpoint {

    private static final String NAMESPACE_URI = "http://banking.com/core/soap";

    private final IAccountService accountService;

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "depositRequest")
    @ResponsePayload
    public DepositResponse deposit(@RequestPayload DepositRequest request) {
        BigDecimal newBalance = accountService.deposit(request.getIban(), request.getAmount());
        DepositResponse response = new DepositResponse();
        response.setNewBalance(newBalance);
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "withdrawRequest")
    @ResponsePayload
    public WithdrawResponse withdraw(@RequestPayload WithdrawRequest request) {
        BigDecimal newBalance = accountService.withdraw(request.getIban(), request.getAmount());
        WithdrawResponse response = new WithdrawResponse();
        response.setNewBalance(newBalance);
        return response;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "transferRequest")
    @ResponsePayload
    public TransferResponse transfer(@RequestPayload TransferRequest request) {
        accountService.transfer(request.getFromIban(), request.getToIban(), request.getAmount());
        TransferResponse response = new TransferResponse();
        response.setStatus("SUCCESS");
        return response;
    }
}
