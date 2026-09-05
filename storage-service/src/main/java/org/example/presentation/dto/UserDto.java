package org.example.presentation.dto;

import org.example.domain.entities.enums.Role;

import java.util.UUID;

public record UserDto(
        UUID id,
        String fullName,
        Role role
) {
}
