package org.example.infrastructure.persistence.mapper;

import org.example.domain.entities.CarConfiguration;
import org.example.domain.entities.ComponentOption;
import org.example.domain.entities.CustomCarOrder;
import org.example.domain.entities.enums.ComponentType;
import org.example.domain.entities.enums.CustomOrderStatus;
import org.example.infrastructure.persistence.entity.CustomCarOrderJpaEntity;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CustomCarOrderPersistenceMapper {

    private final UserPersistenceMapper userPersistenceMapper;
    private final CarModelPersistenceMapper carModelPersistenceMapper;
    private final ComponentOptionPersistenceMapper componentOptionPersistenceMapper;

    public CustomCarOrderPersistenceMapper(UserPersistenceMapper userPersistenceMapper,
                                           CarModelPersistenceMapper carModelPersistenceMapper,
                                           ComponentOptionPersistenceMapper componentOptionPersistenceMapper) {
        this.userPersistenceMapper = userPersistenceMapper;
        this.carModelPersistenceMapper = carModelPersistenceMapper;
        this.componentOptionPersistenceMapper = componentOptionPersistenceMapper;
    }

    public CustomCarOrderJpaEntity toJpaEntity(CustomCarOrder order) {
        CustomCarOrderJpaEntity entity = new CustomCarOrderJpaEntity();
        entity.setId(order.getId());
        entity.setClient(userPersistenceMapper.toJpaEntity(order.getClient()));
        entity.setManager(userPersistenceMapper.toJpaEntity(order.getManager()));
        entity.setModel(carModelPersistenceMapper.toJpaEntity(order.getModel()));
        entity.setSelectedComponents(
                order.getConfiguration().getSelectedComponents().values().stream()
                        .map(componentOptionPersistenceMapper::toJpaEntity)
                        .collect(Collectors.toSet())
        );
        entity.setStatus(order.getStatus());
        entity.setRemoved(false);
        return entity;
    }

    public CustomCarOrder toDomainEntity(CustomCarOrderJpaEntity entity) {
        var model = carModelPersistenceMapper.toDomainEntity(entity.getModel());
        Map<ComponentType, ComponentOption> selectedComponents = new EnumMap<>(ComponentType.class);
        for (var componentEntity : entity.getSelectedComponents()) {
            ComponentOption componentOption = componentOptionPersistenceMapper.toDomainEntity(componentEntity);
            selectedComponents.put(componentOption.getType(), componentOption);
        }

        CustomCarOrder order = new CustomCarOrder(
                entity.getId(),
                userPersistenceMapper.toDomainEntity(entity.getClient()),
                userPersistenceMapper.toDomainEntity(entity.getManager()),
                model,
                new CarConfiguration(model, selectedComponents)
        );
        restoreStatus(order, entity.getStatus());
        return order;
    }

    private void restoreStatus(CustomCarOrder order, CustomOrderStatus status) {
        if (status == CustomOrderStatus.CREATED) {
            return;
        }
        if (status == CustomOrderStatus.WAREHOUSE_APPROVED) {
            order.approveByWarehouse();
            return;
        }
        if (status == CustomOrderStatus.WAITING_PAYMENT) {
            order.approveByWarehouse();
            order.markWaitingPayment();
            return;
        }
        if (status == CustomOrderStatus.PAID) {
            order.approveByWarehouse();
            order.markWaitingPayment();
            order.markPaid();
            return;
        }
        if (status == CustomOrderStatus.WAITING_DELIVERY) {
            order.approveByWarehouse();
            order.markWaitingPayment();
            order.markPaid();
            order.markWaitingDelivery();
            return;
        }
        if (status == CustomOrderStatus.READY_FOR_PICKUP) {
            order.approveByWarehouse();
            order.markWaitingPayment();
            order.markPaid();
            order.markWaitingDelivery();
            order.markReadyForPickup();
            return;
        }
        if (status == CustomOrderStatus.COMPLETED) {
            order.approveByWarehouse();
            order.markWaitingPayment();
            order.markPaid();
            order.markWaitingDelivery();
            order.markReadyForPickup();
            order.complete();
            return;
        }
        if (status == CustomOrderStatus.CANCELLED) {
            order.cancel();
            return;
        }

        throw new IllegalArgumentException("Unsupported custom order status: " + status);
    }
}
