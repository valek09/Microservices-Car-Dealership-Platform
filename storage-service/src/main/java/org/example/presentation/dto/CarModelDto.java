package org.example.presentation.dto;

import org.example.domain.entities.enums.BodyType;
import org.example.domain.entities.enums.CarBrand;
import org.example.domain.entities.enums.DriveType;
import org.example.domain.entities.enums.FuelType;
import org.example.domain.entities.enums.TransmissionType;

import java.util.Set;
import java.util.UUID;

public record CarModelDto(
        UUID id,
        String name,
        int basePrice,
        double enginePower,
        double engineVolume,
        BodyType bodyType,
        CarBrand brand,
        DriveType driveType,
        FuelType fuelType,
        TransmissionType transmissionType,
        Set<ComponentOptionDto> baseComponents
) {
}
