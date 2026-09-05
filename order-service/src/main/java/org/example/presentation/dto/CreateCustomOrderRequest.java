package org.example.presentation.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.UUID;

public record CreateCustomOrderRequest(
        @NotNull UUID modelId,
        @NotEmpty Set<UUID> componentIds
) {
}
