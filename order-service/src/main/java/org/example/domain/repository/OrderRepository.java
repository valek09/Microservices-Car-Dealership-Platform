package org.example.domain.repository;

import org.example.domain.entities.InStockCarOrder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {

    InStockCarOrder save(InStockCarOrder order);

    Optional<InStockCarOrder> findById(UUID id);

    List<InStockCarOrder> findAll();
}
