package org.example.infrastructure.persistence.mapper;

import org.example.domain.entities.ComponentOption;
import org.example.infrastructure.persistence.entity.CarModelJpaEntity;
import org.example.infrastructure.persistence.entity.ComponentOptionJpaEntity;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class ComponentOptionPersistenceMapper {

    public ComponentOptionJpaEntity toJpaEntity(ComponentOption componentOption) {
        ComponentOptionJpaEntity entity = new ComponentOptionJpaEntity();
        entity.setId(componentOption.getId());
        entity.setType(componentOption.getType());
        entity.setName(componentOption.getName());
        entity.setSurcharge(componentOption.getSurcharge());
        entity.setRemoved(false);

        Set<CarModelJpaEntity> compatibleModels = new HashSet<>();
        for (var modelId : componentOption.getCompatibleModelIds()) {
            CarModelJpaEntity model = new CarModelJpaEntity();
            model.setId(modelId);
            model.setRemoved(false);
            compatibleModels.add(model);
        }
        entity.setCompatibleModels(compatibleModels);
        return entity;
    }

    public ComponentOptionJpaEntity toReferenceEntity(ComponentOption componentOption) {
        ComponentOptionJpaEntity entity = new ComponentOptionJpaEntity();
        entity.setId(componentOption.getId());
        return entity;
    }

    public ComponentOption toDomainEntity(ComponentOptionJpaEntity entity) {
        return new ComponentOption(
                entity.getId(),
                entity.getType(),
                entity.getName(),
                entity.getSurcharge(),
                entity.getCompatibleModels().stream()
                        .map(CarModelJpaEntity::getId)
                        .collect(Collectors.toSet())
        );
    }
}
