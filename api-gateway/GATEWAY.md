# API Gateway - Checkpoint 2

## Overview

The API Gateway is a central proxy that routes all frontend requests to the appropriate microservices. It provides:

- **Centralized Request Routing**: All requests go through `/api/**` endpoints
- **Service Discovery**: Automatically routes requests to the correct backend service
- **Security Layer**: Validates Authorization headers on protected endpoints
- **CORS Support**: Enables frontend applications to communicate across origins
- **Request Logging**: Logs all forwarded requests for debugging and monitoring
- **No Business Logic**: Pure request proxying - all business logic remains in microservices

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                                                                   │
│   Frontend (Vue.js)                                              │
│   └─ Calls: https://...8084/api/...                            │
│                                                                   │
└──────────────────────────────┬──────────────────────────────────┘
                               │
                    ┌──────────▼─────────────┐
                    │   API Gateway (8084)   │
                    │  - ProxyController     │
                    │  - ProxyService        │
                    │  - AuthFilter          │
                    │  - CorsConfig          │
                    └──────────┬──────────┬──┬──────────────┐
                               │          │  │              │
            ┌──────────────────┘          │  │              │
            │                             │  │              │
    ┌───────▼────────────┐    ┌──────────▼──▼───┐   ┌──────▼──────────┐
    │ Routes Service     │    │ User Service    │   │ Tickets Service  │
    │ PORT: 8080         │    │ PORT: 8081      │   │ PORT: 8082       │
    │                    │    │                 │   │                  │
    │ /trips             │    │ /users          │   │ /tickets         │
    │ /routes            │    │ /auth/login     │   │                  │
    │ /locations         │    │                 │   │                  │
    └────────────────────┘    └─────────────────┘   └──────────────────┘
            ▲                           ▲                   ▲
            └─ PostgreSQL        PostgreSQL          PostgreSQL
