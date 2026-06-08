# Notification Service

Spring Boot microservice for managing notifications in the bus ticketing system.  
It stores and exposes user notifications such as booking updates, route changes, and system messages.

## Checkpoint 2 Runbook

### 1) Start PostgreSQL  with Docker Compose

```bash
docker compose up -d
```

## 2) Create env file

Create `.env` from the example file:
You would need to create twilio account and fill in the details in env file.

```bash
cp .env.example .env
```

## 3) Run Service from Command Line

Navigate to the project and run it:

```bash
./gradlew bootRun
```

## 4) APi access

The API can be accessed via Swagger UI at: http://localhost:8083/swagger-ui/index.html


## REST Endpoints

Notification creation/sending is handled asynchronously through RabbitMQ.  
The REST API is used only for reading and managing saved notifications.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/notifications/{id}` | Retrieve notification details by ID |
| GET | `/notifications/user/{userId}` | Retrieve all notifications for a specific user |
| PATCH | `/notifications/{id}/read` | Mark a notification as read |
| DELETE | `/notifications/{id}` | Delete a notification |

---

## RabbitMQ Communication

Notification Service consumes events from:

```text
notification.queue
```

Exchange:

```text
notification.exchange
```

Supported routing keys:

```text
ticket.paid
ticket.cancelled
user.created
user.updated
user.password-updated
```

Example event payload:

```json
{
  "userId": "821a426c-04aa-4c01-9540-14f6368381cb",
  "ticketId": "2d7a26b8-b374-4dc6-b60a-adaba5c603fd",
  "eventType": "TICKET_PAID" 
}
```
