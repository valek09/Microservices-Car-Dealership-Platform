package org.example.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.infrastructure.persistence.dao.OutboxEventJpaDao;
import org.example.infrastructure.persistence.entity.OutboxEventJpaEntity;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxEventService {

    private final OutboxEventJpaDao outboxEventJpaDao;
    private final ObjectMapper objectMapper;

    public void save(UUID id, String routingKey, Object event) {
        OutboxEventJpaEntity entity = new OutboxEventJpaEntity();
        entity.setId(id);
        entity.setEventType(event.getClass().getName());
        entity.setRoutingKey(routingKey);
        entity.setPayload(serialize(event));
        entity.setPublished(false);
        entity.setCreatedAt(Instant.now());
        outboxEventJpaDao.save(entity);
    }

    public List<OutboxEventJpaEntity> findPendingBatch() {
        return outboxEventJpaDao.findTop100ByPublishedFalseOrderByCreatedAtAsc();
    }

    public Object deserialize(OutboxEventJpaEntity entity) {
        try {
            Class<?> eventType = Class.forName(entity.getEventType());
            return objectMapper.readValue(entity.getPayload(), eventType);
        } catch (ClassNotFoundException | JsonProcessingException exception) {
            throw new IllegalStateException("Failed to deserialize outbox event " + entity.getId(), exception);
        }
    }

    public void markPublished(OutboxEventJpaEntity entity) {
        entity.setPublished(true);
        entity.setPublishedAt(Instant.now());
        outboxEventJpaDao.save(entity);
    }

    private String serialize(Object event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize outbox event", exception);
        }
    }
}
