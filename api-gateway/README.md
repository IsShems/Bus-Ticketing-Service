# API Gateway

The API Gateway is the single entry point for all frontend requests. It proxies requests to the appropriate microservices, enforces authentication, and handles CORS.

## Responsibilities

- **Routing**: Maps `/api/**` paths to the correct backend service
- **Auth enforcement**: Returns 401 if `Authorization` header is missing on protected endpoints
- **CORS**: Allows browser requests from configured origins
- **No business logic**: Pure request proxying — all logic stays in microservices
- **No database**: Stateless

## Endpoint Routing

| Gateway path | Routes to | Service | Port |
|---|---|---|---|
| `/api/trips/**` | `/trips/**` | routes-service | 8080 |
| `/api/routes/**` | `/routes/**` | routes-service | 8080 |
| `/api/locations/**` | `/locations/**` | routes-service | 8080 |
| `/api/users/**` | `/users/**` | user-service | 8081 |
| `/api/auth/**` | `/auth/**` | user-service | 8081 |
| `/api/tickets/**` | `/tickets/**` | ticket-management-service | 8082 |

## Authentication

**Public (no auth required):**
- `GET /api/routes/**`, `GET /api/trips/**`, `GET /api/locations/**`
- `POST /api/users` (registration)
- `POST /api/auth/login`
- `OPTIONS *` (CORS preflight)

**Protected (Authorization header required):**
- Everything else — returns `401 Unauthorized` if header is missing

Header format:
```
Authorization: Bearer <jwt-token>
```

## Configuration

Service URLs in [`src/main/resources/application.properties`](src/main/resources/application.properties):

```properties
routes.service.url=${ROUTES_SERVICE_URL:http://localhost:8080}
tickets.service.url=${TICKETS_SERVICE_URL:http://localhost:8082}
users.service.url=${USERS_SERVICE_URL:http://localhost:8081}
```

CORS allowed origins (in `CorsConfig.java`):
- `http://localhost:5174` (local dev)
- GitHub Codespaces origin (if applicable)

Methods: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `OPTIONS`

## API Documentation

Swagger UI is available at `http://localhost:8084/swagger-ui.html` when the gateway is running.

## Key Components

| File | Purpose |
|---|---|
| `ProxyController.java` | HTTP endpoint mappings, Swagger `@Operation` annotations |
| `ProxyService.java` | Request forwarding, URL resolution, header filtering |
| `AuthorizationHeaderFilter.java` | Spring Security filter enforcing auth on protected routes |
| `CorsConfig.java` | CORS policy |

## Request Flow

1. Client sends `GET /api/trips` to gateway (`:8084`)
2. Gateway resolves path → routes-service (`:8080`)
3. Gateway filters hop-by-hop headers, forwards request
4. routes-service responds
5. Gateway filters response headers, returns to client

## Troubleshooting

| Issue | Cause | Solution |
|---|---|---|
| 404 Not Found | Path not starting with `/api/` | Check routing rules above |
| 401 Unauthorized | Missing Authorization header | Add `Authorization: Bearer <token>` |
| 502 Bad Gateway | Downstream service unreachable | Check service URL in `application.properties` |
| 503 Service Unavailable | Downstream service is down | Verify the backend service is running |
| CORS error in browser | Origin not allowed | Add origin to `CorsConfig` |
