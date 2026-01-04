# Build stage
FROM maven:3.9.5-eclipse-temurin-17 AS build
WORKDIR /app

# Copy parent pom
COPY pom.xml ./

# Copy user-service
COPY user-service ./user-service

# Build the application
WORKDIR /app
RUN mvn clean package -DskipTests -pl user-service -am

# Runtime stage
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the built jar from build stage
COPY --from=build /app/user-service/target/user-service-*.jar app.jar

# Expose port
EXPOSE 14001

# Set environment variables
ENV SPRING_PROFILES_ACTIVE=docker

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
