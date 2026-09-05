package org.example.application.security;

import lombok.RequiredArgsConstructor;
import org.example.domain.repository.CustomOrderRepository;
import org.example.domain.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service("orderSecurityService")
@RequiredArgsConstructor
public class OrderSecurityService {

    private final OrderRepository orderRepository;
    private final CustomOrderRepository customOrderRepository;
    private final CurrentUserService currentUserService;

    public boolean isInStockOrderOwner(UUID orderId) {
        UUID currentUserId = currentUserService.getCurrentUserId();
        return orderRepository.findById(orderId)
                .map(order -> order.getClient().getId().equals(currentUserId))
                .orElse(false);
    }

    public boolean isCustomOrderOwner(UUID orderId) {
        UUID currentUserId = currentUserService.getCurrentUserId();
        return customOrderRepository.findById(orderId)
                .map(order -> order.getClient().getId().equals(currentUserId))
                .orElse(false);
    }
}
