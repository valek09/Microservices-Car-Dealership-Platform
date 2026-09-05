package org.example.events;

import java.time.Instant;
import java.util.UUID;

public record OrderApprovedEvent(
        UUID eventId,
        UUID orderId,
        OrderType orderType,
        UUID assemblyOrderId,
        String traceId,
        Instant occurredAt
) implements CorrelatedOrderEvent {
}
