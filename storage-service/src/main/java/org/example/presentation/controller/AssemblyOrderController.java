package org.example.presentation.controller;

import jakarta.validation.Valid;
import org.example.application.service.AssemblyOrderService;
import org.example.presentation.dto.AssemblyOrderDto;
import org.example.presentation.dto.CreateAssemblyOrderRequest;
import org.example.presentation.dto.UpdateAssemblyOrderRequest;
import org.example.presentation.mapper.ApiMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assembly-orders")
@PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
public class AssemblyOrderController {

    private final AssemblyOrderService assemblyOrderService;
    private final ApiMapper apiMapper;

    public AssemblyOrderController(AssemblyOrderService assemblyOrderService, ApiMapper apiMapper) {
        this.assemblyOrderService = assemblyOrderService;
        this.apiMapper = apiMapper;
    }

    @PostMapping
    public AssemblyOrderDto create(@Valid @RequestBody CreateAssemblyOrderRequest request) {
        return apiMapper.toDto(assemblyOrderService.create(
                request.sourceOrderId(),
                request.sourceOrderType(),
                request.carId(),
                request.modelId(),
                request.componentIds()
        ));
    }

    @GetMapping
    public List<AssemblyOrderDto> listAll() {
        return assemblyOrderService.listAll().stream().map(apiMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public AssemblyOrderDto getById(@PathVariable UUID id) {
        return apiMapper.toDto(assemblyOrderService.getById(id));
    }

    @PutMapping("/{id}")
    public AssemblyOrderDto update(@PathVariable UUID id,
                                   @Valid @RequestBody UpdateAssemblyOrderRequest request) {
        return apiMapper.toDto(assemblyOrderService.updateStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        assemblyOrderService.delete(id);
    }
}
