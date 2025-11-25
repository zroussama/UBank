package com.banking.core.controller;

import com.banking.core.dto.*;
import com.banking.core.entity.InterbankTransfer;
import com.banking.core.service.IFXService;
import com.banking.core.service.ITransferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transfer")
@RequiredArgsConstructor
public class TransferController {

    private final ITransferService transferService;
    private final IFXService fxService;

    @PostMapping("/same-bank")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<TransferResponse> transferSameBank(@RequestBody TransferRequest request) {
        transferService.transferSameBank(
                request.getFromIban(),
                request.getToIban(),
                request.getAmount(),
                request.getReference());

        TransferResponse response = TransferResponse.builder()
                .status("COMPLETED")
                .timestamp(OffsetDateTime.now())
                .message("Transfer completed successfully")
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/interbank")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<InterbankTransferResponse> transferInterbank(@RequestBody InterbankTransferRequest request) {
        InterbankTransfer transfer = transferService.transferInterbank(
                request.getFromIban(),
                request.getToIban(),
                request.getToBankCode(),
                request.getAmount(),
                request.getCurrency(),
                request.getDescription(),
                request.getMfaCode());

        InterbankTransferResponse response = InterbankTransferResponse.builder()
                .transferId(transfer.getId())
                .referenceNumber(transfer.getReferenceNumber())
                .status(transfer.getStatus().name())
                .fee(transfer.getFee())
                .estimatedCompletion(transfer.getCompletedAt())
                .message("Interbank transfer initiated successfully")
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/{iban}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<InterbankTransfer>> getTransferHistory(@PathVariable String iban) {
        List<InterbankTransfer> history = transferService.getTransferHistory(iban);
        return ResponseEntity.ok(history);
    }

    @PostMapping("/fx/convert")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<FXConversionResponse> convertCurrency(@RequestBody FXConversionRequest request) {
        BigDecimal rate = fxService.getRate(request.getFromCurrency(), request.getToCurrency());
        BigDecimal convertedAmount = fxService.convert(
                request.getFromCurrency(),
                request.getToCurrency(),
                request.getAmount());

        FXConversionResponse response = FXConversionResponse.builder()
                .fromCurrency(request.getFromCurrency())
                .toCurrency(request.getToCurrency())
                .fromAmount(request.getAmount())
                .toAmount(convertedAmount)
                .rate(rate)
                .timestamp(OffsetDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/fx/rate/{pair}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<BigDecimal> getExchangeRate(@PathVariable String pair) {
        String[] currencies = pair.split("-");
        if (currencies.length != 2) {
            return ResponseEntity.badRequest().build();
        }

        BigDecimal rate = fxService.getRate(currencies[0], currencies[1]);
        return ResponseEntity.ok(rate);
    }
}
