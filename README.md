# My Microservices - Monorepo

A Spring Boot microservices monorepo project with user authentication and authorization.

## Project Structure

```
my-micro-service/
├── pom.xml                 # Parent POM
├── eureka-service/         # Service discovery server
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   ├── Dockerfile
│   └── pom.xml
├── user-service/           # User authentication service
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
├── docker-compose.yml
├── build-all.sh
└── README.md
```

## Services

### Eureka Service (Port: 14000)

Netflix Eureka service discovery server that enables microservices to register and discover each other dynamically.

**Features:**
- Service registration and discovery
- Health monitoring
- Load balancing support
- Dashboard UI for monitoring registered services
- Actuator endpoints

**Access Eureka Dashboard:** `http://localhost:14000`

### User Service (Port: 14001)

Handles user registration, authentication, and authorization using JWT tokens. Automatically registers with Eureka for service discovery.

**Features:**
- User registration with validation
- User login with JWT token generation
- Password encryption using BCrypt
- JWT-based authentication
- Role-based authorization
- PostgreSQL database with Docker support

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
- Build User service and create Docker image

### 3. Start All Services with Docker (Recommended)

**Start Eureka, PostgreSQL, and User Service:**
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
docker-compose logs -f eureka-service
docker-compose logs -f user-service
docker-compose logs -f postgres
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

**Eureka Dashboard:** `http://localhost:14000`
**User Service:** `http://localhost:14001`
**PostgreSQL:** `localhost:14002`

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

### User Service

#### Register a new user
```bash
POST http://localhost:14001/api/auth/register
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

#### Login
```bash
POST http://localhost:14001/api/auth/login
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

#### Get current user (Protected)
```bash
GET http://localhost:14001/api/users/me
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

### Register
```bash
curl -X POST http://localhost:14001/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "firstName": "Test",
    "lastName": "User"
  }'
```

### Login
```bash
curl -X POST http://localhost:14001/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

### Get Current User
```bash
curl -X GET http://localhost:14001/api/users/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

## Database

### PostgreSQL (Default)

The application uses PostgreSQL as the default database. Start it using Docker Compose:

```bash
docker-compose up -d
```

**Connection details:**
- Host: `localhost`
- Port: `14002`
- Database: `userdb`
- Username: `postgres`
- Password: `postgres`

**Access PostgreSQL CLI:**
```bash
docker exec -it user-service-postgres psql -U postgres -d userdb
```

**View tables:**
```sql
\dt
```

**View users:**
```sql
SELECT * FROM users;
```

### H2 In-Memory Database (Development)

For local development without Docker, you can use H2 in-memory database by running with the `dev` profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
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

## Security

- Passwords are encrypted using BCrypt
- JWT tokens are used for stateless authentication
- Token expiration is set to 24 hours by default
- CSRF protection is disabled for REST API
- All endpoints except `/api/auth/**` require authentication

## Adding More Services

To add a new microservice:

1. Create a new module directory (e.g., `product-service`)
2. Add the module to the parent `pom.xml`:
   ```xml
   <modules>
       <module>user-service</module>
       <module>product-service</module>
   </modules>
   ```
3. Create the service's `pom.xml` with parent reference
4. Implement your service logic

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

## Service Discovery

The project uses Netflix Eureka for service discovery. All microservices automatically register with Eureka on startup and can discover other services dynamically.

**Benefits:**
- Dynamic service registration and discovery
- Load balancing across service instances
- Health monitoring
- No need for hardcoded service URLs

## Future Enhancements

- [ ] Add API Gateway (Spring Cloud Gateway)
- [x] Add Service Discovery (Eureka) ✅
- [ ] Add Config Server
- [ ] Add additional microservices (Product, Order, etc.)
- [x] Add Docker support ✅
- [ ] Add Kubernetes deployment files
- [ ] Add monitoring (Prometheus, Grafana)
- [ ] Add distributed tracing (Zipkin)
- [ ] Add message broker (RabbitMQ/Kafka)

## License

This project is open source and available under the MIT License.
