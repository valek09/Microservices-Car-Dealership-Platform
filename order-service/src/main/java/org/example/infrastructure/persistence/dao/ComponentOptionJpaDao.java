package org.example.infrastructure.persistence.dao;

import org.example.infrastructure.persistence.entity.ComponentOptionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ComponentOptionJpaDao extends JpaRepository<ComponentOptionJpaEntity, UUID> {
    Optional<ComponentOptionJpaEntity> findByIdAndRemovedFalse(UUID id);
    List<ComponentOptionJpaEntity> findAllByRemovedFalse();
}
