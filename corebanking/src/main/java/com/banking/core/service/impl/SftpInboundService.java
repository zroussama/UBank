package com.banking.core.service.impl;

import com.banking.core.service.handler.IsoDocumentHandlerFactory;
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
    private final IsoDocumentHandlerFactory documentHandlerFactory;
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

            // Dispatch to matching SOLID handler
            documentHandlerFactory.dispatch(messageType, document);

        } catch (IOException e) {
            log.error("Error reading file: {}", file.getName(), e);
            archiveService.archiveMessage("Error reading file: " + file.getName(), "UNKNOWN", "INBOUND", "FAILED");
        } catch (Exception e) {
            log.error("Error processing file: {}", file.getName(), e);
            archiveService.archiveMessage("Error processing file: " + file.getName(), "UNKNOWN", "INBOUND", "FAILED");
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
