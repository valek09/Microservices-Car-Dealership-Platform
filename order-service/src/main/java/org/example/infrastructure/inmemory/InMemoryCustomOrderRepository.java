package org.example.infrastructure.inmemory;

import org.example.domain.entities.CustomCarOrder;
import org.example.domain.repository.CustomOrderRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCustomOrderRepository implements CustomOrderRepository {

    private final Map<UUID, CustomCarOrder> storage = new ConcurrentHashMap<>();

    @Override
    public CustomCarOrder save(CustomCarOrder order) {
        storage.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<CustomCarOrder> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<CustomCarOrder> findAll() {
        return new ArrayList<>(storage.values());
    }
}
