# Routes Service

Spring Boot microservice for bus routes, stops, and scheduled trips.

## Checkpoint 1 Runbook

### 1) Start PostgreSQL with Docker Compose

```bash
docker compose up -d
```

This starts PostgreSQL on `localhost:5432` with:
- database: `routes_db`
- user: `routes_user`
- password: `routes_pass`

### 2) Start the service

```bash
./gradlew bootRun
```

Optional environment overrides:

```bash
DB_URL=jdbc:postgresql://localhost:5432/routes_db
DB_USER=routes_user
DB_PASSWORD=routes_pass
```

### 3) Open Swagger UI

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### 4) Tests

```bash
./gradlew test
```

Includes:
- integration tests (`@SpringBootTest`)
- controller tests with mocked service (`@WebMvcTest`)
