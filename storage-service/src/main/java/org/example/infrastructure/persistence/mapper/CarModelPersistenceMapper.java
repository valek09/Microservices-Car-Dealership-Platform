package org.example.infrastructure.persistence.mapper;

import org.example.domain.entities.CarModel;
import org.example.infrastructure.persistence.entity.CarModelJpaEntity;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class CarModelPersistenceMapper {

    private final ComponentOptionPersistenceMapper componentOptionPersistenceMapper;

    public CarModelPersistenceMapper(ComponentOptionPersistenceMapper componentOptionPersistenceMapper) {
        this.componentOptionPersistenceMapper = componentOptionPersistenceMapper;
    }

    public CarModelJpaEntity toJpaEntity(CarModel model) {
        CarModelJpaEntity entity = new CarModelJpaEntity();
        entity.setId(model.getId());
        entity.setName(model.getName());
        entity.setBasePrice(model.getBasePrice());
        entity.setEnginePower(model.getEnginePower());
        entity.setEngineVolume(model.getEngineVolume());
        entity.setBodyType(model.getBodyType());
        entity.setBrand(model.getBrand());
        entity.setDriveType(model.getDriveType());
        entity.setFuelType(model.getFuelType());
        entity.setTransmissionType(model.getTransmissionType());
        entity.setRemoved(false);
        entity.setBaseComponents(
                model.getBaseComponents().stream()
                        .map(componentOptionPersistenceMapper::toJpaEntity)
                        .collect(Collectors.toSet())
        );
        return entity;
    }

    public CarModelJpaEntity toReferenceEntity(CarModel model) {
        CarModelJpaEntity entity = new CarModelJpaEntity();
        entity.setId(model.getId());
        return entity;
    }

    public CarModel toDomainEntity(CarModelJpaEntity entity) {
        return new CarModel(
                entity.getId(),
                entity.getName(),
                entity.getBasePrice(),
                entity.getEnginePower(),
                entity.getEngineVolume(),
                entity.getBodyType(),
                entity.getBrand(),
                entity.getDriveType(),
                entity.getFuelType(),
                entity.getTransmissionType(),
                entity.getBaseComponents().stream()
                        .map(componentOptionPersistenceMapper::toDomainEntity)
                        .collect(Collectors.toSet())
        );
    }
}
