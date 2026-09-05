package org.example.infrastructure.persistence.dao;

import org.example.infrastructure.persistence.entity.TestDriveRequestJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TestDriveRequestJpaDao extends JpaRepository<TestDriveRequestJpaEntity, UUID> {
    Optional<TestDriveRequestJpaEntity> findByIdAndRemovedFalse(UUID id);
    List<TestDriveRequestJpaEntity> findAllByRemovedFalse();
    boolean existsByIdAndRemovedFalse(UUID id);
}
