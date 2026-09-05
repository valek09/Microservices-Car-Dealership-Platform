package org.example.infrastructure.persistence.dao;

import org.example.infrastructure.persistence.entity.AssemblyOrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssemblyOrderJpaDao extends JpaRepository<AssemblyOrderJpaEntity, UUID> {
    Optional<AssemblyOrderJpaEntity> findByIdAndRemovedFalse(UUID id);
    List<AssemblyOrderJpaEntity> findAllByRemovedFalse();
}
