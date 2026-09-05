package org.example.infrastructure.persistence.mapper;

import org.example.domain.entities.AssemblyOrder;
import org.example.infrastructure.persistence.entity.AssemblyOrderJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class AssemblyOrderPersistenceMapper {

    private final UserPersistenceMapper userPersistenceMapper;

    public AssemblyOrderPersistenceMapper(UserPersistenceMapper userPersistenceMapper) {
        this.userPersistenceMapper = userPersistenceMapper;
    }

    public AssemblyOrderJpaEntity toJpaEntity(AssemblyOrder assemblyOrder) {
        AssemblyOrderJpaEntity entity = new AssemblyOrderJpaEntity();
        entity.setId(assemblyOrder.getId());
        entity.setSourceOrderId(assemblyOrder.getSourceOrderId());
        entity.setSourceOrderType(assemblyOrder.getSourceOrderType());
        entity.setCarId(assemblyOrder.getCarId());
        entity.setModelId(assemblyOrder.getModelId());
        entity.setComponentIds(assemblyOrder.getComponentIds());
        entity.setWarehouseWorker(userPersistenceMapper.toReferenceEntity(assemblyOrder.getWarehouseWorker()));
        entity.setStatus(assemblyOrder.getStatus());
        entity.setRemoved(assemblyOrder.isRemoved());
        entity.setCreatedAt(assemblyOrder.getCreatedAt());
        entity.setUpdatedAt(assemblyOrder.getUpdatedAt());
        return entity;
    }

    public AssemblyOrder toDomainEntity(AssemblyOrderJpaEntity entity) {
        return new AssemblyOrder(
                entity.getId(),
                entity.getSourceOrderId(),
                entity.getSourceOrderType(),
                entity.getCarId(),
                entity.getModelId(),
                entity.getComponentIds(),
                userPersistenceMapper.toDomainEntity(entity.getWarehouseWorker()),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getStatus(),
                entity.isRemoved()
        );
    }
}
