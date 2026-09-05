package org.example.presentation.dto;

import jakarta.validation.constraints.NotNull;
import org.example.domain.entities.AssemblyOrderStatus;

public record UpdateAssemblyOrderRequest(
        @NotNull AssemblyOrderStatus status
) {
}
