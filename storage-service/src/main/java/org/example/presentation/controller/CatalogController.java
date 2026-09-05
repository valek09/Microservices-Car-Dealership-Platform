package org.example.presentation.controller;

import org.example.application.service.CatalogService;
import org.example.presentation.dto.CarConfigurationDto;
import org.example.presentation.dto.CarModelDto;
import org.example.presentation.dto.ComponentOptionDto;
import org.example.presentation.mapper.ApiMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/catalog")
@PreAuthorize("hasAnyRole('USER', 'MANAGER', 'WAREHOUSE_ADMIN', 'ADMIN')")
public class CatalogController {

    private final CatalogService catalogService;
    private final ApiMapper apiMapper;

    public CatalogController(CatalogService catalogService, ApiMapper apiMapper) {
        this.catalogService = catalogService;
        this.apiMapper = apiMapper;
    }

    @GetMapping("/models")
    public List<CarModelDto> listModels() {
        return catalogService.listModels().stream().map(apiMapper::toDto).toList();
    }

    @GetMapping("/models/{id}")
    public CarModelDto getModelById(@PathVariable UUID id) {
        return apiMapper.toDto(catalogService.getModelById(id));
    }

    @GetMapping("/components")
    public List<ComponentOptionDto> listComponents() {
        return catalogService.listComponents().stream().map(apiMapper::toDto).toList();
    }

    @GetMapping("/configuration")
    public CarConfigurationDto buildConfiguration(@RequestParam UUID modelId,
                                                  @RequestParam Set<UUID> componentIds) {
        return apiMapper.toDto(catalogService.buildConfiguration(modelId, componentIds));
    }
}
