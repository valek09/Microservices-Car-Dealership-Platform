package org.example.events;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record OrderSentForApprovalEvent(
        UUID eventId,
        UUID orderId,
        OrderType orderType,
        UUID carId,
        UUID modelId,
        Set<UUID> componentIds,
        String traceId,
        Instant occurredAt
) implements CorrelatedOrderEvent {
    public OrderSentForApprovalEvent {
        componentIds = componentIds == null ? Set.of() : Set.copyOf(componentIds);
    }
}
