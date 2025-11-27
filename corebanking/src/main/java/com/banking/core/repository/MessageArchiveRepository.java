package com.banking.core.repository;

import com.banking.core.entity.MessageArchive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface MessageArchiveRepository extends JpaRepository<MessageArchive, UUID> {
}
