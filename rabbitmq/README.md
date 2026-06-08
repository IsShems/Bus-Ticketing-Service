# RabbitMQ — Async Messaging Infrastructure

RabbitMQ is the message broker used for asynchronous event-driven communication between microservices in the bus ticketing system.

## Start / Stop

```bash
# From this directory (rabbitmq/)
docker compose up -d
docker compose down
```

To also remove stored data (queues, exchanges, messages):

```bash
docker compose down -v
```

## Connection Details

| Property | Value |
|---|---|
| Host | `localhost` |
| AMQP port | `5672` |
| Management UI | http://localhost:15672 |
| Username | `guest` |
| Password | `guest` |

## Management UI

Open http://localhost:15672 in a browser to inspect exchanges, queues, bindings, and message flow. Useful for debugging during development.


## Exchange & Bindings

All services publish to a single topic exchange. One durable queue receives all events; routing keys determine which events flow into it.

### Exchange

| Name | Type | Durable |
|---|---|---|
| `notification.exchange` | Topic | Yes |

### Queue

| Name | Durable |
|---|---|
| `notification.queue` | Yes |

### Bindings

| Routing key | Event | Producer | Consumer |
|---|---|---|---|
| `user.created` | User registered | user-service | notification-service |
| `user.updated` | User profile updated | user-service | notification-service |
| `user.password-updated` | Password changed | user-service | notification-service |
| `ticket.booked` | Ticket created (status: BOOKED) | ticket-management-service | notification-service |
| `ticket.paid` | Ticket status set to PAID | ticket-management-service | notification-service |
| `ticket.cancelled` | Ticket cancelled | ticket-management-service | notification-service |
| `payment.completed` | Payment succeeded | _(future)_ | notification-service |
| `payment.failed` | Payment failed | _(future)_ | notification-service |

### Message payload

All messages are JSON-serialized and share this structure:

```json
{
  "userId": "<uuid>",
  "ticketId": "<uuid> | null",
  "eventType": "TICKET_BOOKED"
}
```

`ticketId` is `null` for user events.

## Spring Boot Integration

Add to `build.gradle` of any service that needs to publish or consume messages:

```groovy
implementation 'org.springframework.boot:spring-boot-starter-amqp'
```

Add to `application.properties`:

```properties
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```
