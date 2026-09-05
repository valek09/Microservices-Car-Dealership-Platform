package org.example.presentation.controller;

import org.example.application.service.UserService;
import org.example.presentation.dto.UserDto;
import org.example.presentation.mapper.ApiMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;
    private final ApiMapper apiMapper;

    public UserController(UserService userService, ApiMapper apiMapper) {
        this.userService = userService;
        this.apiMapper = apiMapper;
    }

    @GetMapping
    public List<UserDto> listAll() {
        return userService.listAll().stream().map(apiMapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public UserDto getById(@PathVariable UUID id) {
        return apiMapper.toDto(userService.getById(id));
    }
}
