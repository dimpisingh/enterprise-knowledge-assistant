# =============================================================================
# MULTI-STAGE DOCKERFILE
#
# Why multi-stage builds:
#   Stage 1 (builder): Full JDK + Maven for compilation
#   Stage 2 (production): Minimal JRE for runtime
#
# Benefits:
#   - Final image contains NO build tools (smaller attack surface)
#   - Final image is significantly smaller (JRE vs JDK)
#   - Build dependencies never reach production
#
# Layer caching strategy:
#   - Copy pom.xml first and download dependencies
#   - This layer is cached as long as pom.xml doesn't change
#   - Source code changes don't invalidate the dependency layer
# =============================================================================

# ─── Stage 1: Dependency Resolution ──────────────────────────────────────────
# Separate stage to cache Maven dependencies
FROM maven:3.9.9-eclipse-temurin-21-alpine AS dependencies

WORKDIR /build

# Copy only POM first - maximizes layer cache utilization
# This layer only rebuilds when pom.xml changes
COPY pom.xml .

# Download all dependencies offline
# -B: Batch mode (no interactive prompts)
# dependency:go-offline: Downloads all dependencies to local cache
RUN mvn dependency:go-offline -B --no-transfer-progress

# ─── Stage 2: Build ───────────────────────────────────────────────────────────
FROM dependencies AS builder

WORKDIR /build

# Copy source code (separate from dependencies for better caching)
COPY src ./src

# Build the application
# -DskipTests: Tests run in CI pipeline, not in Docker build
# --no-transfer-progress: Cleaner build logs
RUN mvn clean package -DskipTests -B --no-transfer-progress

# Extract layers for optimized Spring Boot layered JAR
# Spring Boot 3.x supports layered JARs for better Docker caching
RUN java -Djarmode=layertools -jar target/*.jar extract --destination target/extracted

# ─── Stage 3: Development ─────────────────────────────────────────────────────
# Used by docker-compose.dev.yml
FROM eclipse-temurin:21-jdk-alpine AS development

WORKDIR /app

# Install curl for health checks
RUN apk add --no-cache curl

# Copy Maven wrapper and pom for hot reload support
COPY --from=dependencies /root/.m2 /root/.m2
COPY pom.xml .
COPY src ./src

EXPOSE 8080 5005

# Remote debugging enabled in development
CMD ["mvn", "spring-boot:run", \
     "-Dspring-boot.run.jvmArguments=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"]

# ─── Stage 4: Production ──────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS production

# Security: Run as non-root user
# Why: Containers running as root are a security risk.
# If the container is compromised, root access is limited to the container.
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

WORKDIR /app

# Install curl for Docker health checks
RUN apk add --no-cache curl tini
# tini: Minimal init system for containers
# Properly handles PID 1 responsibilities (signal forwarding, zombie reaping)

# Create directories with proper ownership
RUN mkdir -p /app/uploads /app/logs && \
    chown -R appuser:appgroup /app

# Copy layered JAR contents (order matters for Docker layer caching)
# Dependencies change least frequently → cached longest
COPY --from=builder --chown=appuser:appgroup /build/target/extracted/dependencies/ ./
COPY --from=builder --chown=appuser:appgroup /build/target/extracted/spring-boot-loader/ ./
COPY --from=builder --chown=appuser:appgroup /build/target/extracted/snapshot-dependencies/ ./
COPY --from=builder --chown=appuser:appgroup /build/target/extracted/application/ ./

# Switch to non-root user
USER appuser

EXPOSE 8080

# Health check at container level (redundant with compose but good practice)
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/api/actuator/health || exit 1

# Use tini as PID 1
ENTRYPOINT ["/sbin/tini", "--"]

CMD ["java", \
     "-XX:+UseContainerSupport", \
     "-XX:MaxRAMPercentage=75.0", \
     "-XX:+UseG1GC", \
     "-XX:+ExitOnOutOfMemoryError", \
     "-Djava.security.egd=file:/dev/./urandom", \
     "-Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod}", \
     "org.springframework.boot.loader.launch.JarLauncher"]
