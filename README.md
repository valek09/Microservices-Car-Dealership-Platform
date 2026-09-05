# Microservices Car Dealership Platform

A Java microservices platform for a car dealership. It manages vehicle inventory, catalog configuration, standard and custom orders, assembly workflow, and test-drive requests.

The system is designed as two independently deployable Spring Boot services with asynchronous event-driven coordination and synchronous gRPC queries.

## Architecture

```text
                         Keycloak
                            |
                         JWT/OAuth2
                            |
Client --> Order Service ---------------------> Order PostgreSQL
              |       ^
              | gRPC  | domain events
              v       |
       Storage Service <---- RabbitMQ ----> Outbox publishers/consumers
              |
              +----------------------------> Storage PostgreSQL
```

### Services

- **Order Service** — handles in-stock and custom car orders, payment and completion states, test-drive requests, and order-management workflows.
- **Storage Service** — owns the catalog, available cars, component stock, and assembly orders.
- **Common Events** — shared event contracts and Protobuf definitions for inter-service communication.

## Key engineering decisions

- **Database per service:** each service owns a separate PostgreSQL database and Liquibase changelogs.
- **Event-driven workflow:** RabbitMQ exchanges order approval and rejection events between bounded contexts.
- **Transactional outbox:** domain events are persisted and published asynchronously to make message delivery more reliable.
- **gRPC integration:** the Order Service queries inventory information from the Storage Service through Protobuf-based gRPC.
- **OAuth2 resource servers:** APIs validate Keycloak-issued JWT access tokens; roles control protected operations.
- **Layered architecture:** controllers, application services, domain models, repository contracts, and JPA infrastructure are separated.

## Features

- Browse and filter the vehicle catalog and available cars.
- Configure custom cars from compatible components.
- Create and manage standard and custom orders.
- Process order states: approval, payment, completion, and cancellation.
- Create and track vehicle assembly orders.
- Request and list test drives.
- Manage users and role-based access.
- Explore each service API through Swagger UI.

## Tech stack

| Area | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot 3 |
| Persistence | PostgreSQL 16, Spring Data JPA, Liquibase |
| Messaging | RabbitMQ, transactional outbox |
| Service-to-service RPC | gRPC, Protocol Buffers |
| Authentication | Keycloak, OAuth2 Resource Server, JWT |
| Documentation | springdoc-openapi / Swagger UI |
| Testing | JUnit 5, Spring Boot Test, Testcontainers |
| Local infrastructure | Docker Compose |

## Run locally

### Prerequisites

- Docker and Docker Compose
- JDK 21 (only needed when running Gradle directly)

Start all dependencies and services:

```bash
docker compose up --build
```

After startup:

- Order Service: `http://localhost:8080`
- Storage Service: `http://localhost:8082`
- Order Service Swagger UI: `http://localhost:8080/swagger-ui.html`
- Storage Service Swagger UI: `http://localhost:8082/swagger-ui.html`
- Keycloak: `http://localhost:8081`
- RabbitMQ Management: `http://localhost:15672`

Stop the environment:

```bash
docker compose down
```

Run automated tests without Docker Compose:

```bash
./gradlew test
```

## Repository structure

```text
common-events/   Shared RabbitMQ event contracts and Protobuf schema
order-service/   Order and test-drive domain, REST API, gRPC client
storage-service/ Catalog, inventory, assembly domain, REST API, gRPC server
docker/          Keycloak realm import
docker-compose.yml
```

## Development-only credentials

The Docker Compose configuration includes local development credentials for PostgreSQL, RabbitMQ, and Keycloak. They are intentionally unsuitable for deployment. Use environment-specific secrets and rotate credentials in any real environment.
