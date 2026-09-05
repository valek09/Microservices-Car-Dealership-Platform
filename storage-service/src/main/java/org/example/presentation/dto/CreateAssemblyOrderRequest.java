package org.example.presentation.dto;

import jakarta.validation.constraints.NotNull;
import org.example.events.OrderType;

import java.util.Set;
import java.util.UUID;

public record CreateAssemblyOrderRequest(
        @NotNull UUID sourceOrderId,
        @NotNull OrderType sourceOrderType,
        UUID carId,
        UUID modelId,
        Set<UUID> componentIds
) {
}
