# User Service

Spring Boot microservice for managing users in the bus ticketing system.  
Handles user registration, authentication (JWT), and profile management.


## Checkpoint 1 Runbook

### 1) Start PostgreSQL with Docker Compose

```bash
docker compose up -d
```

## 2) Run Service from Command Line

Navigate to the project and run it:

```bash
./gradlew bootRun
```

## 3) APi access

The API can be accessed via Swagger UI at: http://localhost:8081/swagger-ui/index.html

## 4) Run all tests

```bash
./gradlew test
```

Includes:
- controller tests (@WebMvcTest)