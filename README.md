# Bus Ticketing Service

A microservices-based bus ticketing system currently with three services: **routes-service**, **user-service**, and **ticket-management-service**.

## Prerequisites

- Java 21
- Docker & Docker Compose
- Gradle (or use the included `./gradlew` wrapper)

## Services

| Service | Port | DB Port |
|---|---|---|
| routes-service | 8080 | 5432 |
| user-service | 8081 | 5433 |
| ticket-management-service | 8082 | 5434 |

## Environment variables

`routes-service` and `user-service` require a JWT secret. Create a `.env` file in each service directory or reuse .env.example:

```
JWT_SECRET=your_secret_here
```

## Start databases

Each service has its own PostgreSQL instance managed via Docker Compose.

```bash
# Routes service DB
cd routes-service
docker compose up
```

```bash
# User service DB
cd user-service
docker compose up
```

```bash
# Ticket management service DB
cd ticket-management-service/ticket-management-service 
docker compose up
```

## Run services

From the project root, run each service with Gradle:

```bash
./gradlew :routes-service:bootRun
```
```bash
./gradlew :user-service:bootRun
```
```bash
./gradlew :ticket-management-service:bootRun
```

Swagger UI:

- routes-service: http://localhost:8080/swagger-ui.html
- user-service: http://localhost:8081/swagger-ui.html
- ticket-management-service: http://localhost:8082/swagger-ui.html

## Run tests

```bash
# All services
./gradlew test
```
```bash
# Single service
./gradlew :routes-service:test
```
```bash
./gradlew :user-service:test
```
```bash
./gradlew :ticket-management-service:test
```
