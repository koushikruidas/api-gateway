# Build stage
FROM gradle:8.7.0-jdk17 AS build

WORKDIR /api-gateway
COPY .. .
RUN gradle build --no-daemon -x test

# Run stage
FROM eclipse-temurin:17-jre-jammy

# Copy the certificate into the runtime image
COPY infrastructure/koushik-ca.crt /tmp/koushik-ca.crt

# Add certificate to the JRE truststore
RUN keytool -import -alias elastic-cert \
      -keystore $JAVA_HOME/lib/security/cacerts \
      -file /tmp/koushik-ca.crt \
      -storepass changeit -noprompt && \
    rm /tmp/koushik-ca.crt

# Set working directory
WORKDIR /api-gateway

# Copy the built JAR from the build stage
COPY --from=build /api-gateway/build/libs/*.jar api-gateway.jar

# Switch to root to install curl
USER root
RUN apt-get update \
 && apt-get install -y curl \
 && rm -rf /var/lib/apt/lists/*

# Create a non-root user
RUN useradd -ms /bin/bash appuser \
 && chown -R appuser:appuser /api-gateway

USER appuser

# Expose the Eureka server port
EXPOSE 9000

# Run the Eureka server
ENTRYPOINT ["java", "-Xmx512m", "-Xms256m", "-jar", "api-gateway.jar"]
