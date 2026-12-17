# ==========================================
# Stage 1: Build CloudForge using Maven
# ==========================================
FROM maven:3.10.2-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven project configuration
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .

# Make Maven Wrapper executable
RUN chmod +x mvnw

# Download dependencies separately for better layer caching
RUN ./mvnw -B -ntp dependency:go-offline

# Copy application source code
COPY src/ src/

# Build the executable JAR and run tests
RUN ./mvnw -B -ntp verify


# ==========================================
# Stage 2: Run CloudForge using Java JRE
# ==========================================
FROM eclipse-temurin:21-jre

WORKDIR /app

# Install curl for Docker health checks
RUN apt-get update && \
    apt-get install -y --no-install-recommends curl && \
    rm -rf /var/lib/apt/lists/*

# Create a dedicated non-root application user
RUN groupadd --system cloudforge && \
    useradd --system --gid cloudforge --create-home cloudforge

# Copy the packaged JAR from the build stage
COPY --from=build --chown=cloudforge:cloudforge \
    /app/target/cloudforge-api-0.0.1-SNAPSHOT.jar app.jar

# Switch to the non-root application user
USER cloudforge

# Document the application port
EXPOSE 8080

# Start the CloudForge application
ENTRYPOINT ["java", "-jar", "app.jar"]

