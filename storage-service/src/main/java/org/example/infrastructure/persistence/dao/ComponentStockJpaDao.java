package org.example.infrastructure.persistence.dao;

import org.example.infrastructure.persistence.entity.ComponentStockJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ComponentStockJpaDao extends JpaRepository<ComponentStockJpaEntity, UUID> {
    Optional<ComponentStockJpaEntity> findByIdAndRemovedFalse(UUID id);
    List<ComponentStockJpaEntity> findAllByIdInAndRemovedFalse(Collection<UUID> ids);
}
