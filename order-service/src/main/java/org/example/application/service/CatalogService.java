package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.entities.CarConfiguration;
import org.example.domain.entities.CarModel;
import org.example.domain.entities.ComponentOption;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.repository.CarModelRepository;
import org.example.domain.repository.ComponentOptionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final CarModelRepository carModelRepository;
    private final ComponentOptionRepository componentOptionRepository;
    private final ConfiguratorService configuratorService;

    public List<CarModel> listModels() {
        return carModelRepository.findAll();
    }

    public CarModel getModelById(UUID modelId) {
        return carModelRepository.findById(modelId)
                .orElseThrow(() -> new EntityNotFoundException("Car model not found: " + modelId));
    }

    public List<ComponentOption> listComponents() {
        return componentOptionRepository.findAll();
    }

    public Set<ComponentOption> getComponentsByIds(Set<UUID> componentIds) {
        return componentIds.stream()
                .map(componentId -> componentOptionRepository.findById(componentId)
                        .orElseThrow(() -> new EntityNotFoundException("Component not found: " + componentId)))
                .collect(java.util.stream.Collectors.toSet());
    }

    public CarConfiguration buildConfiguration(UUID modelId, Set<UUID> componentIds) {
        CarModel model = getModelById(modelId);
        Set<ComponentOption> selectedComponents = getComponentsByIds(componentIds);
        return configuratorService.configure(model, selectedComponents);
    }
}
