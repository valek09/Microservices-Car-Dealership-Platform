package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.entities.Car;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.filter.CarFilter;
import org.example.domain.repository.CarRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CarService {

    private final CarRepository carRepository;

    public Car getById(UUID id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Car not found " + id));
    }

    public List<Car> listAll() {
        return carRepository.findAll();
    }

    public List<Car> listAvailable() {
        return carRepository.findAvailable();
    }

    public List<Car> filter(CarFilter filter) {
        return carRepository.findAvailableByFilter(filter);
    }
}
