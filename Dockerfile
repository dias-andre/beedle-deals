FROM maven:3.9-eclipse-temurin-17 AS build
LABEL maintainer="André Dias <github.com/dias-andre>"
LABEL org.opencontainers.image.source="https://github.com/dias-andre/beedle-deals"

WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline

# Required by the Node binary that Maven downloads.
RUN apt-get update && apt-get install -y --no-install-recommends libatomic1 && rm -rf /var/lib/apt/lists/*

# Node and the npm packages in their own layer, reused until package-lock.json changes.
COPY frontend/package.json frontend/package-lock.json ./frontend/
RUN mvn frontend:install-node-and-npm@install-node frontend:npm@install-packages -Dfrontend.install=ci

COPY src ./src
COPY frontend ./frontend
RUN mvn package -DskipTests

FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S spring && adduser -S spring -G spring

# Holds the key that encrypts the integration tokens. Mount a volume here to keep it.
RUN mkdir -p /app/data && chown spring:spring /app/data

USER spring:spring

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

ENV APP_MODE=prod
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
