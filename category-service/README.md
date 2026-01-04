# Category Service

Category management microservice with PostgreSQL database and role-based access control.

## Overview

The Category Service provides CRUD operations for managing product categories. It integrates with:
- PostgreSQL database for data persistence
- Eureka for service discovery
- API Gateway for authentication and authorization

## Port

- **Default**: 14003
- **Docker**: 14003

## Database

- **PostgreSQL Port**: 14004
- **Database Name**: categorydb
- **Username**: postgres
- **Password**: postgres

## Features

- **CRUD Operations**: Create, Read, Update, Delete categories
- **Validation**: Input validation using Jakarta Validation
- **Exception Handling**: Global exception handler with meaningful error messages
- **Timestamps**: Automatic creation and update timestamps
- **Unique Constraints**: Prevents duplicate category names
- **Service Discovery**: Registers with Eureka

## API Endpoints

All endpoints should be accessed through the Gateway at `http://localhost:14008`

### Get All Categories
```
GET /api/categories
Authorization: Bearer <token>
Role: USER or ADMIN
```

### Get Category by ID
```
GET /api/categories/{id}
Authorization: Bearer <token>
Role: USER or ADMIN
```

### Create Category
```
POST /api/categories
Authorization: Bearer <token>
Role: ADMIN only
Content-Type: application/json

{
  "name": "Electronics",
  "description": "Electronic devices"
}
```

### Update Category
```
PUT /api/categories/{id}
Authorization: Bearer <token>
Role: ADMIN only
Content-Type: application/json

{
  "name": "Updated Name",
  "description": "Updated description"
}
```

### Delete Category
```
DELETE /api/categories/{id}
Authorization: Bearer <token>
Role: ADMIN only
```

## Entity Structure

```java
Category {
  id: Long
  name: String (unique, required)
  description: String
  createdAt: LocalDateTime
  updatedAt: LocalDateTime
}
```

## Exception Handling

- **CategoryNotFoundException**: 404 - Category not found
- **CategoryAlreadyExistsException**: 409 - Duplicate category name
- **MethodArgumentNotValidException**: 400 - Validation errors

## Running Locally

```bash
# Start PostgreSQL (via Docker Compose)
docker-compose up -d category-postgres

# Run service
cd category-service
mvn spring-boot:run
```

Access at: http://localhost:14003 (direct) or http://localhost:14008 (via gateway)

## Building Docker Image

```bash
mvn clean package -DskipTests
docker build -t category-service:latest .
```

## Database Schema

The service automatically creates the following table:

```sql
CREATE TABLE categories (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL UNIQUE,
  description VARCHAR(500),
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP
);
```

## Environment Variables

- `SPRING_PROFILES_ACTIVE`: Active profile (default/docker)
- `SPRING_DATASOURCE_URL`: PostgreSQL connection URL
- `SPRING_DATASOURCE_USERNAME`: Database username
- `SPRING_DATASOURCE_PASSWORD`: Database password
- `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`: Eureka server URL

## Monitoring

- Health: http://localhost:14003/actuator/health
- Metrics: http://localhost:14003/actuator/metrics

## Security

The service receives user information from the Gateway via headers:
- `X-User-Username`: Authenticated username
- `X-User-Role`: User role (USER/ADMIN)

Authorization is enforced at the Gateway level.
