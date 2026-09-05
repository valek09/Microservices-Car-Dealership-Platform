package org.example.infrastructure.inmemory;

import org.example.domain.entities.TestDriveRequest;
import org.example.domain.repository.TestDriveRequestRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryRequestRepository implements TestDriveRequestRepository {

    private final Map<UUID, TestDriveRequest> storage = new ConcurrentHashMap<>();

    @Override
    public TestDriveRequest save(TestDriveRequest request) {
        storage.put(request.getId(), request);
        return request;
    }

    @Override
    public Optional<TestDriveRequest> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<TestDriveRequest> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(UUID id) {
        storage.remove(id);
    }

    @Override
    public boolean existById(UUID id) {
        return storage.containsKey(id);
    }
}
