package org.example.domain.filter;

import lombok.Builder;
import lombok.Getter;
import org.example.domain.entities.enums.BodyType;
import org.example.domain.entities.enums.CarBrand;
import org.example.domain.entities.enums.DriveType;
import org.example.domain.entities.enums.FuelType;
import org.example.domain.entities.enums.TransmissionType;

@Getter
@Builder
public class CarFilter {
    private final Integer minPrice;
    private final Integer maxPrice;

    private final CarBrand brand;
    private final String modelName;

    private final BodyType bodyType;
    private final FuelType fuelType;

    private final Double minEnginePower;
    private final Double maxEnginePower;

    private final Double minEngineVolume;
    private final Double maxEngineVolume;

    private final TransmissionType transmissionType;
    private final DriveType driveType;

    private final String color;
}
