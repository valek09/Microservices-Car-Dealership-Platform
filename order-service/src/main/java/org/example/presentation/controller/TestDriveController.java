package org.example.presentation.controller;

import jakarta.validation.Valid;
import org.example.application.security.CurrentUserService;
import org.example.application.service.TestDriveService;
import org.example.presentation.dto.CreateTestDriveRequest;
import org.example.presentation.dto.TestDriveRequestDto;
import org.example.presentation.mapper.ApiMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/test-drives")
public class TestDriveController {

    private final TestDriveService testDriveService;
    private final ApiMapper apiMapper;
    private final CurrentUserService currentUserService;

    public TestDriveController(TestDriveService testDriveService, ApiMapper apiMapper, CurrentUserService currentUserService) {
        this.testDriveService = testDriveService;
        this.apiMapper = apiMapper;
        this.currentUserService = currentUserService;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public TestDriveRequestDto create(@Valid @RequestBody CreateTestDriveRequest request) {
        return apiMapper.toDto(testDriveService.create(request.carId(), request.startTime()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    public List<TestDriveRequestDto> listAll(@RequestParam(required = false) UUID clientId,
                                             @RequestParam(required = false) UUID carId) {
        if (currentUserService.hasRole("USER")) {
            return testDriveService.findByClient(currentUserService.getCurrentUserId()).stream().map(apiMapper::toDto).toList();
        }
        if (clientId != null) {
            return testDriveService.findByClient(clientId).stream().map(apiMapper::toDto).toList();
        }
        if (carId != null) {
            return testDriveService.findByCar(carId).stream().map(apiMapper::toDto).toList();
        }
        return testDriveService.listAll().stream().map(apiMapper::toDto).toList();
    }
}
