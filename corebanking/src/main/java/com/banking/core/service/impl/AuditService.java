package com.banking.core.service.impl;

import com.banking.core.entity.AuditLog;
import com.banking.core.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String action, String entityName, String entityId, String userId, String details, String status) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .action(action)
                    .entityName(entityName)
                    .entityId(entityId)
                    .userId(userId)
                    .details(details)
                    .status(status)
                    .build();

            auditLogRepository.save(auditLog);
            log.info("Audit log saved: {} - {}", action, status);
        } catch (Exception e) {
            log.error("Failed to save audit log", e);
        }
    }
}
