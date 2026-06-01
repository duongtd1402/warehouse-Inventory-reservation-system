# Stage 1: Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY inventory-service/pom.xml inventory-service/
COPY reservation-service/pom.xml reservation-service/
COPY api-gateway/pom.xml api-gateway/
# Cache dependencies
RUN mvn dependency:go-offline -B -pl api-gateway -am
# Copy source
COPY api-gateway/src api-gateway/src/
# Build the jar
RUN mvn clean package -DskipTests -pl api-gateway

# Stage 2: Runtime stage
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/api-gateway/target/api-gateway-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
