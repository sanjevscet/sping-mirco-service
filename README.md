# My Microservices - Monorepo

A Spring Boot microservices monorepo project with API Gateway, service discovery, user authentication, and category management.

## Project Structure

```
my-micro-service/
├── pom.xml                 # Parent POM
├── eureka-service/         # Service discovery server
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
├── gateway-service/        # API Gateway with JWT auth
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
├── user-service/           # User authentication service
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
├── category-service/       # Category management service
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
├── docker-compose.yml
├── build-all.sh
├── API_DOCUMENTATION.md
└── README.md
```

## Services

### Gateway Service (Port: 14008) 🚪

**API Gateway - Single entry point for all client requests**

The Gateway Service handles JWT authentication and role-based authorization for all microservices.

**Features:**
- JWT token validation
- Role-based authorization (USER/ADMIN)
- Request routing to microservices
- Service discovery integration
- Load balancing

**Access:** `http://localhost:14008`

**Important:** All API requests should go through the Gateway, not directly to services.

### Eureka Service (Port: 14000)

Netflix Eureka service discovery server that enables microservices to register and discover each other dynamically.

**Features:**
- Service registration and discovery
- Health monitoring
- Load balancing support
- Dashboard UI for monitoring registered services

**Access Eureka Dashboard:** `http://localhost:14000`

### User Service (Port: 14001)

Handles user registration, authentication, and authorization using JWT tokens.

**Features:**
- User registration with validation
- User login with JWT token generation
- Password encryption using BCrypt
- JWT-based authentication
- Role-based authorization (USER/ADMIN)
- PostgreSQL database (port 14002)

### Category Service (Port: 14003)

Manages product categories with full CRUD operations and role-based access control.

**Features:**
- Create, Read, Update, Delete categories
- Role-based access: USER (read), ADMIN (full CRUD)
- Input validation
- PostgreSQL database (port 14004)
- Automatic timestamps

## Prerequisites

- Java 17 (required - must use Java 17, not higher versions)
- Maven 3.6+
- Docker and Docker Compose (for PostgreSQL)

## Getting Started

### 1. Clone the repository

```bash
cd /Users/sanjeev.s.kumar/go/src/github.com/Spring/my-micro-service
```

### 2. Build All Services

Use the build script to build all services and create Docker images:

```bash
./build-all.sh
```

This will:
- Build the parent project
- Build Eureka service and create Docker image
- Build Gateway service and create Docker image
- Build User service and create Docker image
- Build Category service and create Docker image

### 3. Start All Services with Docker (Recommended)

**Start all services:**
```bash
./docker-start.sh
```

Or manually:
```bash
docker-compose up -d
```

**Check services status:**
```bash
docker-compose ps
```

**View logs:**
```bash
docker-compose logs -f
docker-compose logs -f gateway-service
docker-compose logs -f eureka-service
docker-compose logs -f user-service
docker-compose logs -f category-service
```

**Stop all services:**
```bash
./docker-stop.sh
```

Or manually:
```bash
docker-compose down
```

**Stop and remove volumes (clean database):**
```bash
docker-compose down -v
```

### 4. Access the Services

After starting with Docker Compose, the services will be available at:

**API Gateway (Use this for all API calls):** `http://localhost:14008`
**Eureka Dashboard:** `http://localhost:14000`
**User Service (Direct - not recommended):** `http://localhost:14001`
**Category Service (Direct - not recommended):** `http://localhost:14003`
**User PostgreSQL:** `localhost:14002`
**Category PostgreSQL:** `localhost:14004`

**Important:** Always use the API Gateway (port 14008) for API requests. Direct service access bypasses authentication.

You can monitor all registered services through the Eureka Dashboard.

### Alternative: Run User Service Locally (Without Docker)

If you want to run the user service locally for development:

**Option 1: Using the run script**
```bash
./run-user-service.sh
```

**Option 2: Using Maven directly**
```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home
cd user-service
mvn spring-boot:run
```

**Option 3: Run with H2 in-memory database (for development)**
```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home
cd user-service
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The service will start on `http://localhost:14001`

## API Endpoints

**All API requests should go through the Gateway at `http://localhost:14008`**

For detailed API documentation, see [API_DOCUMENTATION.md](API_DOCUMENTATION.md)

### Quick Start Examples

#### 1. Register a new user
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

#### 2. Login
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

#### 3. Get all categories (USER & ADMIN)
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
    "description": "Electronic devices",
    "createdAt": "2026-01-04T14:00:00",
    "updatedAt": "2026-01-04T14:00:00"
  }
]
```

#### 4. Create category (ADMIN only)
```bash
POST http://localhost:14008/api/categories
Authorization: Bearer <admin-jwt-token>
Content-Type: application/json

