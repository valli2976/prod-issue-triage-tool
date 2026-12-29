FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Copy the fat jar
COPY target/prod-issue-triage-tool-1.0.0.jar app.jar

# Create directories
RUN mkdir -p /app/logs /app/alerts /app/scripts

# Copy helper scripts
COPY scripts/ /app/scripts/
RUN chmod +x /app/scripts/*.sh /app/scripts/*.py || true

# Default log path inside container
ENV LOG_PATH=/app/logs/app.log
ENV ALERTS_DIR=/app/alerts

EXPOSE 8080

# Simple entrypoint
ENTRYPOINT ["java", "-jar", "app.jar", "--log.path=/app/logs/app.log", "--alerts.dir=/app/alerts"]
