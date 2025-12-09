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

# Build JAR (skip tests)
RUN mvn clean package -DskipTests


# ================================
# 2️⃣ RUNTIME STAGE
# ================================
FROM eclipse-temurin:17-jdk

WORKDIR /app

# Copy built JAR from build stage
COPY --from=build /app/target/transactionservice-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8082  # Transaction service port

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
