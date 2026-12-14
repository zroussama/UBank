package com.banking.core.service.handler;

import com.banking.core.dto.iso20022.pacs002.Pacs002Document;
import com.banking.core.entity.InterbankTransfer;
import com.banking.core.entity.TransferStatus;
import com.banking.core.repository.InterbankTransferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Handles inbound ISO 20022 {@code pacs.002} payment status reports.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class Pacs002DocumentHandler implements IsoDocumentHandler<Pacs002Document> {

    private static final String MESSAGE_TYPE = "pacs.002";

    private static final Map<String, TransferStatus> STATUS_MAPPING = Map.of(
            "ACCP", TransferStatus.COMPLETED,
            "ACSC", TransferStatus.COMPLETED,
            "ACSP", TransferStatus.COMPLETED,
            "ACCC", TransferStatus.COMPLETED,
            "RJCT", TransferStatus.FAILED,
            "CANC", TransferStatus.FAILED,
            "PDNG", TransferStatus.PENDING,
            "RCVD", TransferStatus.PENDING);

    private final InterbankTransferRepository interbankTransferRepository;
    private final IsoSettlementService isoSettlementService;

    @Override
    public boolean supports(String messageType) {
        return MESSAGE_TYPE.equalsIgnoreCase(messageType);
    }

    @Override
    public Class<Pacs002Document> getDocumentType() {
        return Pacs002Document.class;
    }

    @Override
    @Transactional
    public void handle(Pacs002Document doc) {
        log.info("Processing payment status report (pacs.002)");
        var report = doc.getFiToFIPmtStsRpt();
        if (report == null) {
            log.warn("pacs.002 document has no FIToFIPmtStsRpt body");
            return;
        }

        String groupStatus = report.getOrgnlGrpInfAndSts() != null ? report.getOrgnlGrpInfAndSts().getGrpSts() : null;
        String originalMsgId = report.getOrgnlGrpInfAndSts() != null
                ? report.getOrgnlGrpInfAndSts().getOrgnlMsgId()
                : null;

        List<Pacs002Document.PaymentTransaction110> txStatuses = report.getTxInfAndSts();
        if (txStatuses == null || txStatuses.isEmpty()) {
            updateTransferStatus(originalMsgId, groupStatus, null);
            return;
        }

        for (Pacs002Document.PaymentTransaction110 txStatus : txStatuses) {
            String reference = firstNonBlank(txStatus.getOrgnlEndToEndId(), txStatus.getOrgnlInstrId(), originalMsgId);
            String isoStatus = firstNonBlank(txStatus.getTxSts(), groupStatus);
            String reasonCode = extractReasonCode(txStatus.getStsRsnInf());
            updateTransferStatus(reference, isoStatus, reasonCode);
        }
    }

    private void updateTransferStatus(String reference, String isoStatus, String reasonCode) {
        TransferStatus mappedStatus = isoStatus != null ? STATUS_MAPPING.get(isoStatus.toUpperCase()) : null;
        String safeRef = reference != null ? reference : "UNKNOWN";
        String details = String.format("pacs.002 status=%s, reason=%s, ref=%s", isoStatus, reasonCode, safeRef);

        if (reference == null || reference.isBlank()) {
            isoSettlementService.notify("ISO20022_PAYMENT_STATUS", "InterbankTransfer", safeRef, details, "RECEIVED");
            return;
        }

        Optional<InterbankTransfer> transferOpt = interbankTransferRepository.findByReferenceNumber(reference);
        if (transferOpt.isPresent() && mappedStatus != null) {
            InterbankTransfer transfer = transferOpt.get();
            transfer.setStatus(mappedStatus);
            if (mappedStatus == TransferStatus.COMPLETED && transfer.getCompletedAt() == null) {
                transfer.setCompletedAt(OffsetDateTime.now());
            }
            interbankTransferRepository.save(transfer);
            log.info("Updated InterbankTransfer {} to status={}", reference, mappedStatus);

            isoSettlementService.notify(
                    "ISO20022_PAYMENT_STATUS_UPDATED",
                    "InterbankTransfer",
                    String.valueOf(transfer.getId()),
                    details,
                    mappedStatus.name());
        } else {
            log.info("No matching InterbankTransfer updated for ref={}, isoStatus={}", safeRef, isoStatus);
            isoSettlementService.notify(
                    "ISO20022_PAYMENT_STATUS_RECEIVED",
                    "InterbankTransfer",
                    safeRef,
                    details,
                    mappedStatus != null ? mappedStatus.name() : "UNKNOWN");
        }
    }

    private String extractReasonCode(List<Pacs002Document.StatusReasonInformation12> reasons) {
        if (reasons == null) {
            return null;
        }
        return reasons.stream()
                .filter(r -> r.getRsn() != null && r.getRsn().getCd() != null)
                .map(r -> r.getRsn().getCd())
                .findFirst()
                .orElse(null);
    }

    private String firstNonBlank(String... candidates) {
        for (String candidate : candidates) {
            if (candidate != null && !candidate.isBlank()) {
                return candidate;
            }
        }
        return null;
    }
}
