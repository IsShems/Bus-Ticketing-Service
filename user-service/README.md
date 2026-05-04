# User Service

User Service is a Spring Boot microservice for the bus ticketing system.  
It manages user profile data and provides endpoints for creating, retrieving, and updating users.

## Tech Stack

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- PostgreSQL
- Lombok
- Maven
- Docker

## Running PostgreSQL with Docker

Start PostgreSQL with this command:

```bash
docker run --name user-service-postgres \
  -e POSTGRES_DB=user_service_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5433:5432 \
  -d postgres
```
## Run Project from Command Line

Navigate to the project and build it:

```bash
cd user-service
mvn clean install
```

Run the application:

```bash
mvn spring-boot:run
```
## APi access

The API can be accessed via Swagger UI at: http://localhost:8081/swagger-ui/index.html