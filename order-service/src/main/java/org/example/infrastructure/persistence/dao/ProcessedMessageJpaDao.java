package org.example.infrastructure.persistence.dao;

import org.example.infrastructure.persistence.entity.ProcessedMessageJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ProcessedMessageJpaDao extends JpaRepository<ProcessedMessageJpaEntity, UUID> {
}
