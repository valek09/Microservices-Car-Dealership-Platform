package org.example.domain.repository;

import org.example.domain.entities.ComponentStock;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ComponentStockRepository {
    ComponentStock save(ComponentStock componentStock);
    Optional<ComponentStock> findByComponentId(UUID componentId);
    List<ComponentStock> findAllByComponentIds(Set<UUID> componentIds);
}
