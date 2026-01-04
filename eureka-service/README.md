# Eureka Service Discovery Server

Netflix Eureka service discovery server for the microservices architecture.

## Overview

This service provides service discovery capabilities, allowing microservices to register themselves and discover other services dynamically.

## Configuration

### Default Profile (Local Development)
- **Port**: 14000
- **Hostname**: localhost
- **Dashboard URL**: http://localhost:14000

### Docker Profile
- **Port**: 14000
- **Hostname**: eureka-service
- **Dashboard URL**: http://eureka-service:14000

## Running Locally

```bash
cd eureka-service
mvn spring-boot:run
```

Access the Eureka Dashboard at: http://localhost:14000

## Building Docker Image

```bash
mvn clean package -DskipTests
docker build -t eureka-service:latest .
```

## Running with Docker Compose

From the project root:

```bash
./build-all.sh
./docker-start.sh
```

## Registered Services

Services that register with Eureka:
- **user-service**: User authentication and management service

## Health Check

- Endpoint: `/actuator/health`
- Used by Docker Compose to ensure service is ready before starting dependent services

## Features

- Service registration and discovery
- Health monitoring
- Load balancing support
- Self-preservation mode (disabled in development)
- Actuator endpoints for monitoring
