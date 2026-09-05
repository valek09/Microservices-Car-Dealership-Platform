package org.example.presentation.controller;

import jakarta.validation.Valid;
import org.example.application.security.CurrentUserService;
import org.example.application.service.OrderService;
import org.example.presentation.dto.CreateOrderRequest;
import org.example.presentation.dto.InStockCarOrderDto;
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
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final ApiMapper apiMapper;
    private final CurrentUserService currentUserService;

    public OrderController(OrderService orderService, ApiMapper apiMapper, CurrentUserService currentUserService) {
        this.orderService = orderService;
        this.apiMapper = apiMapper;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public InStockCarOrderDto create(@Valid @RequestBody CreateOrderRequest request) {
        return apiMapper.toDto(orderService.create(request.carId()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public List<InStockCarOrderDto> listAll(@RequestParam(required = false) UUID clientId,
                                            @RequestParam(required = false) UUID managerId) {
        if (currentUserService.hasRole("USER")) {
            return orderService.findByClient(currentUserService.getCurrentUserId()).stream().map(apiMapper::toDto).toList();
        }
        if (clientId != null) {
            return orderService.findByClient(clientId).stream().map(apiMapper::toDto).toList();
        }
        if (managerId != null) {
            return orderService.findByManager(managerId).stream().map(apiMapper::toDto).toList();
        }
        return orderService.listAll().stream().map(apiMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN') or @orderSecurityService.isInStockOrderOwner(#id)")
    public InStockCarOrderDto getById(@PathVariable UUID id) {
        return apiMapper.toDto(orderService.getById(id));
    }

    @PatchMapping("/{id}/approve-by-manager")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public InStockCarOrderDto approveByManager(@PathVariable UUID id) {
        return apiMapper.toDto(orderService.approveByManager(id));
    }

    @PatchMapping("/{id}/mark-waiting-payment")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public InStockCarOrderDto markWaitingPayment(@PathVariable UUID id) {
        return apiMapper.toDto(orderService.markWaitingPayment(id));
    }

    @PatchMapping("/{id}/mark-paid")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public InStockCarOrderDto markPaid(@PathVariable UUID id) {
        return apiMapper.toDto(orderService.markPaid(id));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    public InStockCarOrderDto complete(@PathVariable UUID id) {
        return apiMapper.toDto(orderService.complete(id));
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN') or @orderSecurityService.isInStockOrderOwner(#id)")
    public InStockCarOrderDto cancel(@PathVariable UUID id) {
        return apiMapper.toDto(orderService.cancel(id));
    }
}
