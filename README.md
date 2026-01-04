# My Microservices - Monorepo

A Spring Boot microservices monorepo project with user authentication and authorization.

## Project Structure

```
my-micro-service/
├── pom.xml                 # Parent POM
├── user-service/           # User authentication service
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   └── pom.xml
└── README.md
```

## Services

### User Service (Port: 8081)

Handles user registration, authentication, and authorization using JWT tokens.

**Features:**
- User registration with validation
- User login with JWT token generation
- Password encryption using BCrypt
- JWT-based authentication
- Role-based authorization
- H2 in-memory database (easily switchable to PostgreSQL)

## Prerequisites

- Java 17 (required - must use Java 17, not higher versions)
- Maven 3.6+

## Getting Started

### 1. Clone the repository

```bash
cd /Users/sanjeev.s.kumar/go/src/github.com/Spring/my-micro-service
```

### 2. Set Java 17 as JAVA_HOME

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home
```

### 3. Build the project

**Option 1: Using the build script**
```bash
./build.sh
```

**Option 2: Using Maven directly**
```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home
mvn clean install
```

### 4. Run the User Service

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

The service will start on `http://localhost:8081`

## API Endpoints

### User Service

#### Register a new user
```bash
POST http://localhost:8081/api/auth/register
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
POST http://localhost:8081/api/auth/login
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
GET http://localhost:8081/api/users/me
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
curl -X POST http://localhost:8081/api/auth/register \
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
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

### Get Current User
```bash
curl -X GET http://localhost:8081/api/users/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN_HERE"
```

## Database

### H2 Console

Access the H2 database console at: `http://localhost:8081/h2-console`

**Connection details:**
- JDBC URL: `jdbc:h2:mem:userdb`
- Username: `sa`
- Password: (leave empty)

### Switch to PostgreSQL

To use PostgreSQL instead of H2, update `user-service/src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/userdb
    driver-class-name: org.postgresql.Driver
    username: your_username
    password: your_password
  
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

## Configuration

Key configuration properties in `application.yml`:

- `server.port`: Service port (default: 8081)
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

## Future Enhancements

- [ ] Add API Gateway (Spring Cloud Gateway)
- [ ] Add Service Discovery (Eureka)
- [ ] Add Config Server
- [ ] Add additional microservices (Product, Order, etc.)
- [ ] Add Docker support
- [ ] Add Kubernetes deployment files
- [ ] Add monitoring (Prometheus, Grafana)
- [ ] Add distributed tracing (Zipkin)
- [ ] Add message broker (RabbitMQ/Kafka)

## License

This project is open source and available under the MIT License.
