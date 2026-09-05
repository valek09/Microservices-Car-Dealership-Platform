package org.example.infrastructure.persistence.dao;

import org.example.domain.entities.enums.CarStatus;
import org.example.infrastructure.persistence.entity.CarJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarJpaDao extends JpaRepository<CarJpaEntity, UUID>, JpaSpecificationExecutor<CarJpaEntity> {
    Optional<CarJpaEntity> findByIdAndRemovedFalse(UUID id);
    List<CarJpaEntity> findAllByRemovedFalse();
    List<CarJpaEntity> findAllByStatusAndRemovedFalse(CarStatus status);
}