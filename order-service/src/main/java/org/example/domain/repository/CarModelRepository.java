package org.example.domain.repository;

import org.example.domain.entities.CarModel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CarModelRepository {
    Optional<CarModel> findById(UUID id);
    List<CarModel> findAll();
}
