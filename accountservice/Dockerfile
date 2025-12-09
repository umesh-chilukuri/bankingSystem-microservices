# ================================
# 1️⃣ BUILD STAGE
# ================================
FROM maven:3.9.6-eclipse-temurin-17 AS build

WORKDIR /app

# Copy pom and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build JAR
RUN mvn clean package -DskipTests

# ================================
# 2️⃣ RUNTIME STAGE
# ================================
FROM eclipse-temurin:17-jdk

WORKDIR /app

# Copy generated JAR to runtime image
COPY --from=build /app/target/accountservice-0.0.1-SNAPSHOT.jar app.jar

# Expose port from application.properties
EXPOSE 8081

# Run the service
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
