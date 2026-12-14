package com.banking.core.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SftpOutboundService {

    private final MessageChannel sftpOutboundChannel;
    private final MessageArchiveService archiveService;

    public SftpOutboundService(
            @Qualifier("sftpOutboundChannel") MessageChannel sftpOutboundChannel,
            MessageArchiveService archiveService) {
        this.sftpOutboundChannel = sftpOutboundChannel;
        this.archiveService = archiveService;
    }

    public void sendFile(String xmlContent, String messageType) {
        log.info("Sending {} to SFTP...", messageType);

        Message<String> message = MessageBuilder.withPayload(xmlContent)
                .setHeader("messageType", messageType)
                .build();

        boolean sent = false;
        RuntimeException failure = null;
        try {
            sent = sftpOutboundChannel.send(message, 5000);
        } catch (RuntimeException e) {
            failure = e;
        }

        if (sent) {
            log.info("Successfully sent {} to SFTP", messageType);
            archiveService.archiveMessage(xmlContent, messageType, "OUTBOUND", "SENT");
            return;
        }

        log.error("Failed to send {} to SFTP", messageType, failure);
        archiveService.archiveMessage(xmlContent, messageType, "OUTBOUND", "FAILED");
        throw new RuntimeException("Failed to send message to SFTP", failure);
    }
}
