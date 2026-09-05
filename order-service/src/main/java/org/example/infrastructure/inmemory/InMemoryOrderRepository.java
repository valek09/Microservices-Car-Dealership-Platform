package org.example.infrastructure.inmemory;

import org.example.domain.entities.InStockCarOrder;
import org.example.domain.repository.OrderRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepository implements OrderRepository {

    private final Map<UUID, InStockCarOrder> storage = new ConcurrentHashMap<>();

    @Override
    public InStockCarOrder save(InStockCarOrder order) {
        storage.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<InStockCarOrder> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<InStockCarOrder> findAll() {
        return new ArrayList<>(storage.values());
    }
}
