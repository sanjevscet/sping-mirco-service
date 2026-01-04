# Quick Start Guide

## Prerequisites

- Java 17 (Temurin)
- Maven 3.6+
- Docker Desktop

## Important: Java Version

This project requires **Java 17**. Your system has multiple Java versions installed. Always use Java 17 for building:

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH
```

Verify Java version:
```bash
java -version
# Should show: openjdk version "17.x.x"
```

## Build All Services

The `build-all.sh` script automatically sets Java 17:

```bash
./build-all.sh
```

This will:
1. Set JAVA_HOME to Java 17
2. Build parent project
3. Build Eureka service + Docker image
4. Build User service + Docker image

## Manual Build (if needed)

If you need to build manually:

```bash
# Set Java 17
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home

# Build from root
mvn clean install -DskipTests

# Build individual service
cd eureka-service
mvn clean package -DskipTests
docker build -t eureka-service:latest .
```

## Start Services

```bash
./docker-start.sh
```

## Access Services

- **Eureka Dashboard**: http://localhost:14000
- **User Service**: http://localhost:14001
- **PostgreSQL**: localhost:14002

## Common Issues

### Issue: Maven compilation error with Java 25
**Solution**: Always export JAVA_HOME before running Maven commands (see above)

### Issue: Docker image platform error (ARM/Apple Silicon)
**Solution**: Already fixed - Dockerfiles now use `eclipse-temurin:17-jre` (not alpine)

## Stop Services

```bash
./docker-stop.sh
```
