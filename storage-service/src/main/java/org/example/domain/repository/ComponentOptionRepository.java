package org.example.domain.repository;

import org.example.domain.entities.ComponentOption;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ComponentOptionRepository {
    Optional<ComponentOption> findById(UUID id);
    List<ComponentOption> findAll();
}
