#!/bin/bash

# Build Docker image for user-service from root folder
echo "Building user-service Docker image..."

# Build the Docker image
docker build -f user-service/Dockerfile -t user-service:latest .

if [ $? -eq 0 ]; then
    echo ""
    echo "✓ Build successful! Image: user-service:latest"
    echo ""
    echo "Next steps:"
    echo "  • Run with docker-compose: docker-compose up -d"
    echo "  • Run standalone: docker run -p 14001:14001 user-service:latest"
else
    echo ""
    echo "✗ Build failed!"
    exit 1
fi
