package org.example.presentation.dto;

import org.example.domain.entities.AssemblyOrderStatus;
import org.example.events.OrderType;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record AssemblyOrderDto(
        UUID id,
        UUID sourceOrderId,
        OrderType sourceOrderType,
        UUID carId,
        UUID modelId,
        Set<UUID> componentIds,
        UserDto warehouseWorker,
        Instant createdAt,
        Instant updatedAt,
        AssemblyOrderStatus status,
        boolean removed
) {
}
