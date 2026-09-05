package org.example.infrastructure.persistence.dao;

import org.example.infrastructure.persistence.entity.UserJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserJpaDao extends JpaRepository<UserJpaEntity, UUID> {
    Optional<UserJpaEntity> findByIdAndRemovedFalse(UUID id);
    Optional<UserJpaEntity> findByKeycloakSubjectAndRemovedFalse(String keycloakSubject);
    List<UserJpaEntity> findAllByRemovedFalse();
    boolean existsByIdAndRemovedFalse(UUID id);
}
