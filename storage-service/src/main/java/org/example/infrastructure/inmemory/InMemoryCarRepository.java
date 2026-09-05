package org.example.infrastructure.inmemory;

import org.example.domain.entities.Car;
import org.example.domain.entities.enums.CarStatus;
import org.example.domain.filter.CarFilter;
import org.example.domain.repository.CarRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCarRepository implements CarRepository {

    private final Map<UUID, Car> storage = new ConcurrentHashMap<>();

    @Override
    public Car save(Car car) {
        storage.put(car.getId(), car);
        return car;
    }

    @Override
    public Optional<Car> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Car> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Car> findAvailable() {
        return storage.values().stream()
                .filter(car -> car.getStatus() == CarStatus.AVAILABLE)
                .toList();
    }

    @Override
    public List<Car> findAvailableByFilter(CarFilter filter) {
        return findAvailable().stream()
                .filter(car -> matchesFilter(car, filter))
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        storage.remove(id);
    }

    private boolean matchesFilter(Car car, CarFilter filter) {
        if (filter == null) {
            return true;
        }

        if (filter.getMinPrice() != null && car.getPrice() < filter.getMinPrice()) {
            return false;
        }
        if (filter.getMaxPrice() != null && car.getPrice() > filter.getMaxPrice()) {
            return false;
        }
        if (filter.getBrand() != null && car.getModel().getBrand() != filter.getBrand()) {
            return false;
        }
        if (filter.getModelName() != null
                && !car.getModel().getName().equalsIgnoreCase(filter.getModelName())) {
            return false;
        }
        if (filter.getBodyType() != null && car.getModel().getBodyType() != filter.getBodyType()) {
            return false;
        }
        if (filter.getFuelType() != null && car.getModel().getFuelType() != filter.getFuelType()) {
            return false;
        }
        if (filter.getMinEnginePower() != null
                && car.getModel().getEnginePower() < filter.getMinEnginePower()) {
            return false;
        }
        if (filter.getMaxEnginePower() != null
                && car.getModel().getEnginePower() > filter.getMaxEnginePower()) {
            return false;
        }
        if (filter.getMinEngineVolume() != null
                && car.getModel().getEngineVolume() < filter.getMinEngineVolume()) {
            return false;
        }
        if (filter.getMaxEngineVolume() != null
                && car.getModel().getEngineVolume() > filter.getMaxEngineVolume()) {
            return false;
        }
        if (filter.getTransmissionType() != null
                && car.getModel().getTransmissionType() != filter.getTransmissionType()) {
            return false;
        }
        if (filter.getDriveType() != null && car.getModel().getDriveType() != filter.getDriveType()) {
            return false;
        }
        if (filter.getColor() != null && !car.getColor().equalsIgnoreCase(filter.getColor())) {
            return false;
        }

        return true;
    }
}
