package org.example.application.security;

import lombok.RequiredArgsConstructor;
import org.example.domain.entities.User;
import org.example.domain.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private static final String APP_USER_ID_CLAIM = "app_user_id";

    private final UserRepository userRepository;

    public User getCurrentUser() {
        Jwt jwt = getCurrentJwt();
        String keycloakSubject = jwt.getSubject();
        UUID appUserId = getAppUserId(jwt);

        Optional<User> userBySubject = userRepository.findByKeycloakSubject(keycloakSubject);
        User user = userBySubject.orElseGet(() -> userRepository.findById(appUserId)
                .orElseThrow(() -> new AccessDeniedException("Current user is not linked to local user")));

        if (user.getKeycloakSubject() != null && !user.getKeycloakSubject().equals(keycloakSubject)) {
            throw new AccessDeniedException("Token subject does not match local user");
        }
        if (!user.getId().equals(appUserId)) {
            throw new AccessDeniedException("Token app_user_id does not match local user");
        }

        return user;
    }

    public UUID getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public String getCurrentKeycloakSubject() {
        return getCurrentJwt().getSubject();
    }

    public boolean hasRole(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        String authority = "ROLE_" + role;
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority::equals);
    }

    public boolean hasAnyRole(String... roles) {
        for (String role : roles) {
            if (hasRole(role)) {
                return true;
            }
        }
        return false;
    }

    private Jwt getCurrentJwt() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            return jwtAuthentication.getToken();
        }
        throw new AccessDeniedException("JWT authentication is required");
    }

    private UUID getAppUserId(Jwt jwt) {
        String appUserId = jwt.getClaimAsString(APP_USER_ID_CLAIM);
        if (appUserId == null || appUserId.isBlank()) {
            throw new AccessDeniedException("JWT does not contain app_user_id");
        }
        try {
            return UUID.fromString(appUserId);
        } catch (IllegalArgumentException exception) {
            throw new AccessDeniedException("JWT app_user_id is not a UUID", exception);
        }
    }
}
