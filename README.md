# Bus Ticketing Service

A microservices-based bus ticketing system with a Vue 3 frontend, API Gateway, and four independent backend services. The system manages routes, user accounts, ticket bookings, and user notifications with JWT-based authentication and async messaging via RabbitMQ.

## Architecture

```
┌─────────────────────────────────────────────────────┐
│                   Frontend (Vue 3)                  │
│            http://localhost:5174                    │
│                 (Vite dev server)                   │
└───────────────────────────────┬─────────────────────┘
                                │ /api proxy
                                ↓
            ┌──────────────────────────────┐
            │         API Gateway          │
            │   http://localhost:8084/api  │
            │   (Springdoc/OpenAPI docs)   │
            └───────┬──────────┬───────┬───┘
                    │          │       │
                    ↓          ↓       ↓
    ┌──────────────┐ ┌──────────────┐ ┌──────────────────┐
    │Routes Service│ │ User Service │ │Ticket Management │
    │    :8080     │ │    :8081     │ │   Service :8082  │
    └──────┬───────┘ └──────┬───────┘ └────────┬─────────┘
           │                │                  │
    ┌──────┴──┐      ┌──────┴──┐       ┌───────┴──┐
    │Routes DB│      │Users DB │       │Tickets DB│
    │  :5432  │      │  :5433  │       │  :5434   │
    └─────────┘      └─────────┘       └──────────┘

         ┌────────────────────────────────┐
         │            RabbitMQ            │
         │   amqp: 5672  │  UI: 15672    │
         └───────────────┬────────────────┘
                         │ async events
                         ↓
         ┌───────────────────────────────┐
         │      Notification Service     │
         │            :8083              │
         │  (Twilio SMS · SendGrid Email)│
         └───────────────┬───────────────┘
                         │
                 ┌───────┴────────┐
                 │Notification DB │
                 │    :5435       │
                 └────────────────┘
```

## System Components

| Component                | Port       | Technology | Purpose |
|--------------------------|------------|------------|---------|
| **Frontend**             | 5174       | Vue 3 + Vite | Web UI, routing, auth state |
| **API Gateway**          | 8084       | Spring Boot 3.3.5 | Central proxy, routing, CORS, auth enforcement |
| **Routes Service**       | 8080       | Spring Boot 3.3.5, PostgreSQL | Routes, trips, locations |
| **User Service**         | 8081       | Spring Boot 3.3.5, PostgreSQL | User authentication, JWT tokens, registration |
| **Ticket Service**       | 8082       | Spring Boot 3.3.5, PostgreSQL | Ticket bookings, cancellations, queries |
| **Notification Service** | 8083       | Spring Boot 3.3.5, PostgreSQL | Consumes RabbitMQ events, sends SMS (Twilio) and email (SendGrid) |
| **RabbitMQ**             | 5672/15672 | Message Broker | Async event distribution (TicketPaid, TicketUsed, etc.) |

## Databases

| Service | Container | Host Port | DB Name |
|---|---|---|---|
| routes-service | `routes-service-postgres` | 5432 | `routes_db` |
| user-service | `user-service-postgres` | 5433 | `user_service_db` |
| ticket-management-service | `ticket-db` | 5434 | `ticket_db` |
| notification-service | `notification-service-postgres` | 5435 | `notification_service_db` |

## Quick Start (Docker Compose)

Spin up the entire stack — all services, databases, RabbitMQ, and the frontend — with a single command:

```bash
cp .env.example .env        # one-time setup — fill in Twilio/SendGrid if you want notifications
docker compose up --build
```

| URL | What |
|---|---|
| http://localhost:5174 | Frontend |
| http://localhost:8084/swagger-ui.html | API Gateway (Swagger) |
| http://localhost:15672 | RabbitMQ management UI (`guest` / `guest`) |

The first build takes a few minutes while Gradle downloads dependencies for each service. Subsequent builds are fast thanks to Docker layer caching.