```

## Endpoint Routing Rules

| Gateway Endpoint | Routes To | Service | Port |
|------------------|-----------|---------|------|
| `/api/trips/**` | `/trips/**` | routes-service | 8080 |
| `/api/routes/**` | `/routes/**` | routes-service | 8080 |
| `/api/locations/**` | `/locations/**` | routes-service | 8080 |
| `/api/users/**` | `/users/**` | user-service | 8081 |
| `/api/auth/**` | `/auth/**` | user-service | 8081 |
| `/api/tickets/**` | `/tickets/**` | ticket-management-service | 8082 |

## Configuration

### Service URLs (application.properties)

```properties
# Microservice URLs - Update these to match your deployment
gateway.services.routes-service-url=https://bookish-umbrella-9g7x594vrggfp5pr-8080.app.github.dev
gateway.services.ticket-service-url=https://bookish-umbrella-9g7x594vrggfp5pr-8082.app.github.dev
gateway.services.user-service-url=https://bookish-umbrella-9g7x594vrggfp5pr-8081.app.github.dev
```

### Security Filter

The `AuthorizationHeaderFilter` enforces the following rules:

**Public Endpoints (no Authorization header required):**
- `GET /api/routes/**`
- `GET /api/trips/**`
- `GET /api/locations/**`
- `POST /api/users` (user registration)
- `POST /api/auth/login` (login)
- `OPTIONS *` (CORS preflight)

**Protected Endpoints (Authorization header required):**
- Everything else (POST to orders, PUT tickets, DELETE, etc.)
- Returns `401 Unauthorized` if header is missing

**Authorization Header Format:**
```
Authorization: Bearer <jwt-token>
```

### CORS Configuration

The gateway allows requests from:
- `http://localhost:5174` (local development)
- `https://bookish-umbrella-9g7x594vrggfp5pr-5174.app.github.dev` (GitHub Codespaces)

Methods allowed: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`

## API Documentation

Access Swagger UI at:
```
https://bookish-umbrella-9g7x594vrggfp5pr-8084.app.github.dev/swagger-ui.html
```

Or at localhost:
```
http://localhost:8084/swagger-ui.html
```

## Usage Examples

### 1. Get Gateway Info (Health Check)
```bash
curl https://bookish-umbrella-9g7x594vrggfp5pr-8084.app.github.dev/api
```

Response:
```json
{
  "service": "api-gateway",
  "status": "up",
  "version": "1.0.0-checkpoint2",
  "routes": [...]
}
```

### 2. Get Trips (Public - No Auth Required)
```bash
curl https://bookish-umbrella-9g7x594vrggfp5pr-8084.app.github.dev/api/trips
```

### 3. Create Ticket (Protected - Auth Required)
```bash
curl -X POST https://bookish-umbrella-9g7x594vrggfp5pr-8084.app.github.dev/api/tickets \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "tripId": 1,
    "quantity": 2
  }'
```

### 4. User Login
```bash
curl -X POST https://bookish-umbrella-9g7x594vrggfp5pr-8084.app.github.dev/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "email": "user@example.com"
}
```

## Monitoring & Debugging

### Gateway Logs

The gateway logs all forwarded requests. In the application logs, look for:

```
[GATEWAY] GET /api/trips -> https://...8080/trips (forwarding to downstream service)
[GATEWAY] GET /api/trips returned 200 OK
```

### Request Flow

1. **Client** → Gateway: `GET /api/trips` (may include Authorization header)
2. **Gateway** → Resolves to: routes-service at `https://...8080`
3. **Gateway** → Extracts headers, removes hop-by-hop headers
4. **Routes Service** → Processes request, returns response
5. **Gateway** → Filters response headers, returns to client

### Troubleshooting

| Issue | Likely Cause | Solution |
|-------|--------------|----------|
| 404 Not Found | Path not starting with `/api/` | Ensure request path matches routing rules |
| 401 Unauthorized | Missing Authorization header on protected route | Add `Authorization: Bearer <token>` header |
| 502 Bad Gateway | Downstream service unreachable | Check service URL in `application.properties` |
| 503 Service Unavailable | Downstream service is down | Check if the backend service is running |
| CORS error in browser | Origin not allowed | Verify your origin is in `CorsConfig` |

## Key Components

### ProxyController.java

Defines HTTP endpoint mappings:
- GET, POST, PUT, PATCH, DELETE for each resource
- Proper Swagger documentation via `@Operation` annotations
- Delegates all forwarding to `ProxyService`

### ProxyService.java

Handles request forwarding logic:
- `forward()`: Main forwarding method
- `resolveServiceUrl()`: Maps request path to service URL
- `extractRequestHeaders()`: Filters headers based on RFC 7230 hop-by-hop rules
- `filterResponseHeaders()`: Cleans response headers before returning

### AuthorizationHeaderFilter.java

Spring Security filter that:
- Intercepts all `/api/**` requests
- Checks for Authorization header on protected routes
- Returns 401 if missing on protected endpoints
- Allows public endpoints without auth

### CorsConfig.java

Enables Cross-Origin Resource Sharing for:
- Frontend origins (localhost + GitHub Codespaces)
- All HTTP methods
- All request headers
- Credentials flag set to false (no cookies)

## Development

### Build
```bash
./gradlew :api-gateway:build
```

### Run
```bash
./gradlew :api-gateway:bootRun
```

### Test Specific Endpoint
```bash
# In another terminal, run the gateway first:
./gradlew :api-gateway:bootRun

# Then test:
curl http://localhost:8084/api
```

## Important Notes

1. **No Database**: The gateway has NO database. It only proxies requests.

2. **No Business Logic**: The gateway performs NO business operations. All logic remains in microservices.

3. **Request Transparency**: The gateway aims to be transparent - the same requests should work as if sent directly to the microservice, minus the service URL change.

4. **Service URLs**: Update `application.properties` with your actual service URLs. These should match where your microservices are deployed.

5. **Frontend Configuration**: Frontend must call gateway URLs only:
   ```javascript
   // CORRECT: Use gateway
   const response = await fetch('https://...8084/api/trips', {...})
   
   // WRONG: Direct to service
   const response = await fetch('https://...8080/trips', {...})
   ```

## For Checkpoint 2 Demonstration

1. Ensure all services are running (routes, user, ticket & gateway)
2. Open gateway health: `GET /api`
3. Test public endpoints without auth
4. Login to get JWT token: `POST /api/auth/login`
5. Test protected endpoints with token in Authorization header
6. Check Swagger UI for full endpoint documentation
7. Verify logs show `[GATEWAY]` messages for each proxied request
