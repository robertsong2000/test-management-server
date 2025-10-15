@echo off
REM Test Management Server Stop Script for Windows
REM This script stops both backend and frontend services

setlocal enabledelayedexpansion

set "INFO=[INFO]"
set "SUCCESS=[SUCCESS]"
set "WARNING=[WARNING]"
set "ERROR=[ERROR]"

echo %INFO% Stopping Test Management Server...
echo.

REM Navigate to project root
cd /d "%~dp0"
set "PROJECT_ROOT=%cd%"

echo %INFO% Project root: %PROJECT_ROOT%

REM Function to kill process by port
:kill_by_port
set "port=%~1"
set "service_name=%~2"

echo %INFO% Stopping %service_name% (port %port%)...

for /f "tokens=5" %%a in ('netstat -ano ^| findstr :%port%') do (
    echo %INFO% Killing process %%a...
    taskkill /PID %%a /F >nul 2>&1
    if !errorlevel! equ 0 (
        echo %SUCCESS% %service_name% stopped
    ) else (
        echo %WARNING% Could not stop %service_name%
    )
)
goto :eof

REM Stop backend
call :kill_by_port 8080 "Backend Service"

REM Stop frontend
call :kill_by_port 3000 "Frontend Service"

REM Stop Java processes by name
echo %INFO% Looking for Java processes...
for /f "tokens=2" %%a in ('tasklist /fi "imagename eq java.exe" /fo csv ^| find "java.exe"') do (
    set "java_cmd=%%~a"
    echo !java_cmd! | findstr /i "test-management" >nul
    if !errorlevel! equ 0 (
        echo %INFO% Stopping Java process %%a...
        taskkill /PID %%a /F >nul 2>&1
        if !errorlevel! equ 0 (
            echo %SUCCESS% Java process stopped
        )
    )
)

REM Stop Node.js processes by command line
echo %INFO% Looking for Node.js processes...
for /f "tokens=2" %%a in ('tasklist /fi "imagename eq node.exe" /fo csv ^| find "node.exe"') do (
    set "node_cmd=%%~a"
    echo !node_cmd! | findstr /i "npm run dev" >nul
    if !errorlevel! equ 0 (
        echo %INFO% Stopping Node.js process %%a...
        taskkill /PID %%a /F >nul 2>&1
        if !errorlevel! equ 0 (
            echo %SUCCESS% Node.js process stopped
        )
    )
)

REM Ask about log cleanup
set /p cleanup_logs="Do you want to clean up log files? (y/N): "
if /i "%cleanup_logs%"=="y" (
    echo %INFO% Cleaning up log files...
    if exist "%PROJECT_ROOT%\backend.log" del "%PROJECT_ROOT%\backend.log"
    if exist "%PROJECT_ROOT%\frontend.log" del "%PROJECT_ROOT%\frontend.log"
    echo %SUCCESS% Log files cleaned up
)

REM Clean up PID files
if exist "%PROJECT_ROOT%\backend.pid" del "%PROJECT_ROOT%\backend.pid"
if exist "%PROJECT_ROOT%\frontend.pid" del "%PROJECT_ROOT%\frontend.pid"

echo.
echo %SUCCESS% Test Management Server has been stopped completely

REM Show final status
echo.
echo %INFO% Final status check:

netstat -an | findstr :8080 >nul 2>&1
if %errorlevel% equ 0 (
    echo %WARNING% Port 8080 is still in use
) else (
    echo %SUCCESS% Port 8080 is free
)

netstat -an | findstr :3000 >nul 2>&1
if %errorlevel% equ 0 (
    echo %WARNING% Port 3000 is still in use
) else (
    echo %SUCCESS% Port 3000 is free
)

pause