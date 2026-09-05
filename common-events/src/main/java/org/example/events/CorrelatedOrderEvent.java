package org.example.events;

import java.util.UUID;

public interface CorrelatedOrderEvent {
    UUID eventId();
    UUID orderId();
    String traceId();
}
