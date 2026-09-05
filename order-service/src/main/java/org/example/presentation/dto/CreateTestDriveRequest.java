package org.example.presentation.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateTestDriveRequest(
        @NotNull UUID carId,
        @NotNull LocalDateTime startTime
) {
}
