#!/bin/bash

# Test Management Server Start Script
# This script starts both backend and frontend services

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if a command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to check if a port is in use
port_in_use() {
    lsof -Pi :$1 -sTCP:LISTEN -t >/dev/null 2>&1
}

# Function to wait for service to be ready
wait_for_service() {
    local port=$1
    local service_name=$2
    local max_attempts=30
    local attempt=1

    print_status "Waiting for $service_name to be ready on port $port..."

    while [ $attempt -le $max_attempts ]; do
        if port_in_use $port; then
            print_success "$service_name is ready!"
            return 0
        fi

        print_status "Attempt $attempt/$max_attempts: Waiting for $service_name..."
        sleep 2
        ((attempt++))
    done

    print_error "$service_name failed to start within expected time"
    return 1
}

# Function to cleanup processes on exit
cleanup() {
    print_status "Shutting down services..."

    # Kill background processes
    if [ ! -z "$BACKEND_PID" ]; then
        print_status "Stopping backend (PID: $BACKEND_PID)..."
        kill $BACKEND_PID 2>/dev/null || true
    fi

    if [ ! -z "$FRONTEND_PID" ]; then
        print_status "Stopping frontend (PID: $FRONTEND_PID)..."
        kill $FRONTEND_PID 2>/dev/null || true
    fi

    # Wait a moment for processes to terminate
    sleep 2

    print_success "All services stopped"
    exit 0
}

# Set up signal handlers
trap cleanup SIGINT SIGTERM

# Main script starts here
print_status "Starting Test Management Server..."
echo

# Check prerequisites
print_status "Checking prerequisites..."

if ! command_exists java; then
    print_error "Java is not installed. Please install Java 17 or later."
    exit 1
fi

if ! command_exists mvn; then
    print_error "Maven is not installed. Please install Maven 3.8 or later."
    exit 1
fi

if ! command_exists node; then
    print_error "Node.js is not installed. Please install Node.js 18 or later."
    exit 1
fi

if ! command_exists npm; then
    print_error "npm is not installed. Please install npm."
    exit 1
fi

print_success "All prerequisites are satisfied"

# Check if ports are available
if port_in_use 8080; then
    print_warning "Port 8080 is already in use. Please stop the service using this port."
    print_status "You can find the process using: lsof -i :8080"
    exit 1
fi

if port_in_use 3000; then
    print_warning "Port 3000 is already in use. Please stop the service using this port."
    print_status "You can find the process using: lsof -i :3000"
    exit 1
fi

# Check if PostgreSQL and Redis are running (optional)
print_status "Checking for optional dependencies..."

if command_exists psql; then
    print_status "PostgreSQL client found"
else
    print_warning "PostgreSQL client not found. Make sure PostgreSQL is running on localhost:5432"
fi

if command_exists redis-cli; then
    print_status "Redis client found"
    if redis-cli ping >/dev/null 2>&1; then
        print_success "Redis server is running"
    else
        print_warning "Redis server is not running. Please start Redis on localhost:6379"
    fi
else
    print_warning "Redis client not found. Make sure Redis is running on localhost:6379"
fi

echo

# Navigate to project root
cd "$(dirname "$0")"
PROJECT_ROOT=$(pwd)

print_status "Project root: $PROJECT_ROOT"

# Build backend
print_status "Building backend..."
cd "$PROJECT_ROOT/backend"

if [ ! -f "pom.xml" ]; then
    print_error "Backend pom.xml not found. Make sure you're in the correct directory."
    exit 1
fi

mvn clean package -DskipTests
if [ $? -ne 0 ]; then
    print_error "Backend build failed"
    exit 1
fi

print_success "Backend built successfully"

# Install frontend dependencies
print_status "Installing frontend dependencies..."
cd "$PROJECT_ROOT/frontend"

if [ ! -f "package.json" ]; then
    print_error "Frontend package.json not found. Make sure you're in the correct directory."
    exit 1
fi

npm install
if [ $? -ne 0 ]; then
    print_error "Frontend dependency installation failed"
    exit 1
fi

print_success "Frontend dependencies installed successfully"

echo

# Start backend
print_status "Starting backend service..."
cd "$PROJECT_ROOT/backend"

# Find the JAR file
JAR_FILE=$(find target -name "*.jar" -not -name "*-sources.jar" | head -n 1)

if [ -z "$JAR_FILE" ]; then
    print_error "No JAR file found in target directory"
    exit 1
fi

print_status "Starting backend from: $JAR_FILE"

# Start backend in background
java -jar "$JAR_FILE" > "$PROJECT_ROOT/backend.log" 2>&1 &
BACKEND_PID=$!

print_status "Backend started with PID: $BACKEND_PID"

# Wait for backend to be ready
if ! wait_for_service 8080 "Backend"; then
    print_error "Backend failed to start. Check backend.log for details."
    cleanup
    exit 1
fi

# Start frontend
print_status "Starting frontend service..."
cd "$PROJECT_ROOT/frontend"

# Start frontend in background
npm run dev > "$PROJECT_ROOT/frontend.log" 2>&1 &
FRONTEND_PID=$!

print_status "Frontend started with PID: $FRONTEND_PID"

# Wait for frontend to be ready
if ! wait_for_service 3000 "Frontend"; then
    print_error "Frontend failed to start. Check frontend.log for details."
    cleanup
    exit 1
fi

echo

# Display access information
print_success "Test Management Server is running!"
echo
echo -e "${GREEN}╔════════════════════════════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║                    ACCESS INFORMATION                         ║${NC}"
echo -e "${GREEN}╠════════════════════════════════════════════════════════════════╣${NC}"
echo -e "${GREEN}║  Frontend (Web UI):  http://localhost:3000                     ║${NC}"
echo -e "${GREEN}║  Backend API:        http://localhost:8080                     ║${NC}"
echo -e "${GREEN}║  API Docs:           http://localhost:8080/swagger-ui.html     ║${NC}"
echo -e "${GREEN}║                                                              ║${NC}"
echo -e "${GREEN}║  Service Status:                                               ║${NC}"
echo -e "${GREEN}║  ├─ Backend PID:      $BACKEND_PID                            ║${NC}"
echo -e "${GREEN}║  └─ Frontend PID:     $FRONTEND_PID                           ║${NC}"
echo -e "${GREEN}║                                                              ║${NC}"
echo -e "${GREEN}║  Logs:                                                        ║${NC}"
echo -e "${GREEN}║  ├─ Backend:          $PROJECT_ROOT/backend.log               ║${NC}"
echo -e "${GREEN}║  └─ Frontend:         $PROJECT_ROOT/frontend.log              ║${NC}"
echo -e "${GREEN}╚════════════════════════════════════════════════════════════════╝${NC}"
echo
print_status "Press Ctrl+C to stop all services"

# Wait for user interrupt
while true; do
    sleep 1
done