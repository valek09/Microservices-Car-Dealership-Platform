package org.example.presentation.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record TestDriveRequestDto(
        UUID id,
        CarDto car,
        LocalDateTime startTime,
        UserDto client
) {
}
