package org.example.infrastructure.persistence.dao;

import org.example.infrastructure.persistence.entity.InStockCarOrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InStockCarOrderJpaDao extends JpaRepository<InStockCarOrderJpaEntity, UUID> {
    Optional<InStockCarOrderJpaEntity> findByIdAndRemovedFalse(UUID id);
    List<InStockCarOrderJpaEntity> findAllByRemovedFalse();
}
