package com.banking.core.service.handler;

import com.banking.core.dto.iso20022.camt054.Camt054Document;
import com.banking.core.entity.InterbankTransfer;
import com.banking.core.entity.TransferStatus;
import com.banking.core.repository.InterbankTransferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Handles inbound ISO 20022 {@code camt.054} bank-to-customer debit/credit notifications.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class Camt054DocumentHandler implements IsoDocumentHandler<Camt054Document> {

    private static final String MESSAGE_TYPE = "camt.054";

    private final IsoSettlementService isoSettlementService;
    private final InterbankTransferRepository interbankTransferRepository;

    @Override
    public boolean supports(String messageType) {
        return MESSAGE_TYPE.equalsIgnoreCase(messageType);
    }

    @Override
    public Class<Camt054Document> getDocumentType() {
        return Camt054Document.class;
    }

    @Override
    @Transactional
    public void handle(Camt054Document doc) {
        log.info("Processing account notification (camt.054)");
        var notificationBody = doc.getBkToCstmrDbtCdtNtfctn();
        if (notificationBody == null || notificationBody.getNtfctn() == null || notificationBody.getNtfctn().isEmpty()) {
            log.warn("camt.054 document contains no account notifications");
            return;
        }

        for (Camt054Document.AccountNotification17 ntf : notificationBody.getNtfctn()) {
            processNotification(ntf);
        }
    }

    private void processNotification(Camt054Document.AccountNotification17 ntf) {
        String iban = ntf.getAcct() != null && ntf.getAcct().getId() != null ? ntf.getAcct().getId().getIban() : null;
        List<Camt054Document.ReportEntry10> entries = ntf.getNtry();
        if (entries == null || entries.isEmpty()) {
            log.info("camt.054 notification {} has no entries", ntf.getId());
            return;
        }

        for (Camt054Document.ReportEntry10 entry : entries) {
            processEntry(iban, ntf.getId(), entry);
        }
    }

    private void processEntry(String iban, String notificationId, Camt054Document.ReportEntry10 entry) {
        BigDecimal amount = entry.getAmt() != null ? entry.getAmt().getValue() : null;
        String currency = entry.getAmt() != null ? entry.getAmt().getCcy() : "";
        boolean isCredit = !"DBIT".equalsIgnoreCase(entry.getCdtDbtInd());
        String status = entry.getSts();
        String entryReference = resolveEntryReference(entry, notificationId);
        String endToEndId = extractEndToEndId(entry);

        String details = String.format("camt.054 entry %s (%s %s %s) for IBAN %s",
                entryReference, isCredit ? "CRDT" : "DBIT", amount, currency, iban);

        if (status == null || "BOOK".equalsIgnoreCase(status)) {
            isoSettlementService.settleAccountEntry(
                    iban,
                    amount,
                    isCredit,
                    "ISO20022:CAMT054:" + entryReference,
                    "ISO20022_ACCOUNT_STATEMENT_ENTRY",
                    details);
        } else {
            isoSettlementService.notify(
                    "ISO20022_ACCOUNT_NOTIFICATION",
                    "Camt054Document",
                    entryReference,
                    details + ", status=" + status,
                    "RECEIVED");
        }

        reconcileTransferIfPresent(endToEndId, entryReference);
    }

    private void reconcileTransferIfPresent(String endToEndId, String entryReference) {
        String lookupRef = isPresent(endToEndId) ? endToEndId : entryReference;
        if (!isPresent(lookupRef)) {
            return;
        }

        interbankTransferRepository.findByReferenceNumber(lookupRef).ifPresent(transfer -> {
            if (transfer.getStatus() == TransferStatus.PENDING) {
                transfer.setStatus(TransferStatus.COMPLETED);
                if (transfer.getCompletedAt() == null) {
                    transfer.setCompletedAt(OffsetDateTime.now());
                }
                interbankTransferRepository.save(transfer);
                log.info("Reconciled InterbankTransfer {} via camt.054", lookupRef);
                isoSettlementService.notify(
                        "ISO20022_RECONCILIATION",
                        "InterbankTransfer",
                        String.valueOf(transfer.getId()),
                        "Reconciled pending interbank transfer via camt.054 entry " + entryReference,
                        "COMPLETED");
            }
        });
    }

    private String resolveEntryReference(Camt054Document.ReportEntry10 entry, String notificationId) {
        if (isPresent(entry.getNtryRef())) {
            return entry.getNtryRef();
        }
        String endToEndId = extractEndToEndId(entry);
        if (isPresent(endToEndId)) {
            return endToEndId;
        }
        return isPresent(notificationId) ? notificationId : UUID.randomUUID().toString();
    }

    private String extractEndToEndId(Camt054Document.ReportEntry10 entry) {
        if (entry.getNtryDtls() == null) {
            return null;
        }
        return entry.getNtryDtls().stream()
                .filter(d -> d.getTxDtls() != null)
                .flatMap(d -> d.getTxDtls().stream())
                .filter(tx -> tx.getRefs() != null)
                .map(tx -> isPresent(tx.getRefs().getEndToEndId())
                        ? tx.getRefs().getEndToEndId()
                        : tx.getRefs().getInstrId())
                .filter(this::isPresent)
                .findFirst()
                .orElse(null);
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
