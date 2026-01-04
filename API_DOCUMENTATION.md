# API Documentation

All API requests should go through the **API Gateway** at `http://localhost:14008`

## Authentication

All endpoints (except auth endpoints) require JWT authentication.

### Register a new user
```bash
POST http://localhost:14008/api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "USER"
}
```

### Login
```bash
POST http://localhost:14008/api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "role": "USER"
}
```

## Category Service API

### Get All Categories (USER & ADMIN)
```bash
GET http://localhost:14008/api/categories
Authorization: Bearer <your-jwt-token>
```

**Response:**
```json
[
  {
    "id": 1,
    "name": "Electronics",
    "description": "Electronic devices and accessories",
    "createdAt": "2026-01-04T14:00:00",
    "updatedAt": "2026-01-04T14:00:00"
  }
]
```

### Get Category by ID (USER & ADMIN)
```bash
GET http://localhost:14008/api/categories/1
Authorization: Bearer <your-jwt-token>
```

**Response:**
```json
{
  "id": 1,
  "name": "Electronics",
  "description": "Electronic devices and accessories",
  "createdAt": "2026-01-04T14:00:00",
  "updatedAt": "2026-01-04T14:00:00"
}
```

### Create Category (ADMIN only)
```bash
POST http://localhost:14008/api/categories
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json

{
  "name": "Electronics",
  "description": "Electronic devices and accessories"
}
```

**Response:**
```json
{
  "id": 1,
  "name": "Electronics",
  "description": "Electronic devices and accessories",
  "createdAt": "2026-01-04T14:00:00",
  "updatedAt": "2026-01-04T14:00:00"
}
```

### Update Category (ADMIN only)
```bash
PUT http://localhost:14008/api/categories/1
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json

{
  "name": "Electronics & Gadgets",
  "description": "Updated description"
}
```

**Response:**
```json
{
  "id": 1,
  "name": "Electronics & Gadgets",
  "description": "Updated description",
  "createdAt": "2026-01-04T14:00:00",
  "updatedAt": "2026-01-04T14:05:00"
}
```

### Delete Category (ADMIN only)
```bash
DELETE http://localhost:14008/api/categories/1
Authorization: Bearer <admin-jwt-token>
```

**Response:** `204 No Content`

## User Service API

### Get Current User (Authenticated)
```bash
GET http://localhost:14008/api/users/me
Authorization: Bearer <your-jwt-token>
```

**Response:**
```json
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER"
}
```

## Testing with cURL

### Register and Login
```bash
# Register
curl -X POST http://localhost:14008/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User"
  }'

# Login
curl -X POST http://localhost:14008/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

### Category Operations (USER role)
```bash
# Get all categories
curl -X GET http://localhost:14008/api/categories \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Get category by ID
curl -X GET http://localhost:14008/api/categories/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Category Operations (ADMIN role required)
```bash
# Create category
curl -X POST http://localhost:14008/api/categories \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Books",
    "description": "Books and literature"
  }'

# Update category
curl -X PUT http://localhost:14008/api/categories/1 \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Books",
    "description": "Updated description"
  }'

# Delete category
curl -X DELETE http://localhost:14008/api/categories/1 \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN"
```

## Error Responses

### 401 Unauthorized
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Missing or invalid authorization header"
}
```

### 403 Forbidden
```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Insufficient permissions"
}
```

### 404 Not Found
```json
{
  "status": 404,
  "message": "Category not found with id: 1",
  "timestamp": "2026-01-04T14:00:00"
}
```

### 409 Conflict
```json
{
  "status": 409,
  "message": "Category already exists with name: Electronics",
  "timestamp": "2026-01-04T14:00:00"
}
```

## Authorization Rules

| Endpoint | Method | USER | ADMIN |
|----------|--------|------|-------|
| `/api/auth/**` | ALL | ✅ | ✅ |
| `/api/users/me` | GET | ✅ | ✅ |
| `/api/categories` | GET | ✅ | ✅ |
| `/api/categories/{id}` | GET | ✅ | ✅ |
| `/api/categories` | POST | ❌ | ✅ |
| `/api/categories/{id}` | PUT | ❌ | ✅ |
| `/api/categories/{id}` | DELETE | ❌ | ✅ |

## Service Ports

- **Gateway Service**: 14008 (API entry point)
- **Eureka Service**: 14000 (Service discovery)
- **User Service**: 14001 (Direct access - not recommended)
- **Category Service**: 14003 (Direct access - not recommended)
- **User PostgreSQL**: 14002
- **Category PostgreSQL**: 14004

**Note:** Always use the Gateway (port 14008) for API requests. Direct service access bypasses authentication and authorization.
