package org.example.presentation.controller;

import lombok.RequiredArgsConstructor;
import org.example.application.service.AvailableCarQueryService;
import org.example.presentation.dto.CarDto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cars")
@RequiredArgsConstructor
public class AvailableCarController {

    private final AvailableCarQueryService availableCarQueryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public List<CarDto> listAvailableCars() {
        return availableCarQueryService.listAvailableCars();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public CarDto getAvailableCarById(@PathVariable UUID id) {
        return availableCarQueryService.getAvailableCarById(id.toString());
    }
}
