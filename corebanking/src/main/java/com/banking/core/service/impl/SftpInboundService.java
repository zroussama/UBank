package com.banking.core.service.impl;

import com.banking.core.dto.iso20022.camt054.Camt054Document;
import com.banking.core.dto.iso20022.pacs002.Pacs002Document;
import com.banking.core.dto.iso20022.pacs008.Pacs008Document;
import com.banking.core.service.parser.IsoParser;
import com.banking.core.service.parser.IsoParserFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

@Service
@Slf4j
@RequiredArgsConstructor
public class SftpInboundService {

    private final IsoParserFactory parserFactory;
    private final MessageArchiveService archiveService;

    @ServiceActivator(inputChannel = "sftpInboundChannel")
    public void handleIncomingFile(File file) {
        log.info("Received file from SFTP: {}", file.getName());

        try {
            String content = Files.readString(file.toPath());
            String messageType = determineMessageType(content);

            log.info("Detected message type: {}", messageType);

            // Archive first
            archiveService.archiveMessage(content, messageType, "INBOUND", "RECEIVED");

            // Parse
            IsoParser<?> parser = parserFactory.getParser(messageType);
            Object document = parser.parse(content);

            log.info("Successfully parsed {} message", messageType);

            // Process the parsed document
            processDocument(document, messageType);

        } catch (IOException e) {
            log.error("Error reading file: {}", file.getName(), e);
            archiveService.archiveMessage("Error reading file: " + file.getName(), "UNKNOWN", "INBOUND", "FAILED");
        } catch (Exception e) {
            log.error("Error processing file: {}", file.getName(), e);
            archiveService.archiveMessage("Error processing file: " + file.getName(), "UNKNOWN", "INBOUND", "FAILED");
        }
    }

    /**
     * Process the parsed ISO 20022 document based on its type
     */
    private void processDocument(Object document, String messageType) {
        log.info("Processing {} document", messageType);

        if (document instanceof Pacs008Document) {
            processIncomingPayment((Pacs008Document) document);
        } else if (document instanceof Pacs002Document) {
            processPaymentStatus((Pacs002Document) document);
        } else if (document instanceof Camt054Document) {
            processAccountNotification((Camt054Document) document);
        } else {
            log.warn("Unknown document type: {}", document.getClass().getName());
        }
    }

    /**
     * Process incoming payment instruction (pacs.008)
     */
    private void processIncomingPayment(Pacs008Document doc) {
        log.info("Processing incoming payment (pacs.008)");

        // Extract payment information
        var payment = doc.getFiToFICstmrCdtTrf();
        if (payment != null && payment.getCdtTrfTxInf() != null && !payment.getCdtTrfTxInf().isEmpty()) {
            var txInfo = payment.getCdtTrfTxInf().get(0);
            log.info("Payment amount: {} {}",
                    txInfo.getIntrBkSttlmAmt().getValue(),
                    txInfo.getIntrBkSttlmAmt().getCcy());

            // TODO: Create transaction record in database
            // TODO: Update account balances
            // TODO: Send confirmation notification
        }
    }

    /**
     * Process payment status report (pacs.002)
     */
    private void processPaymentStatus(Pacs002Document doc) {
        log.info("Processing payment status (pacs.002)");

        // Extract status information
        var statusReport = doc.getFiToFIPmtStsRpt();
        if (statusReport != null && statusReport.getTxInfAndSts() != null && !statusReport.getTxInfAndSts().isEmpty()) {
            var txStatus = statusReport.getTxInfAndSts().get(0);
            log.info("Transaction status update received");

            // TODO: Update transaction status in database
            // TODO: Notify relevant parties of status change
        }
    }

    /**
     * Process account notification (camt.054)
     */
    private void processAccountNotification(Camt054Document doc) {
        log.info("Processing account notification (camt.054)");

        // Extract notification information
        var notification = doc.getBkToCstmrDbtCdtNtfctn();
        if (notification != null && notification.getNtfctn() != null && !notification.getNtfctn().isEmpty()) {
            var ntf = notification.getNtfctn().get(0);
            log.info("Account notification received");

            // TODO: Process account entries
            // TODO: Update account statement
            // TODO: Trigger reconciliation if needed
        }
    }

    private String determineMessageType(String content) {
        if (content.contains("pacs.008"))
            return "pacs.008";
        if (content.contains("pacs.002"))
            return "pacs.002";
        if (content.contains("camt.054"))
            return "camt.054";
        return "UNKNOWN";
    }
}
