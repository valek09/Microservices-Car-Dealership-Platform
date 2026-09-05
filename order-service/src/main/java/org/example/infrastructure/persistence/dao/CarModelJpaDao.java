package org.example.infrastructure.persistence.dao;

import org.example.infrastructure.persistence.entity.CarModelJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarModelJpaDao extends JpaRepository<CarModelJpaEntity, UUID> {
    Optional<CarModelJpaEntity> findByIdAndRemovedFalse(UUID id);
    List<CarModelJpaEntity> findAllByRemovedFalse();
}
