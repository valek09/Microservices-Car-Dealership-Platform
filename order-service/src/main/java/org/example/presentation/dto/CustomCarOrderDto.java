package org.example.presentation.dto;

import org.example.domain.entities.enums.CustomOrderStatus;

import java.util.UUID;

public record CustomCarOrderDto(
        UUID id,
        UserDto client,
        UserDto manager,
        CarModelDto model,
        CarConfigurationDto configuration,
        CustomOrderStatus status,
        int totalPrice
) {
}
