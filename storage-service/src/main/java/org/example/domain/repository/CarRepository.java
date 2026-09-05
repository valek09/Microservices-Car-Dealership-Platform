package org.example.domain.repository;

import org.example.domain.entities.Car;
import org.example.domain.filter.CarFilter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarRepository {
    Car save(Car car);
    Optional<Car> findById(UUID id);
    List<Car> findAll();
    List<Car> findAvailable();
    List<Car> findAvailableByFilter(CarFilter filter);
    void deleteById(UUID id);
}
