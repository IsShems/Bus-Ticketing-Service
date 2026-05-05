# Ticket Management Service

Spring Boot microservice for managing bus tickets, including creation, status tracking, and user ticket retrieval.

## Overview

The Ticket Management Service handles:

- Creating tickets for scheduled trips
- Tracking ticket status (BOOKED, PAID, CANCELLED, USED)
- Retrieving tickets by user or individual ticket ID
- Updating ticket status
- Cancelling tickets

Cross-service communication:

- Verifies that trips exist in the Routes Service before creating tickets
- Maintains UUID references to users and trips from other services (no direct entity dependencies)

## Checkpoint 1 Runbook

### 1) Prerequisites

- Java 21 (or compatible)
- Gradle 9.5+
- PostgreSQL 18 (installed locally on Windows)

### 2) Start PostgreSQL (Windows)

Open PowerShell as Administrator and run:

```powershell
cd "C:\Program Files\PostgreSQL\18\bin"
.\pg_ctl.exe -D "C:\Users\shems\pgdata2" -o "-p 5434" start
```

Then create database (first time only):

```powershell
.\psql.exe -U postgres -p 5434 -c "CREATE DATABASE ticket_db;"
```

This starts PostgreSQL on `localhost:5434` with:

- database: `ticket_db`
- user: `postgres`
- password: `postgres`

**Note:** Uses port `5434` to avoid conflicts with Routes Service (which uses `5433`).

### 3) Start the service

From the `ticket-management-service` directory:

```bash
./gradlew bootRun
```

Or from the repository root:

```bash
./gradlew :ticket-management-service:bootRun
```

The service will start on `http://localhost:8083`.

#### Optional environment overrides

```bash
DB_URL=jdbc:postgresql://localhost:5434/ticket_db
DB_USER=postgres
DB_PASSWORD=postgres
ROUTES_SERVICE_URL=http://localhost:8081
```

### 4) Open Swagger UI

- Swagger UI: [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8083/v3/api-docs](http://localhost:8083/v3/api-docs)

### 5) Available Endpoints

All endpoints are under the `/tickets` path:

| Method   | Endpoint                 | Description                                                                                              |
| -------- | ------------------------ | -------------------------------------------------------------------------------------------------------- |
| `POST`   | `/tickets`               | Create a new ticket. Verifies trip exists via Routes Service. Returns `201 Created` with ticket details. |
| `GET`    | `/tickets/{id}`          | Retrieve a ticket by ID. Returns `200 OK` or `404 Not Found`.                                            |
| `GET`    | `/tickets/user/{userId}` | Retrieve all tickets for a user. Returns `200 OK` with list of tickets.                                  |
| `PUT`    | `/tickets/{id}`          | Update ticket status. Returns `200 OK` or `404 Not Found`.                                               |
| `DELETE` | `/tickets/{id}`          | Cancel a ticket (sets status to `CANCELLED`). Returns `200 OK` or `404 Not Found`.                       |

#### Example Request: Create Ticket

```bash
curl -X POST http://localhost:8083/tickets \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "11111111-1111-1111-1111-111111111111",
    "tripId": "22222222-2222-2222-2222-222222222222"
  }'
```

#### Example Response

```json
{
  "id": "33333333-3333-3333-3333-333333333333",
  "userId": "11111111-1111-1111-1111-111111111111",
  "tripId": "22222222-2222-2222-2222-222222222222",
  "paymentId": null,
  "status": "BOOKED",
  "createdAt": "2026-05-03T10:15:30"
}
```

### 6) Ticket Status Values

- `BOOKED` - Ticket reserved but not paid
- `PAID` - Payment confirmed
- `CANCELLED` - Ticket cancelled by user
- `USED` - Ticket validated during travel

### 7) Run Tests

From the `ticket-management-service` directory:

```bash
./gradlew test
```

Or from the repository root:

```bash
./gradlew :ticket-management-service:test
```

#### Test Coverage

- Controller tests with mocked service (`@WebMvcTest`)
  - Happy path: Create ticket with valid trip
  - Error case: Create ticket with invalid trip (returns 404)
- Service layer tests verify business logic
- Repository tests verify database operations

### 8) Configuration

#### application.properties

```properties
# Application name and port
spring.application.name=ticket-management-service
server.port=8083

# PostgreSQL database
spring.datasource.url=jdbc:postgresql://localhost:5434/ticket_db
spring.datasource.driver-class-name=org.postgresql.Driver
spring.datasource.username=postgres

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true

# Swagger/OpenAPI
springdoc.swagger-ui.path=/swagger-ui.html

# Routes Service integration
routes.service.url=http://localhost:8081
```

#### Environment Variable Overrides

All database configuration can be overridden via environment variables:

| Variable             | Default                                      | Purpose                                       |
| -------------------- | -------------------------------------------- | --------------------------------------------- |
| `DB_URL`             | `jdbc:postgresql://localhost:5434/ticket_db` | Full JDBC connection URL                      |
| `DB_USER`            | `postgres`                                   | Database username                             |
| `DB_PASSWORD`        | `postgres`                                   | Database password                             |
| `ROUTES_SERVICE_URL` | `http://localhost:8081`                      | Routes Service base URL for trip verification |

### 9) Architecture

**Layers:**

- `controller/` - REST endpoints (no business logic)
- `service/` - Business logic and orchestration
- `repository/` - Database access via JPA
- `domain/` - Entity models (no cross-service ORM dependencies)
- `dto/` - Request/response objects
- `client/` - Cross-service REST client (Routes Service integration)
- `exception/` - Custom exceptions and global error handler
- `api/` - Global exception handler for consistent error responses

**Key Constraints:**

- UUID-only references to external services (no `@ManyToOne` or `@OneToMany` to Routes Service entities)
- Database auto-schema creation on startup (`hibernate.ddl-auto=update`)
- Async job processing not required for Checkpoint 1

### 10) Troubleshooting

**Issue: "Connection refused" when starting service**

- Verify PostgreSQL is running: Check Services (services.msc) or run `Get-Service postgres*`
- Check port: Service runs on `8083`, database on `5434`
- Check Routes Service is running on `8081` for trip verification

**Issue: "Trip not found" when creating ticket**

- Ensure Routes Service is running and accessible at `routes.service.url`
- Verify the `tripId` exists in Routes Service: `GET http://localhost:8081/trips/{tripId}`

**Issue: Tests fail with Mockito errors on Java 25**

- Mockito mock-maker is configured to use subclass mode (see `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`)
- This is the default for Java 25 compatibility

## Development

### Build

```bash
./gradlew build
```

### Format and lint

```bash
./gradlew format
```

### Clean

```bash
./gradlew clean
```
### Note: AI tools  
```bash
were used to assist with error resolution and grammar corrections in this documentation.
```