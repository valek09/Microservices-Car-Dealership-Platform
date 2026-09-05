package org.example.domain.entities;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.example.domain.entities.enums.ComponentType;
import org.example.domain.exception.DomainValidationException;
import org.example.domain.exception.IncompatibleComponentException;

import java.util.EnumMap;
import java.util.Map;

@Getter
@ToString
@EqualsAndHashCode
public final class CarConfiguration {

    private final CarModel model;
    private final Map<ComponentType, ComponentOption> selectedComponents;

    public CarConfiguration(CarModel model, Map<ComponentType, ComponentOption> selectedComponents) {
        if (model == null) {
            throw new DomainValidationException("Model is null");
        }
        if (selectedComponents == null || selectedComponents.isEmpty()) {
            throw new DomainValidationException("Selected components are empty");
        }

        this.model = model;
        this.selectedComponents = new EnumMap<>(selectedComponents);

        validateRequiredComponents();
        validateCompatibility();
    }

    public int calculateTotalPrice() {
        int surchargeSum = selectedComponents.values().stream()
                .mapToInt(ComponentOption::getSurcharge)
                .sum();

        return model.getBasePrice() + surchargeSum;
    }

    private void validateRequiredComponents() {
        for (ComponentOption baseComponent : model.getBaseComponents()) {
            ComponentType type = baseComponent.getType();
            if (!selectedComponents.containsKey(type)) {
                throw new DomainValidationException(
                        "Missing required component: " + type
                );
            }
        }
    }

    private void validateCompatibility() {
        for (ComponentOption option : selectedComponents.values()) {
            if (!option.isCompatibleWith(model)) {
                throw new IncompatibleComponentException(
                        "Component '" + option.getName() + "' is incompatible with model " + model.getName()
                );
            }
        }
    }
}