{
  "name": "Books",
  "description": "Books and literature"
}
```

**Response:**
```json
{
  "id": 2,
  "name": "Books",
  "description": "Books and literature",
  "createdAt": "2026-01-04T14:05:00",
  "updatedAt": "2026-01-04T14:05:00"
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
```

# Login
curl -X POST http://localhost:14008/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

### Category Operations
```bash
# Get all categories (USER or ADMIN)
curl -X GET http://localhost:14008/api/categories \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"

# Create category (ADMIN only)
curl -X POST http://localhost:14008/api/categories \
  -H "Authorization: Bearer ADMIN_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Electronics",
    "description": "Electronic devices"
  }'
```

## Authorization Matrix

| Endpoint | Method | USER | ADMIN |
|----------|--------|------|-------|
| `/api/auth/**` | ALL | ✅ | ✅ |
| `/api/users/me` | GET | ✅ | ✅ |
| `/api/categories` | GET | ✅ | ✅ |
| `/api/categories/{id}` | GET | ✅ | ✅ |
| `/api/categories` | POST | ❌ | ✅ |
| `/api/categories/{id}` | PUT | ❌ | ✅ |
| `/api/categories/{id}` | DELETE | ❌ | ✅ |

## Databases

### User Service PostgreSQL
- **Host**: `localhost`
- **Port**: `14002`
- **Database**: `userdb`
- **Username**: `postgres`
- **Password**: `postgres`

**Access CLI:**
```bash
docker exec -it user-service-postgres psql -U postgres -d userdb
```

### Category Service PostgreSQL
- **Host**: `localhost`
- **Port**: `14004`
- **Database**: `categorydb`
- **Username**: `postgres`
- **Password**: `postgres`

**Access CLI:**
```bash
docker exec -it category-service-postgres psql -U postgres -d categorydb
```

**View tables:**
```sql
\dt
```

**View data:**
```sql
-- User service
SELECT * FROM users;

-- Category service
SELECT * FROM categories;
```

Then access H2 console at: `http://localhost:14001/h2-console`

**H2 Connection details:**
- JDBC URL: `jdbc:h2:mem:userdb`
- Username: `sa`
- Password: (leave empty)

## Configuration

Key configuration properties in `application.yml`:

- `server.port`: Service port (default: 14001)
- `spring.datasource.url`: Database connection URL
- `spring.datasource.username`: Database username
- `spring.datasource.password`: Database password
- `jwt.secret`: JWT signing key (change in production!)
- `jwt.expiration`: Token expiration time in milliseconds (default: 24 hours)

## Architecture

### API Gateway Pattern
All client requests go through the Gateway Service (port 14008), which:
- Validates JWT tokens
- Enforces role-based authorization
- Routes requests to appropriate microservices
- Provides a single entry point for the system

### Service Discovery
All microservices register with Eureka, enabling:
- Dynamic service discovery
- Load balancing
- Health monitoring
- No hardcoded service URLs

### Security
- **Authentication**: JWT tokens with 24-hour expiration
- **Password Encryption**: BCrypt hashing
- **Authorization**: Role-based (USER/ADMIN)
- **Gateway-level Security**: All authentication/authorization at gateway
- **Header Propagation**: User info forwarded to downstream services

## Development

### Running Tests
```bash
mvn test
```

### Building without tests
```bash
mvn clean install -DskipTests
```

### Package the application
```bash
mvn package
```

## Service Ports Summary

| Service | Port | Purpose |
|---------|------|---------|
| Gateway Service | 14008 | API Gateway (use this for all API calls) |
| Eureka Service | 14000 | Service Discovery Dashboard |
| User Service | 14001 | User authentication (direct access not recommended) |
| User PostgreSQL | 14002 | User database |
| Category Service | 14003 | Category management (direct access not recommended) |
| Category PostgreSQL | 14004 | Category database |

## Future Enhancements

- [x] Add API Gateway (Spring Cloud Gateway) ✅
- [x] Add Service Discovery (Eureka) ✅
- [x] Add Category Service with CRUD operations ✅
- [x] Add Role-based Authorization ✅
- [x] Add Docker support ✅
- [ ] Add Config Server
- [ ] Add additional microservices (Product, Order, etc.)
- [ ] Add Kubernetes deployment files
- [ ] Add monitoring (Prometheus, Grafana)
- [ ] Add distributed tracing (Zipkin)
- [ ] Add message broker (RabbitMQ/Kafka)

## License

This project is open source and available under the MIT License.
