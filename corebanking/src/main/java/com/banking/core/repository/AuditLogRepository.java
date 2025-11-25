package com.banking.core.repository;

import com.banking.core.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByUserId(String userId);

    List<AuditLog> findByEntityNameAndEntityId(String entityName, String entityId);
}
