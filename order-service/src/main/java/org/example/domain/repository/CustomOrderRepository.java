package org.example.domain.repository;

import org.example.domain.entities.CustomCarOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomOrderRepository {
    CustomCarOrder save(CustomCarOrder order);
    Optional<CustomCarOrder> findById(UUID id);
    List<CustomCarOrder> findAll();
}
