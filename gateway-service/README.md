# Gateway Service

API Gateway with JWT authentication and role-based authorization using Spring Cloud Gateway.

## Overview

The Gateway Service acts as the single entry point for all client requests. It handles:
- JWT token validation
- Role-based authorization
- Request routing to microservices
- Service discovery via Eureka
- Load balancing

## Port

- **Default**: 14008
- **Docker**: 14008

## Features

- **JWT Authentication**: Validates JWT tokens for all protected routes
- **Role-Based Authorization**: Enforces ADMIN role for write operations on categories
- **Service Discovery**: Integrates with Eureka for dynamic service routing
- **Request Routing**: Routes requests to appropriate microservices
- **Header Propagation**: Forwards user information (username, role) to downstream services

## Routes Configuration

### User Service Routes
- `/api/auth/**` - Authentication endpoints (register, login)
- `/api/users/**` - User management endpoints

### Category Service Routes
- `GET /api/categories/**` - Read operations (USER & ADMIN)
- `POST /api/categories/**` - Create operations (ADMIN only)
- `PUT /api/categories/**` - Update operations (ADMIN only)
- `DELETE /api/categories/**` - Delete operations (ADMIN only)

## Security Filters

### JwtAuthenticationFilter
Validates JWT tokens and extracts user information:
- Checks for Authorization header
- Validates Bearer token format
- Verifies token signature and expiration
- Adds `X-User-Username` and `X-User-Role` headers

### RoleAuthorizationFilter
Enforces role-based access control:
- Checks user role from JWT token
- Allows/denies access based on required roles
- Returns 403 Forbidden for insufficient permissions

## Configuration

Key configuration in `application.yml`:
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: category-service-admin
          predicates:
            - Path=/api/categories/**
            - Method=POST,PUT,DELETE
          filters:
            - JwtAuthenticationFilter
            - RoleAuthorizationFilter (roles: ADMIN)
```

## Running Locally

```bash
cd gateway-service
mvn spring-boot:run
```

Access at: http://localhost:14008

## Building Docker Image

```bash
mvn clean package -DskipTests
docker build -t gateway-service:latest .
```

## Environment Variables

- `SPRING_PROFILES_ACTIVE`: Active profile (default/docker)
- `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`: Eureka server URL

## Testing

```bash
# Test authentication
curl -X POST http://localhost:14008/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"pass"}'

# Test authorized request
curl -X GET http://localhost:14008/api/categories \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## Monitoring

- Health: http://localhost:14008/actuator/health
- Gateway Routes: http://localhost:14008/actuator/gateway/routes
