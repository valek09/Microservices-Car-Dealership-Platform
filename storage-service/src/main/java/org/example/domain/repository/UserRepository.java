package org.example.domain.repository;

import org.example.domain.entities.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByKeycloakSubject(String keycloakSubject);
    List<User> findAll();
    boolean existById(UUID id);
    void deleteById(UUID id);
}
