package org.example.presentation.dto;

import org.example.domain.entities.enums.OrderStatus;

import java.util.UUID;

public record InStockCarOrderDto(
        UUID id,
        UserDto client,
        UserDto manager,
        CarDto car,
        OrderStatus status
) {
}
