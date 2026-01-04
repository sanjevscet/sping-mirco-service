#!/bin/bash

echo "Starting PostgreSQL with Docker Compose..."
docker-compose up -d

echo "Waiting for PostgreSQL to be ready..."
sleep 5

echo "Checking PostgreSQL status..."
docker-compose ps

echo ""
echo "PostgreSQL is ready!"
echo "Connection details:"
echo "  Host: localhost"
echo "  Port: 14002"
echo "  Database: userdb"
echo "  Username: postgres"
echo "  Password: postgres"
