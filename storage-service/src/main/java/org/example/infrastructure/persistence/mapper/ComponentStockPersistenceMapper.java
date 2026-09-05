package org.example.infrastructure.persistence.mapper;

import org.example.domain.entities.ComponentStock;
import org.example.infrastructure.persistence.entity.ComponentStockJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ComponentStockPersistenceMapper {

    public ComponentStockJpaEntity toJpaEntity(ComponentStock componentStock) {
        ComponentStockJpaEntity entity = new ComponentStockJpaEntity();
        entity.setId(componentStock.getComponentId());
        entity.setCreatedAt(componentStock.getCreatedAt());
        entity.setUpdatedAt(componentStock.getUpdatedAt());
        entity.setRemoved(componentStock.isRemoved());
        entity.setAvailableQuantity(componentStock.getAvailableQuantity());
        entity.setReservedQuantity(componentStock.getReservedQuantity());
        return entity;
    }

    public ComponentStock toDomainEntity(ComponentStockJpaEntity entity) {
        return new ComponentStock(
                entity.getId(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getAvailableQuantity(),
                entity.getReservedQuantity(),
                entity.isRemoved()
        );
    }
}
