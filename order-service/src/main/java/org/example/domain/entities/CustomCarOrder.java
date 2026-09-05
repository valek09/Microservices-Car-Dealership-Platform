package org.example.domain.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.entities.enums.CustomOrderStatus;
import org.example.domain.exception.DomainValidationException;

import java.util.UUID;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public final class CustomCarOrder {

    @EqualsAndHashCode.Include
    private final UUID id;
    private final User client;
    private final User manager;
    private final CarModel model;
    private final CarConfiguration configuration;

    private CustomOrderStatus status;

    public CustomCarOrder(UUID id,
                          User client,
                          User manager,
                          CarModel model,
                          CarConfiguration configuration) {

        if (id == null) {
            throw new DomainValidationException("Custom order id is null");
        }
        if (client == null) {
            throw new DomainValidationException("Client is null");
        }
        if (!client.isClient()) {
            throw new DomainValidationException("Only client can create custom order");
        }
        if (manager == null) {
            throw new DomainValidationException("Manager is null");
        }
        if (!manager.isManager()) {
            throw new DomainValidationException("Assigned user is not a manager");
        }
        if (model == null) {
            throw new DomainValidationException("Car model is null");
        }
        if (configuration == null) {
            throw new DomainValidationException("Configuration is null");
        }
        if (!configuration.getModel().getId().equals(model.getId())) {
            throw new DomainValidationException("Configuration model does not match order model");
        }

        this.id = id;
        this.client = client;
        this.manager = manager;
        this.model = model;
        this.configuration = configuration;
        this.status = CustomOrderStatus.CREATED;
    }

    public void approveByWarehouse() {
        ensureStatus(CustomOrderStatus.CREATED);
        this.status = CustomOrderStatus.WAREHOUSE_APPROVED;
    }

    public void markWaitingPayment() {
        if (this.status != CustomOrderStatus.CREATED && this.status != CustomOrderStatus.WAREHOUSE_APPROVED) {
            throw new DomainValidationException(
                    "Invalid custom order status transition. Expected: CREATED or WAREHOUSE_APPROVED, actual: "
                            + this.status
            );
        }
        this.status = CustomOrderStatus.WAITING_PAYMENT;
    }

    public void markPaid() {
        ensureStatus(CustomOrderStatus.WAITING_PAYMENT);
        this.status = CustomOrderStatus.PAID;
    }

    public void markWaitingDelivery() {
        ensureStatus(CustomOrderStatus.PAID);
        this.status = CustomOrderStatus.WAITING_DELIVERY;
    }

    public void markReadyForPickup() {
        if (this.status != CustomOrderStatus.PAID && this.status != CustomOrderStatus.WAITING_DELIVERY) {
            throw new DomainValidationException(
                    "Invalid custom order status transition. Expected: PAID or WAITING_DELIVERY, actual: "
                            + this.status
            );
        }
        this.status = CustomOrderStatus.READY_FOR_PICKUP;
    }

    public void complete() {
        ensureStatus(CustomOrderStatus.READY_FOR_PICKUP);
        this.status = CustomOrderStatus.COMPLETED;
    }

    public void cancel() {
        if (this.status == CustomOrderStatus.COMPLETED) {
            throw new DomainValidationException("Completed custom order cannot be cancelled");
        }
        this.status = CustomOrderStatus.CANCELLED;
    }

    private void ensureStatus(CustomOrderStatus expected) {
        if (this.status != expected) {
            throw new DomainValidationException(
                    "Invalid custom order status transition. Expected: "
                            + expected + ", actual: " + this.status
            );
        }
    }

    public int getTotalPrice() {
        return configuration.calculateTotalPrice();
    }
}
