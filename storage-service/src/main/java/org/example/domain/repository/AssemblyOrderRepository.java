package org.example.domain.repository;

import org.example.domain.entities.AssemblyOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssemblyOrderRepository {
    AssemblyOrder save(AssemblyOrder assemblyOrder);
    Optional<AssemblyOrder> findById(UUID id);
    List<AssemblyOrder> findAll();
    void deleteById(UUID id);
}
