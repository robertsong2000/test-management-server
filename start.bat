@echo off
REM Test Management Server Start Script for Windows
REM This script starts both backend and frontend services

setlocal enabledelayedexpansion

REM Colors for output (limited support in Windows)
set "INFO=[INFO]"
set "SUCCESS=[SUCCESS]"
set "WARNING=[WARNING]"
set "ERROR=[ERROR]"

REM Function to print status
echo %INFO% Starting Test Management Server...
echo.

REM Check prerequisites
echo %INFO% Checking prerequisites...

REM Check Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR% Java is not installed. Please install Java 17 or later.
    pause
    exit /b 1
)

REM Check Maven
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR% Maven is not installed. Please install Maven 3.8 or later.
    pause
    exit /b 1
)

REM Check Node.js
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR% Node.js is not installed. Please install Node.js 18 or later.
    pause
    exit /b 1
)

REM Check npm
npm --version >nul 2>&1
if %errorlevel% neq 0 (
    echo %ERROR% npm is not installed. Please install npm.
    pause
    exit /b 1
)

echo %SUCCESS% All prerequisites are satisfied

REM Check if ports are available
netstat -an | findstr :8080 >nul 2>&1
if %errorlevel% equ 0 (
    echo %WARNING% Port 8080 is already in use. Please stop the service using this port.
    echo You can find the process using: netstat -ano ^| findstr :8080
    pause
    exit /b 1
)

netstat -an | findstr :3000 >nul 2>&1
if %errorlevel% equ 0 (
    echo %WARNING% Port 3000 is already in use. Please stop the service using this port.
    echo You can find the process using: netstat -ano ^| findstr :3000
    pause
    exit /b 1
)

echo.

REM Navigate to project root
cd /d "%~dp0"
set "PROJECT_ROOT=%cd%"

echo %INFO% Project root: %PROJECT_ROOT%

REM Build backend
echo %INFO% Building backend...
cd "%PROJECT_ROOT%\backend"

if not exist "pom.xml" (
    echo %ERROR% Backend pom.xml not found. Make sure you're in the correct directory.
    pause
    exit /b 1
)

call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo %ERROR% Backend build failed
    pause
    exit /b 1
)

echo %SUCCESS% Backend built successfully

REM Install frontend dependencies
echo %INFO% Installing frontend dependencies...
cd "%PROJECT_ROOT%\frontend"

if not exist "package.json" (
    echo %ERROR% Frontend package.json not found. Make sure you're in the correct directory.
    pause
    exit /b 1
)

call npm install
if %errorlevel% neq 0 (
    echo %ERROR% Frontend dependency installation failed
    pause
    exit /b 1
)

echo %SUCCESS% Frontend dependencies installed successfully

echo.

REM Start backend
echo %INFO% Starting backend service...
cd "%PROJECT_ROOT%\backend"

REM Find the JAR file
set "JAR_FILE="
for /f "delims=" %%f in ('dir /b target\*.jar 2^>nul ^| findstr /v sources') do (
    set "JAR_FILE=target\%%f"
    goto :found_jar
)

:found_jar
if "%JAR_FILE%"=="" (
    echo %ERROR% No JAR file found in target directory
    pause
    exit /b 1
)

echo %INFO% Starting backend from: %JAR_FILE%

REM Start backend in background
start "Backend Service" cmd /c "java -jar %JAR_FILE% > ..\backend.log 2>&1"

echo %INFO% Backend started in new window

REM Wait a bit for backend to start
echo %INFO% Waiting for backend to start...
timeout /t 10 /nobreak >nul

REM Start frontend
echo %INFO% Starting frontend service...
cd "%PROJECT_ROOT%\frontend"

REM Start frontend in background
start "Frontend Service" cmd /c "npm run dev > ..\frontend.log 2>&1"

echo %INFO% Frontend started in new window

REM Wait a bit for frontend to start
echo %INFO% Waiting for frontend to start...
timeout /t 10 /nobreak >nul

echo.

REM Display access information
echo %SUCCESS% Test Management Server is running!
echo.
echo ╔════════════════════════════════════════════════════════════════╗
echo ║                    ACCESS INFORMATION                         ║
echo ╠════════════════════════════════════════════════════════════════╣
echo ║  Frontend (Web UI):  http://localhost:3000                     ║
echo ║  Backend API:        http://localhost:8080                     ║
echo ║  API Docs:           http://localhost:8080/swagger-ui.html     ║
echo ║                                                              ║
echo ║  Logs:                                                        ║
echo ║  ├─ Backend:          %PROJECT_ROOT%\backend.log               ║
echo ║  └─ Frontend:         %PROJECT_ROOT%\frontend.log              ║
echo ╚════════════════════════════════════════════════════════════════╝
echo.
echo %INFO% Services are running in separate windows.
echo %INFO% Close those windows to stop the services.
echo %INFO% Press any key to exit this script...
pause >nul