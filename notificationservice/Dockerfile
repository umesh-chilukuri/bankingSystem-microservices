

# ================================
# 1️⃣ BUILD STAGE
# ================================
FROM maven:3.9.6-eclipse-temurin-17 AS build

WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application (skip tests)
RUN mvn clean package -DskipTests


# ================================
# 2️⃣ RUNTIME STAGE
# ================================
FROM eclipse-temurin:17-jdk

WORKDIR /app

# Copy the JAR from the build stage
COPY --from=build /app/target/notificationservice-0.0.1-SNAPSHOT.jar app.jar

# Expose Notification Service port
EXPOSE 8083

# Run the application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
