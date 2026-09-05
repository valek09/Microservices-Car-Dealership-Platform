package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.entities.User;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }

    public List<User> listAll() {
        return userRepository.findAll();
    }
}