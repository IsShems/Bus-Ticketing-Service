FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /workspace
COPY gradlew .
COPY gradle/ gradle/
COPY settings.gradle .
COPY routes-service/build.gradle routes-service/build.gradle
COPY user-service/build.gradle user-service/build.gradle
COPY ticket-management-service/build.gradle ticket-management-service/build.gradle
COPY notification-service/build.gradle notification-service/build.gradle
COPY api-gateway/build.gradle api-gateway/build.gradle
RUN chmod +x gradlew && ./gradlew :ticket-management-service:dependencies --no-daemon -q 2>/dev/null || true
COPY ticket-management-service/src ticket-management-service/src
RUN ./gradlew :ticket-management-service:bootJar -x test --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/ticket-management-service/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
