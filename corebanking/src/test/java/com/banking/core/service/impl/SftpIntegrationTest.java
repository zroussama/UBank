package com.banking.core.service.impl;

import com.banking.core.CorebankingApplication;
import com.banking.core.entity.MessageArchive;
import com.banking.core.repository.MessageArchiveRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CorebankingApplication.class)
@ActiveProfiles("test")
class SftpIntegrationTest {

    @Autowired
    private SftpOutboundService outboundService;

    @Autowired
    private SftpInboundService inboundService;

    @Autowired
    private MessageArchiveRepository archiveRepository;

    // Only mock the SFTP message source to prevent actual SFTP polling during tests
    @MockitoBean
    private org.springframework.integration.sftp.inbound.SftpInboundFileSynchronizingMessageSource sftpMessageSource;

    @Test
    @DisplayName("Outbound flow - Archives message after sending")
    void testOutboundFlow() {
        // Arrange
        String xml = "<Document>...</Document>";
        String type = "pain.001";

        // Act - Note: This will attempt real SFTP send which will fail, but should
        // still archive
        try {
            outboundService.sendFile(xml, type);
        } catch (Exception e) {
            // Expected - SFTP connection will fail in test environment
        }

        // Assert
        List<MessageArchive> archives = archiveRepository.findAll();
        assertTrue(archives.stream().anyMatch(a -> a.getMessageType().equals(type) &&
                a.getDirection().equals("OUTBOUND")));
    }

    @Test
    @DisplayName("Inbound flow - Archives and parses message")
    void testInboundFlow() throws Exception {
        // Arrange
        File tempFile = File.createTempFile("pacs.008", ".xml");
        Files.writeString(tempFile.toPath(),
                "<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pacs.008.001.08\">pacs.008 content</Document>");

        // Act
        inboundService.handleIncomingFile(tempFile);

        // Assert
        List<MessageArchive> archives = archiveRepository.findAll();
        assertTrue(archives.stream().anyMatch(a -> a.getMessageType().equals("pacs.008") &&
                a.getDirection().equals("INBOUND") &&
                a.getStatus().equals("RECEIVED")));

        // Cleanup
        tempFile.delete();
    }
}
