package org.example.infrastructure.persistence.dao;

import org.example.infrastructure.persistence.entity.CustomCarOrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomCarOrderJpaDao extends JpaRepository<CustomCarOrderJpaEntity, UUID> {
    Optional<CustomCarOrderJpaEntity> findByIdAndRemovedFalse(UUID id);
    List<CustomCarOrderJpaEntity> findAllByRemovedFalse();
}
