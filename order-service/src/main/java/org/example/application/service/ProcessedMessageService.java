package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.infrastructure.persistence.dao.ProcessedMessageJpaDao;
import org.example.infrastructure.persistence.entity.ProcessedMessageJpaEntity;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProcessedMessageService {

    private final ProcessedMessageJpaDao processedMessageJpaDao;

    public boolean isProcessed(UUID messageId) {
        return processedMessageJpaDao.existsById(messageId);
    }

    public void markProcessed(UUID messageId) {
        ProcessedMessageJpaEntity entity = new ProcessedMessageJpaEntity();
        entity.setId(messageId);
        entity.setProcessedAt(Instant.now());
        processedMessageJpaDao.save(entity);
    }
}
