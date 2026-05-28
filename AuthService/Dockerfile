# =========================
# Stage 1 - Build
# =========================
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /app

# copy pom first (better caching)
COPY pom.xml .

# download dependencies
RUN mvn dependency:go-offline

# copy source
COPY src ./src

# build jar
RUN mvn clean package -DskipTests


# =========================
# Stage 2 - Runtime
# =========================
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]