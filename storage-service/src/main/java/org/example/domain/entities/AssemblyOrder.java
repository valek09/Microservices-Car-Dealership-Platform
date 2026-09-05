package org.example.domain.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.exception.DomainValidationException;
import org.example.events.OrderType;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public final class AssemblyOrder {

    @EqualsAndHashCode.Include
    private final UUID id;
    private final UUID sourceOrderId;
    private final OrderType sourceOrderType;
    private final UUID carId;
    private final UUID modelId;
    private final Set<UUID> componentIds;
    private final User warehouseWorker;
    private final Instant createdAt;
    private Instant updatedAt;
    private AssemblyOrderStatus status;
    private boolean removed;

    public AssemblyOrder(UUID id,
                         UUID sourceOrderId,
                         OrderType sourceOrderType,
                         UUID carId,
                         UUID modelId,
                         Set<UUID> componentIds,
                         User warehouseWorker,
                         Instant createdAt,
                         Instant updatedAt,
                         AssemblyOrderStatus status,
                         boolean removed) {
        if (id == null) {
            throw new DomainValidationException("Assembly order id is null");
        }
        if (sourceOrderId == null) {
            throw new DomainValidationException("Source order id is null");
        }
        if (sourceOrderType == null) {
            throw new DomainValidationException("Source order type is null");
        }
        if (warehouseWorker == null) {
            throw new DomainValidationException("Warehouse worker is null");
        }
        if (!warehouseWorker.isWarehouseAdmin() && !warehouseWorker.isSystemAdmin()) {
            throw new DomainValidationException("Assigned worker is not a warehouse employee");
        }
        if (status == null) {
            throw new DomainValidationException("Assembly order status is null");
        }
        if (sourceOrderType == OrderType.IN_STOCK) {
            if (carId == null) {
                throw new DomainValidationException("In-stock assembly order must reference a car");
            }
            if (modelId != null) {
                throw new DomainValidationException("In-stock assembly order cannot reference a model");
            }
            if (componentIds != null && !componentIds.isEmpty()) {
                throw new DomainValidationException("In-stock assembly order cannot contain component ids");
            }
        }
        if (sourceOrderType == OrderType.CUSTOM) {
            if (carId != null) {
                throw new DomainValidationException("Custom assembly order cannot reference a car");
            }
            if (modelId == null) {
                throw new DomainValidationException("Custom assembly order must reference a model");
            }
            if (componentIds == null || componentIds.isEmpty()) {
                throw new DomainValidationException("Custom assembly order must contain component ids");
            }
        }

        this.id = id;
        this.sourceOrderId = sourceOrderId;
        this.sourceOrderType = sourceOrderType;
        this.carId = carId;
        this.modelId = modelId;
        this.componentIds = componentIds == null ? Set.of() : Set.copyOf(componentIds);
        this.warehouseWorker = warehouseWorker;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
        this.updatedAt = updatedAt == null ? this.createdAt : updatedAt;
        this.status = status;
        this.removed = removed;
    }

    public void markAssembled() {
        this.status = AssemblyOrderStatus.ASSEMBLED;
        this.updatedAt = Instant.now();
    }

    public void markFailed() {
        this.status = AssemblyOrderStatus.FAIL;
        this.updatedAt = Instant.now();
    }

    public void markRemoved() {
        this.removed = true;
        this.updatedAt = Instant.now();
    }
}
