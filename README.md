# Bus Ticketing Service

A microservices-based bus ticketing system currently with three services: **routes-service**, **user-service**, and **ticket-management-service**.

## Prerequisites

- Java 21
- Docker & Docker Compose
- Gradle (or use the included `./gradlew` wrapper)
- Node.js 18+ and npm (for the frontend)

## Services

| Service | Port | DB Port |
|---|---|---|
| routes-service | 8080 | 5432 |
| user-service | 8081 | 5433 |
| ticket-management-service | 8082 | 5434 |
| frontend | 5174 | — |
| rabbitmq | 5672 / 15672 | — |

## Environment variables

`routes-service` and `user-service` require a JWT secret. Create a `.env` file in each service directory or reuse .env.example:

```
JWT_SECRET=your_secret_here
```

## RabbitMQ (async messaging)

RabbitMQ is the message broker for async events between services (e.g. `TicketPaid`, `TicketUsed`). See [`rabbitmq/README.md`](rabbitmq/README.md) for full details on exchanges, routing keys, and Spring Boot integration.

```bash
cd rabbitmq
docker compose up -d
```

| URL | Purpose |
|---|---|
| `localhost:5672` | AMQP connection (used by services) |
| http://localhost:15672 | Management UI — login: `guest` / `guest` |

To stop:

```bash
docker compose down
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

## Run frontend

```bash
cd frontend
npm install
npm run dev
```

Opens at http://localhost:5174. All backend services and their databases must be running first.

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
