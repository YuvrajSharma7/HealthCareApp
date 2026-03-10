FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy Maven build output
COPY target/ehr-microservice-*.jar app.jar

# Create non-root user
RUN useradd -m -u 1000 appuser && chown -R appuser:appuser /app
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]

