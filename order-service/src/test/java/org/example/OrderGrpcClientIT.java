package org.example;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.example.grpc.inventory.GetAvailableCarByIdRequest;
import org.example.grpc.inventory.GetAvailableCarByIdResponse;
import org.example.grpc.inventory.GetAvailableCarsRequest;
import org.example.grpc.inventory.GetAvailableCarsResponse;
import org.example.grpc.inventory.InventoryServiceGrpc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class OrderGrpcClientIT extends AbstractIntegrationTest {

    private static final UUID AVAILABLE_CAR_ID = UUID.fromString("d1000000-0000-0000-0000-000000000001");

    @Autowired
    private MockMvc mockMvc;

    private final AtomicReference<ResponseMode> responseMode = new AtomicReference<>(ResponseMode.SUCCESS);

    private Server grpcServer;

    @BeforeEach
    void setUpGrpcServer() throws IOException {
        grpcServer = ServerBuilder.forPort(19093)
                .addService(new TestInventoryService())
                .build()
                .start();
    }

    @AfterEach
    void tearDownGrpcServer() {
        if (grpcServer != null) {
            grpcServer.shutdownNow();
        }
    }

    @Test
    void listAvailableCarsReturnsCarsFromGrpcServer() throws Exception {
        responseMode.set(ResponseMode.SUCCESS);

        mockMvc.perform(get("/api/v1/cars").with(userRole("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(AVAILABLE_CAR_ID.toString()))
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));
    }

    @Test
    void getAvailableCarsReturnsEmptyArrayWhenStorageReturnsNoCars() throws Exception {
        responseMode.set(ResponseMode.EMPTY);

        mockMvc.perform(get("/api/v1/cars").with(userRole("MANAGER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getAvailableCarByIdReturnsNotFoundWhenGrpcReturnsNotFound() throws Exception {
        responseMode.set(ResponseMode.NOT_FOUND);

        mockMvc.perform(get("/api/v1/cars/{id}", AVAILABLE_CAR_ID).with(userRole("USER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getAvailableCarsReturnsServiceUnavailableOnTimeout() throws Exception {
        responseMode.set(ResponseMode.TIMEOUT);

        mockMvc.perform(get("/api/v1/cars").with(userRole("ADMIN")))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void getAvailableCarsReturnsServiceUnavailableWhenGrpcServerIsDown() throws Exception {
        grpcServer.shutdownNow();

        mockMvc.perform(get("/api/v1/cars").with(userRole("USER")))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void endpointsRejectWarehouseAdminRole() throws Exception {
        responseMode.set(ResponseMode.SUCCESS);

        mockMvc.perform(get("/api/v1/cars").with(userRole("WAREHOUSE_ADMIN")))
                .andExpect(status().isForbidden());
    }

    private SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor userRole(String role) {
        return SecurityMockMvcRequestPostProcessors.jwt()
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private enum ResponseMode {
        SUCCESS,
        EMPTY,
        NOT_FOUND,
        TIMEOUT
    }

    private class TestInventoryService extends InventoryServiceGrpc.InventoryServiceImplBase {

        @Override
        public void getAvailableCars(GetAvailableCarsRequest request, StreamObserver<GetAvailableCarsResponse> responseObserver) {
            ResponseMode mode = responseMode.get();
            if (mode == ResponseMode.TIMEOUT) {
                sleepSilently(700);
            }

            if (mode == ResponseMode.EMPTY) {
                responseObserver.onNext(GetAvailableCarsResponse.newBuilder().build());
                responseObserver.onCompleted();
                return;
            }

            responseObserver.onNext(GetAvailableCarsResponse.newBuilder()
                    .addCars(testCar())
                    .build());
            responseObserver.onCompleted();
        }

        @Override
        public void getAvailableCarById(GetAvailableCarByIdRequest request, StreamObserver<GetAvailableCarByIdResponse> responseObserver) {
            if (responseMode.get() == ResponseMode.NOT_FOUND) {
                responseObserver.onError(Status.NOT_FOUND.withDescription("Available car not found").asRuntimeException());
                return;
            }

            responseObserver.onNext(GetAvailableCarByIdResponse.newBuilder()
                    .setCar(testCar())
                    .build());
            responseObserver.onCompleted();
        }

        private org.example.grpc.inventory.Car testCar() {
            org.example.grpc.inventory.ComponentOption component = org.example.grpc.inventory.ComponentOption.newBuilder()
                    .setId("c1000000-0000-0000-0000-000000000001")
                    .setType("ENGINE")
                    .setName("2.5 бензин")
                    .setSurcharge(0)
                    .addCompatibleModelIds("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
                    .build();

            org.example.grpc.inventory.CarModel model = org.example.grpc.inventory.CarModel.newBuilder()
                    .setId("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
                    .setName("Camry")
                    .setBasePrice(3500000)
                    .setEnginePower(249.0)
                    .setEngineVolume(2.5)
                    .setBodyType("SEDAN")
                    .setBrand("TOYOTA")
                    .setDriveType("FRONT")
                    .setFuelType("PETROL")
                    .setTransmissionType("AUTOMATIC")
                    .addBaseComponents(component)
                    .build();

            return org.example.grpc.inventory.Car.newBuilder()
                    .setId(AVAILABLE_CAR_ID.toString())
                    .setVin("VINCAMRY0000000001")
                    .setPrice(3500000)
                    .setColor("Black")
                    .setStatus("AVAILABLE")
                    .setModel(model)
                    .addAllInstalledComponents(List.of(component))
                    .build();
        }

        private void sleepSilently(long millis) {
            try {
                Thread.sleep(millis);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw Status.CANCELLED.withCause(exception).asRuntimeException();
            }
        }
    }
}
