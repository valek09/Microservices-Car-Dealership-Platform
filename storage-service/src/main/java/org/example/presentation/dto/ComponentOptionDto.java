package org.example.presentation.dto;

import org.example.domain.entities.enums.ComponentType;

import java.util.Set;
import java.util.UUID;

public record ComponentOptionDto(
        UUID id,
        ComponentType type,
        String name,
        int surcharge,
        Set<UUID> compatibleModelIds
) {
}
