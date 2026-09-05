package org.example.presentation.controller;

import jakarta.validation.Valid;
import org.example.application.security.CurrentUserService;
import org.example.application.service.CatalogService;
import org.example.application.service.CustomOrderService;
import org.example.presentation.dto.CreateCustomOrderRequest;
import org.example.presentation.dto.CustomCarOrderDto;
import org.example.presentation.mapper.ApiMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/custom-orders")
public class CustomOrderController {

    private final CustomOrderService customOrderService;
    private final CatalogService catalogService;
    private final ApiMapper apiMapper;
    private final CurrentUserService currentUserService;

    public CustomOrderController(CustomOrderService customOrderService,
                                 CatalogService catalogService,
                                 ApiMapper apiMapper,
                                 CurrentUserService currentUserService) {
        this.customOrderService = customOrderService;
        this.catalogService = catalogService;
        this.apiMapper = apiMapper;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public CustomCarOrderDto create(@Valid @RequestBody CreateCustomOrderRequest request) {
        var model = catalogService.getModelById(request.modelId());
        var configuration = catalogService.buildConfiguration(request.modelId(), request.componentIds());
        return apiMapper.toDto(customOrderService.create(model, configuration));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'WAREHOUSE_ADMIN', 'ADMIN')")
    public List<CustomCarOrderDto> listAll(@RequestParam(required = false) UUID clientId,
                                           @RequestParam(required = false) UUID managerId) {
        if (currentUserService.hasRole("USER")) {
            return customOrderService.findByClient(currentUserService.getCurrentUserId()).stream().map(apiMapper::toDto).toList();
        }
        if (clientId != null) {
            return customOrderService.findByClient(clientId).stream().map(apiMapper::toDto).toList();
        }
        if (managerId != null) {
            return customOrderService.findByManager(managerId).stream().map(apiMapper::toDto).toList();
        }
        return customOrderService.listAll().stream().map(apiMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'WAREHOUSE_ADMIN', 'ADMIN') or @orderSecurityService.isCustomOrderOwner(#id)")
    public CustomCarOrderDto getById(@PathVariable UUID id) {
        return apiMapper.toDto(customOrderService.getById(id));
    }

    @PatchMapping("/{id}/mark-waiting-payment")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public CustomCarOrderDto markWaitingPayment(@PathVariable UUID id) {
        return apiMapper.toDto(customOrderService.markWaitingPayment(id));
    }

    @PatchMapping("/{id}/mark-paid")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public CustomCarOrderDto markPaid(@PathVariable UUID id) {
        return apiMapper.toDto(customOrderService.markPaid(id));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public CustomCarOrderDto complete(@PathVariable UUID id) {
        return apiMapper.toDto(customOrderService.complete(id));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurityService.isCustomOrderOwner(#id)")
    public CustomCarOrderDto cancel(@PathVariable UUID id) {
        return apiMapper.toDto(customOrderService.cancel(id));
    }
}
