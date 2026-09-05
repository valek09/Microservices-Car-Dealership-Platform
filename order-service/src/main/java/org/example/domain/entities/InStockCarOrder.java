package org.example.domain.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.entities.enums.OrderStatus;
import org.example.domain.exception.DomainValidationException;

import java.util.UUID;

@Getter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public final class InStockCarOrder {

    @EqualsAndHashCode.Include
    private final UUID id;
    private final User client;
    private final User manager;
    private final Car car;

    private OrderStatus status;

    public InStockCarOrder(UUID id, User client, User manager, Car car) {
        if (id == null) {
            throw new DomainValidationException("Order id is null");
        }
        if (client == null) {
            throw new DomainValidationException("Client is null");
        }
        if (!client.isClient()) {
            throw new DomainValidationException("Only client can create order");
        }
        if (manager == null) {
            throw new DomainValidationException("Manager is null");
        }
        if (!manager.isManager()) {
            throw new DomainValidationException("Assigned user is not a manager");
        }
        if (car == null) {
            throw new DomainValidationException("Car is null");
        }

        this.id = id;
        this.client = client;
        this.manager = manager;
        this.car = car;
        this.status = OrderStatus.CREATED;
    }

    public void approveByManager() {
        ensureStatus(OrderStatus.CREATED);
        this.status = OrderStatus.APPROVED_BY_MANAGER;
    }

    public void markWaitingPayment() {
        ensureStatus(OrderStatus.APPROVED_BY_MANAGER);
        this.status = OrderStatus.WAITING_PAYMENT;
    }

    public void markPaid() {
        ensureStatus(OrderStatus.WAITING_PAYMENT);
        this.status = OrderStatus.PAID;
    }

    public void markReadyForPickup() {
        ensureStatus(OrderStatus.PAID);
        this.status = OrderStatus.READY_FOR_PICKUP;
    }

    public void complete() {
        ensureStatus(OrderStatus.READY_FOR_PICKUP);
        this.status = OrderStatus.COMPLETED;
    }

    public void cancel() {
        if (this.status == OrderStatus.COMPLETED) {
            throw new DomainValidationException("Completed order cannot be cancelled");
        }
        this.status = OrderStatus.CANCELLED;
    }

    private void ensureStatus(OrderStatus expected) {
        if (this.status != expected) {
            throw new DomainValidationException(
                    "Invalid status transition. Expected: " + expected + ", actual: " + this.status
            );
        }
    }
}
