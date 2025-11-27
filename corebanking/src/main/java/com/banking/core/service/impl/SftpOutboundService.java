package com.banking.core.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SftpOutboundService {

    @Autowired
    @Qualifier("sftpOutboundChannel")
    private MessageChannel sftpOutboundChannel;

    @Autowired
    private MessageArchiveService archiveService;

    public void sendFile(String xmlContent, String messageType) {
        log.info("Sending {} to SFTP...", messageType);

        Message<String> message = MessageBuilder.withPayload(xmlContent)
                .setHeader("messageType", messageType)
                .build();

        boolean sent = sftpOutboundChannel.send(message, 5000);

        if (sent) {
            log.info("Successfully sent {} to SFTP", messageType);
            archiveService.archiveMessage(xmlContent, messageType, "OUTBOUND", "SENT");
        } else {
            log.error("Failed to send {} to SFTP", messageType);
            archiveService.archiveMessage(xmlContent, messageType, "OUTBOUND", "FAILED");
            throw new RuntimeException("Failed to send message to SFTP");
        }
    }
}
