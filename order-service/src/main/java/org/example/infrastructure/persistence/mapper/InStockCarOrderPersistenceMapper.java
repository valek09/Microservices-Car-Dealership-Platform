package org.example.infrastructure.persistence.mapper;

import org.example.domain.entities.InStockCarOrder;
import org.example.domain.entities.enums.OrderStatus;
import org.example.infrastructure.persistence.entity.InStockCarOrderJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class InStockCarOrderPersistenceMapper {

    private final UserPersistenceMapper userPersistenceMapper;
    private final CarPersistenceMapper carPersistenceMapper;

    public InStockCarOrderPersistenceMapper(UserPersistenceMapper userPersistenceMapper,
                                            CarPersistenceMapper carPersistenceMapper) {
        this.userPersistenceMapper = userPersistenceMapper;
        this.carPersistenceMapper = carPersistenceMapper;
    }

    public InStockCarOrderJpaEntity toJpaEntity(InStockCarOrder order) {
        InStockCarOrderJpaEntity entity = new InStockCarOrderJpaEntity();
        entity.setId(order.getId());
        entity.setClient(userPersistenceMapper.toReferenceEntity(order.getClient()));
        entity.setManager(userPersistenceMapper.toReferenceEntity(order.getManager()));
        entity.setCar(carPersistenceMapper.toReferenceEntity(order.getCar()));
        entity.setStatus(order.getStatus());
        entity.setRemoved(false);
        return entity;
    }

    public InStockCarOrder toDomainEntity(InStockCarOrderJpaEntity entity) {
        InStockCarOrder order = new InStockCarOrder(
                entity.getId(),
                userPersistenceMapper.toDomainEntity(entity.getClient()),
                userPersistenceMapper.toDomainEntity(entity.getManager()),
                carPersistenceMapper.toDomainEntity(entity.getCar())
        );
        restoreStatus(order, entity.getStatus());
        return order;
    }

    private void restoreStatus(InStockCarOrder order, OrderStatus status) {
        if (status == OrderStatus.CREATED) {
            return;
        }
        if (status == OrderStatus.APPROVED_BY_MANAGER) {
            order.approveByManager();
            return;
        }
        if (status == OrderStatus.WAITING_PAYMENT) {
            order.approveByManager();
            order.markWaitingPayment();
            return;
        }
        if (status == OrderStatus.PAID) {
            order.approveByManager();
            order.markWaitingPayment();
            order.markPaid();
            return;
        }
        if (status == OrderStatus.READY_FOR_PICKUP) {
            order.approveByManager();
            order.markWaitingPayment();
            order.markPaid();
            order.markReadyForPickup();
            return;
        }
        if (status == OrderStatus.COMPLETED) {
            order.approveByManager();
            order.markWaitingPayment();
            order.markPaid();
            order.markReadyForPickup();
            order.complete();
            return;
        }
        if (status == OrderStatus.CANCELLED) {
            order.cancel();
            return;
        }

        throw new IllegalArgumentException("Unsupported order status for in-stock order: " + status);
    }
}
