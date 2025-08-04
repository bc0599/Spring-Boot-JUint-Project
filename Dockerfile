# Use a base image with a Java Runtime Environment (JRE) 21
# 'jammy' refers to Ubuntu 22.04, which is commonly used for Java 21 Temurin builds.
FROM eclipse-temurin:21-jre-jammy

# Set the working directory inside the container
WORKDIR /app

# Copy the JAR file from the build context's root (where it was SCP'd)
# IMPORTANT: Ensure 'test-0.0.1-SNAPSHOT.jar' matches the exact filename of your JAR file.
ARG JAR_FILE=test-0.0.1-SNAPSHOT.jar
COPY ${JAR_FILE} app.jar

# Expose the port your Spring Boot application runs on (default is 8080)
EXPOSE 8080

# Define the command to run your Spring Boot application
ENTRYPOINT ["java","-jar","/app/app.jar"]