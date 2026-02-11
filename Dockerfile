# Stage 1: Build the application
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app

# Copy gradle executable and configuration
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./

# Grant execution rights and download dependencies (cached layer)
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon dependencies --parallel

# Copy source code and build
COPY src src
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon build -x test --parallel

# Stage 2: Create the runtime image
FROM eclipse-temurin:25-jre-alpine

RUN mkdir /app
WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

# If you want to opy the local history file:
# COPY chat_history.json chat_history.json

# Expose the default Spring Boot port
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]