#!/bin/bash

# Test Management Server Stop Script
# This script stops both backend and frontend services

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

# Function to stop process by port
stop_process_by_port() {
    local port=$1
    local service_name=$2

    print_status "Stopping $service_name (port $port)..."

    local pid=$(lsof -ti:$port 2>/dev/null)

    if [ -n "$pid" ]; then
        kill -TERM $pid 2>/dev/null || true
        sleep 2

        # Check if process is still running
        if kill -0 $pid 2>/dev/null; then
            print_warning "Force killing $service_name..."
            kill -KILL $pid 2>/dev/null || true
        fi

        print_success "$service_name stopped"
    else
        print_status "$service_name is not running"
    fi
}

# Function to stop Java processes (backend)
stop_java_processes() {
    print_status "Looking for Java processes running the test management server..."

    local pids=$(jps -v 2>/dev/null | grep "test-management-server" | awk '{print $1}' || true)

    if [ -n "$pids" ]; then
        for pid in $pids; do
            print_status "Stopping Java process $pid..."
            kill -TERM $pid 2>/dev/null || true
            sleep 2

            if kill -0 $pid 2>/dev/null; then
                print_warning "Force killing Java process $pid..."
                kill -KILL $pid 2>/dev/null || true
            fi
        done
        print_success "All Java processes stopped"
    else
        print_status "No Java processes found"
    fi
}

# Function to stop Node.js processes (frontend)
stop_node_processes() {
    print_status "Looking for Node.js processes running the frontend..."

    local pids=$(ps aux 2>/dev/null | grep "npm run dev" | grep -v grep | awk '{print $2}' || true)

    if [ -n "$pids" ]; then
        for pid in $pids; do
            print_status "Stopping Node.js process $pid..."
            kill -TERM $pid 2>/dev/null || true
            sleep 2

            if kill -0 $pid 2>/dev/null; then
                print_warning "Force killing Node.js process $pid..."
                kill -KILL $pid 2>/dev/null || true
            fi
        done
        print_success "All Node.js processes stopped"
    else
        print_status "No Node.js processes found"
    fi
}

# Main script starts here
print_status "Stopping Test Management Server..."
echo

# Navigate to project root
cd "$(dirname "$0")"
PROJECT_ROOT=$(pwd)

print_status "Project root: $PROJECT_ROOT"

# Stop services by port
stop_process_by_port 8080 "Backend Service"
stop_process_by_port 3000 "Frontend Service"

# Stop by process name (more reliable)
stop_java_processes
stop_node_processes

# Clean up log files (optional)
read -p "Do you want to clean up log files? (y/N): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    print_status "Cleaning up log files..."
    rm -f "$PROJECT_ROOT/backend.log" "$PROJECT_ROOT/frontend.log"
    print_success "Log files cleaned up"
fi

# Clean up temporary files
print_status "Cleaning up temporary files..."
rm -f "$PROJECT_ROOT/backend.pid" "$PROJECT_ROOT/frontend.pid" 2>/dev/null || true

echo
print_success "Test Management Server has been stopped completely"

# Show final status
echo
print_status "Final status check:"

if lsof -i:8080 >/dev/null 2>&1; then
    print_warning "Port 8080 is still in use"
else
    print_success "Port 8080 is free"
fi

if lsof -i:3000 >/dev/null 2>&1; then
    print_warning "Port 3000 is still in use"
else
    print_success "Port 3000 is free"
fi