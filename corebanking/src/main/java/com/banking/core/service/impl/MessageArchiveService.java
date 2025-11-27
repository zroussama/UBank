package com.banking.core.service.impl;

import com.banking.core.entity.MessageArchive;
import com.banking.core.repository.MessageArchiveRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageArchiveService {

    private final MessageArchiveRepository repository;

    @Transactional
    public void archiveMessage(String content, String messageType, String direction, String status) {
        log.info("Archiving {} {} message with status {}", direction, messageType, status);

        MessageArchive archive = MessageArchive.builder()
                .content(content)
                .messageType(messageType)
                .direction(direction)
                .status(status)
                .build();

        repository.save(archive);
    }
}
