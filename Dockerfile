# ── Build stage ───────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /workspace

# Cache Maven dependencies before copying full source
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 \
    mvn --no-transfer-progress dependency:go-offline -f pom.xml 2>/dev/null || true

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn --no-transfer-progress clean package -DskipTests

# ── Runtime stage ─────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

# Non-root user for security
RUN addgroup -S mcpgroup && adduser -S mcpuser -G mcpgroup
USER mcpuser

WORKDIR /app

COPY --from=builder /workspace/target/eu-compliance-guard-*.jar app.jar

# Create default log directory in the user home (writable by mcpuser)
RUN mkdir -p /home/mcpuser/.eu-compliance-guard

ENV COMPLIANCE_LOG_PATH=/home/mcpuser/.eu-compliance-guard/audit.log
ENV COMPLIANCE_MAX_SNIPPET_LENGTH=50000
ENV MCP_SERVER_NAME=eu-compliance-guard
ENV MCP_SERVER_VERSION=1.0.0

# STDIO transport — no port exposed
ENTRYPOINT ["java", "-jar", "app.jar"]
