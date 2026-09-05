package org.example.infrastructure.persistence.mapper;

import org.example.domain.entities.Car;
import org.example.infrastructure.persistence.entity.CarJpaEntity;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class CarPersistenceMapper {

    private final CarModelPersistenceMapper carModelPersistenceMapper;
    private final ComponentOptionPersistenceMapper componentOptionPersistenceMapper;

    public CarPersistenceMapper(CarModelPersistenceMapper carModelPersistenceMapper,
                                ComponentOptionPersistenceMapper componentOptionPersistenceMapper) {
        this.carModelPersistenceMapper = carModelPersistenceMapper;
        this.componentOptionPersistenceMapper = componentOptionPersistenceMapper;
    }

    public CarJpaEntity toJpaEntity(Car car) {
        CarJpaEntity entity = new CarJpaEntity();
        entity.setId(car.getId());
        entity.setVin(car.getVin());
        entity.setPrice(car.getPrice());
        entity.setColor(car.getColor());
        entity.setStatus(car.getStatus());
        entity.setRemoved(false);
        entity.setModel(carModelPersistenceMapper.toReferenceEntity(car.getModel()));
        entity.setInstalledComponents(
                car.getInstalledComponents().stream()
                        .map(componentOptionPersistenceMapper::toReferenceEntity)
                        .collect(Collectors.toSet())
        );
        return entity;
    }

    public CarJpaEntity toReferenceEntity(Car car) {
        CarJpaEntity entity = new CarJpaEntity();
        entity.setId(car.getId());
        return entity;
    }

    public Car toDomainEntity(CarJpaEntity entity) {
        return new Car(
                entity.getId(),
                entity.getVin(),
                entity.getPrice(),
                entity.getColor(),
                carModelPersistenceMapper.toDomainEntity(entity.getModel()),
                entity.getInstalledComponents().stream()
                        .map(componentOptionPersistenceMapper::toDomainEntity)
                        .collect(Collectors.toSet()),
                entity.getStatus()
        );
    }
}