The root `.env` is read by Docker Compose to inject variables into each container. Fill in your Twilio and SendGrid credentials if you want SMS/email notifications — the rest of the app works with the placeholder values.

---

## Prerequisites

- **Java**: 21
- **Docker & Docker Compose**: For databases and RabbitMQ
- **Gradle**: Included (use `./gradlew`)
- **Node.js**: 18+ with npm

## Environment Variables

A root-level `.env.example` contains all required variables with safe defaults.

**Docker Compose** reads the root `.env` automatically — copy it once before the first `docker compose up`:

```bash
cp .env.example .env
```

**Manual service development** (`./gradlew bootRun`) reads a `.env` file from the service's own directory. Copy the file into each service that needs it:

```bash
cp .env.example routes-service/.env
cp .env.example user-service/.env
cp .env.example notification-service/.env
```

| Variable | Used by | Description |
|---|---|---|
| `JWT_SECRET` | routes-service, user-service | Secret key for signing/verifying JWT tokens |
| `TWILIO_ACCOUNT_SID` | notification-service | Twilio account SID for SMS |
| `TWILIO_AUTH_TOKEN` | notification-service | Twilio auth token |
| `TWILIO_PHONE_NUMBER` | notification-service | Twilio sender phone number |
| `SENDGRID_API_KEY` | notification-service | SendGrid API key for email delivery |
| `SENDGRID_FROM_EMAIL` | notification-service | From-address used in outgoing emails |
| `ROUTES_SERVICE_URL` | api-gateway (optional) | Override routes-service URL (default: `http://localhost:8080`) |
| `TICKETS_SERVICE_URL` | api-gateway (optional) | Override ticket-service URL (default: `http://localhost:8082`) |
| `USERS_SERVICE_URL` | api-gateway (optional) | Override user-service URL (default: `http://localhost:8081`) |

## RabbitMQ

RabbitMQ is the message broker for async events between services (e.g. `TicketPaid`, `TicketUsed`). See [`rabbitmq/README.md`](rabbitmq/README.md) for full details on exchanges, routing keys, and Spring Boot integration.

```bash
cd rabbitmq
docker compose up -d
```

| URL | Purpose |
|---|---|
| `localhost:5672` | AMQP connection (used by services) |
| http://localhost:15672 | Management UI — login: `guest` / `guest` |

## Manual Setup (service by service)

Prefer the [Docker Compose quick start](#quick-start-docker-compose) to spin everything up at once. If you want more control — for example to run only certain services, or to run the JVM services directly on the host — follow the steps below.

## Start Databases

Each service has its own PostgreSQL instance managed via Docker Compose.

```bash
# Routes service DB
cd routes-service
docker compose up -d
```

```bash
# User service DB
cd user-service
docker compose up -d
```

```bash
# Ticket management service DB
cd ticket-management-service/ticket-management-service
docker compose up -d
```

```bash
# Notification service DB
cd notification-service
docker compose up -d
```

## Run Services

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
```bash
./gradlew :notification-service:bootRun
```
```bash
./gradlew :api-gateway:bootRun
```

Swagger UI:

- routes-service: http://localhost:8080/swagger-ui.html
- user-service: http://localhost:8081/swagger-ui.html
- ticket-management-service: http://localhost:8082/swagger-ui.html
- api-gateway: http://localhost:8084/swagger-ui.html

## Run Frontend

```bash
cd frontend
npm install
npm run dev
```

Opens at http://localhost:5174. All backend services, their databases, and RabbitMQ must be running first.

## Run Tests

```bash
# All services
./gradlew test
```
```bash
./gradlew :routes-service:test
```
```bash
./gradlew :user-service:test
```
```bash
./gradlew :ticket-management-service:test
```
```bash
./gradlew :notification-service:test
```

## Seeded Admin User

A seeded admin account is available for creating and managing routes.

| Field | Value |
|---|---|
| Email | `admin@user.com` |
| Password | `admin123` |
