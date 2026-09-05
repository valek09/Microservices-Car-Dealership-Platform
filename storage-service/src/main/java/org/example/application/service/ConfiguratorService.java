package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.entities.CarConfiguration;
import org.example.domain.entities.CarModel;
import org.example.domain.entities.ComponentOption;
import org.example.domain.entities.enums.ComponentType;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ConfiguratorService {

    public CarConfiguration configure(CarModel model, Set<ComponentOption> selectedOptions) {
        Map<ComponentType, ComponentOption> finalComponents = new EnumMap<>(ComponentType.class);

        for (ComponentOption baseComponent : model.getBaseComponents()) {
            finalComponents.put(baseComponent.getType(), baseComponent);
        }

        for (ComponentOption selected : selectedOptions) {
            finalComponents.put(selected.getType(), selected);
        }

        return new CarConfiguration(model, finalComponents);
    }
}