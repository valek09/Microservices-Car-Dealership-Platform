package org.example.presentation.dto;

import java.util.Set;

public record CarConfigurationDto(
        CarModelDto model,
        Set<ComponentOptionDto> selectedComponents,
        int totalPrice
) {
}
