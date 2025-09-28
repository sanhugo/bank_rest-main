FROM ubuntu:latest
LABEL authors="Acer Nitro"

# -------------------------
# Этап сборки (Maven + OpenJDK 21)
# -------------------------
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app

# Копируем pom.xml и исходники
COPY pom.xml .
COPY src ./src

# Собираем jar без запуска тестов
RUN mvn clean package -DskipTests

# -------------------------
# Этап запуска (лёгкий JDK 21)
# -------------------------
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app

# Копируем собранный jar из builder-этапа
COPY --from=builder /app/target/*.jar app.jar

# Команда запуска Spring Boot приложения
ENTRYPOINT ["java","-jar","app.jar"]

