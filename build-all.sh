#!/bin/bash

# Set Java 17 as JAVA_HOME
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH

echo "Using Java version:"
java -version

echo ""
echo "Building all microservices..."

echo "Building parent project..."
mvn clean install -DskipTests

echo "Building Eureka Service Docker image..."
cd eureka-service
mvn clean package -DskipTests
docker build -t eureka-service:latest .
cd ..

echo "Building Gateway Service Docker image..."
cd gateway-service
mvn clean package -DskipTests
docker build -t gateway-service:latest .
cd ..

echo "Building User Service Docker image..."
cd user-service
mvn clean package -DskipTests
docker build -t user-service:latest .
cd ..

echo "Building Category Service Docker image..."
cd category-service
mvn clean package -DskipTests
docker build -t category-service:latest .
cd ..

echo "All services built successfully!"
echo "Run './docker-start.sh' to start all services"
