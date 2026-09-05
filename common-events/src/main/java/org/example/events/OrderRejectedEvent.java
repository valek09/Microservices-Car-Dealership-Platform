package org.example.events;

import java.time.Instant;
import java.util.UUID;

public record OrderRejectedEvent(
        UUID eventId,
        UUID orderId,
        OrderType orderType,
        UUID assemblyOrderId,
        String reason,
        String traceId,
        Instant occurredAt
) implements CorrelatedOrderEvent {
}
