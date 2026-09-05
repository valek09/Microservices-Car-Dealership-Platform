package org.example.infrastructure.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class GrpcServerLifecycle {

    private final InventoryGrpcService inventoryGrpcService;

    @Value("${app.grpc.server.port}")
    private int port;

    private Server server;

    @PostConstruct
    void start() throws IOException {
        server = ServerBuilder.forPort(port)
                .addService(inventoryGrpcService)
                .build()
                .start();

        log.info("Started gRPC server on port {}", port);
    }

    @PreDestroy
    void stop() {
        if (server != null) {
            log.info("Stopping gRPC server on port {}", port);
            server.shutdownNow();
        }
    }
}
