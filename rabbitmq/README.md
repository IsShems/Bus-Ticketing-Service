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
