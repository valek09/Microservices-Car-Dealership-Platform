package org.example.domain.entities.enums;

public enum OrderStatus {
    CREATED,
    APPROVED_BY_MANAGER,
    APPROVED_BY_WAREHOUSE,
    WAITING_PAYMENT,
    PAID,
    WAITING_DELIVERY,
    COMPLETED,
    CANCELLED,
    READY_FOR_PICKUP
}