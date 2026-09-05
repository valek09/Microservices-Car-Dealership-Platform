package org.example.presentation.dto;

import org.example.domain.entities.enums.CarStatus;

import java.util.Set;
import java.util.UUID;

public record CarDto(
        UUID id,
        String vin,
        int price,
        String color,
        CarStatus status,
        CarModelDto model,
        Set<ComponentOptionDto> installedComponents
) {
}
