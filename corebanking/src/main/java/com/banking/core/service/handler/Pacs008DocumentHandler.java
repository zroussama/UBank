package com.banking.core.service.handler;

import com.banking.core.dto.iso20022.pacs008.Pacs008Document;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Handles inbound ISO 20022 {@code pacs.008} credit transfer messages.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class Pacs008DocumentHandler implements IsoDocumentHandler<Pacs008Document> {

    private static final String MESSAGE_TYPE = "pacs.008";

    private final IsoSettlementService isoSettlementService;

    @Override
    public boolean supports(String messageType) {
        return MESSAGE_TYPE.equalsIgnoreCase(messageType);
    }

    @Override
    public Class<Pacs008Document> getDocumentType() {
        return Pacs008Document.class;
    }

    @Override
    @Transactional
    public void handle(Pacs008Document doc) {
        log.info("Processing incoming payment (pacs.008)");
        var payment = doc.getFiToFICstmrCdtTrf();
        if (payment == null || payment.getCdtTrfTxInf() == null || payment.getCdtTrfTxInf().isEmpty()) {
            log.warn("pacs.008 document contains no credit transfer transactions");
            return;
        }

        String msgId = payment.getGrpHdr() != null ? payment.getGrpHdr().getMsgId() : null;
        for (Pacs008Document.CreditTransferTransaction39 txInfo : payment.getCdtTrfTxInf()) {
            processCreditTransfer(txInfo, msgId);
        }
    }

    private void processCreditTransfer(Pacs008Document.CreditTransferTransaction39 txInfo, String msgId) {
        BigDecimal amount = txInfo.getIntrBkSttlmAmt() != null ? txInfo.getIntrBkSttlmAmt().getValue() : null;
        String currency = txInfo.getIntrBkSttlmAmt() != null ? txInfo.getIntrBkSttlmAmt().getCcy() : "";
        String reference = resolveReference(txInfo.getPmtId(), msgId);
        String creditorIban = extractIban(txInfo.getCdtrAcct());

        log.info("Incoming pacs.008 payment ref={}, amount={} {}, creditorIban={}",
                reference, amount, currency, creditorIban);

        String details = String.format("pacs.008 payment %s (%s %s) to IBAN %s",
                reference, amount, currency, creditorIban);

        boolean settled = isoSettlementService.settleAccountEntry(
                creditorIban,
                amount,
                true,
                "ISO20022:PACS008:" + reference,
                "ISO20022_INCOMING_PAYMENT",
                details);

        if (!settled) {
            isoSettlementService.notify(
                    "ISO20022_INCOMING_PAYMENT_RECEIVED",
                    "Pacs008Document",
                    reference,
                    details,
                    "RECEIVED");
        }
    }

    private String resolveReference(Pacs008Document.PaymentIdentification7 pmtId, String msgId) {
        if (pmtId != null) {
            if (isPresent(pmtId.getTxId())) {
                return pmtId.getTxId();
            }
            if (isPresent(pmtId.getEndToEndId())) {
                return pmtId.getEndToEndId();
            }
            if (isPresent(pmtId.getInstrId())) {
                return pmtId.getInstrId();
            }
        }
        return isPresent(msgId) ? msgId : UUID.randomUUID().toString();
    }

    private String extractIban(Pacs008Document.CashAccount38 account) {
        return account != null && account.getId() != null ? account.getId().getIban() : null;
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
