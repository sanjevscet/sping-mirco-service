#!/bin/bash

echo "Starting all services with Docker Compose..."
echo ""

# Stop any running containers
docker-compose down

# Build and start services
docker-compose up --build -d

echo ""
echo "Waiting for services to start..."
sleep 10

# Check status
docker-compose ps

echo ""
echo "Services are starting!"
echo ""
echo "PostgreSQL:"
echo "  Host: localhost"
echo "  Port: 14002"
echo "  Database: userdb"
echo "  Username: postgres"
echo "  Password: postgres"
echo ""
echo "User Service:"
echo "  URL: http://localhost:14001"
echo "  Health: http://localhost:14001/actuator/health"
echo ""
echo "View logs: docker-compose logs -f"
echo "Stop services: docker-compose down"
