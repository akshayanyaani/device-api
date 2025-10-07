# Use a slim Java 21 runtime
FROM eclipse-temurin:21-jre-alpine

# Create a clean working dir (no leading digits, simpler path)
WORKDIR /app

# Copy the built jar (ensure the filename matches your real artifact)
COPY target/device-api-1.0.0.jar app.jar

EXPOSE 8080

# Optional: let JAVA_OPTS be injected (e.g., memory flags)
ENV JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
