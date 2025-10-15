#!/usr/bin/env node

/**
 * Test Management Server Start Script
 * Cross-platform Node.js script to start both backend and frontend services
 */

const { spawn, exec } = require('child_process');
const fs = require('fs');
const path = require('path');
const http = require('http');

// Colors for output
const colors = {
    reset: '\x1b[0m',
    bright: '\x1b[1m',
    red: '\x1b[31m',
    green: '\x1b[32m',
    yellow: '\x1b[33m',
    blue: '\x1b[34m',
    magenta: '\x1b[35m',
    cyan: '\x1b[36m'
};

// Logging functions
const log = {
    info: (msg) => console.log(`${colors.blue}[INFO]${colors.reset} ${msg}`),
    success: (msg) => console.log(`${colors.green}[SUCCESS]${colors.reset} ${msg}`),
    warning: (msg) => console.log(`${colors.yellow}[WARNING]${colors.reset} ${msg}`),
    error: (msg) => console.log(`${colors.red}[ERROR]${colors.reset} ${msg}`)
};

// Configuration
const CONFIG = {
    backend: {
        port: 8080,
        healthCheck: '/api/v1/tasks/stats',
        startupTimeout: 60000 // 60 seconds
    },
    frontend: {
        port: 3000,
        healthCheck: '/',
        startupTimeout: 30000 // 30 seconds
    }
};

// Process references
let backendProcess = null;
let frontendProcess = null;

// Cleanup function
const cleanup = () => {
    log.info('Shutting down services...');

    if (backendProcess) {
        log.info('Stopping backend...');
        backendProcess.kill('SIGTERM');
        backendProcess = null;
    }

    if (frontendProcess) {
        log.info('Stopping frontend...');
        frontendProcess.kill('SIGTERM');
        frontendProcess = null;
    }

    setTimeout(() => {
        log.success('All services stopped');
        process.exit(0);
    }, 2000);
};

// Set up signal handlers
process.on('SIGINT', cleanup);
process.on('SIGTERM', cleanup);

// Check if a command exists
const commandExists = (command) => {
    return new Promise((resolve) => {
        exec(`which ${command}`, (error) => {
            resolve(!error);
        });
    });
};

// Check if a port is in use
const portInUse = (port) => {
    return new Promise((resolve) => {
        const server = http.createServer();

        server.listen(port, () => {
            server.once('close', () => resolve(false));
            server.close();
        });

        server.on('error', () => resolve(true));
    });
};

// Wait for service to be ready
const waitForService = async (port, service_name, health_path = '/') => {
    const maxAttempts = 30;
    let attempt = 1;

    log.info(`Waiting for ${service_name} to be ready on port ${port}...`);

    while (attempt <= maxAttempts) {
        try {
            // Use Node.js http module for better compatibility
            const response = await makeHttpRequest(port, health_path);
            if (response.success) {
                log.success(`${service_name} is ready!`);
                return true;
            }
        } catch (error) {
            // Service not ready yet
        }

        log.info(`Attempt ${attempt}/${maxAttempts}: Waiting for ${service_name}...`);
        await new Promise(resolve => setTimeout(resolve, 2000));
        attempt++;
    }

    log.error(`${service_name} failed to start within expected time`);
    return false;
};

// Simple HTTP request function
const makeHttpRequest = (port, path) => {
    return new Promise((resolve) => {
        const http = require('http');
        const options = {
            hostname: 'localhost',
            port: port,
            path: path,
            method: 'GET',
            timeout: 5000
        };

        const req = http.request(options, (res) => {
            resolve({ success: res.statusCode < 500 });
        });

        req.on('error', () => {
            resolve({ success: false });
        });

        req.on('timeout', () => {
            req.destroy();
            resolve({ success: false });
        });

        req.end();
    });
};

// Run command and return promise
const runCommand = (command, args, options = {}) => {
    return new Promise((resolve, reject) => {
        const child = spawn(command, args, {
            stdio: ['inherit', 'pipe', 'pipe'],
            ...options
        });

        let stdout = '';
        let stderr = '';

        child.stdout.on('data', (data) => {
            stdout += data.toString();
        });

        child.stderr.on('data', (data) => {
            stderr += data.toString();
        });

        child.on('close', (code) => {
            if (code === 0) {
                resolve({ stdout, stderr });
            } else {
                reject(new Error(`Command failed with code ${code}: ${stderr}`));
            }
        });

        child.on('error', reject);
    });
};

// Main function
const main = async () => {
    try {
        log.info('Starting Test Management Server...');
        console.log();

        // Check prerequisites
        log.info('Checking prerequisites...');

        const [javaExists, mavenExists, nodeExists, npmExists] = await Promise.all([
            commandExists('java'),
            commandExists('mvn'),
            commandExists('node'),
            commandExists('npm')
        ]);

        if (!javaExists) {
            log.error('Java is not installed. Please install Java 17 or later.');
            process.exit(1);
        }

        if (!mavenExists) {
            log.error('Maven is not installed. Please install Maven 3.8 or later.');
            process.exit(1);
        }

        if (!nodeExists) {
            log.error('Node.js is not installed. Please install Node.js 18 or later.');
            process.exit(1);
        }

        if (!npmExists) {
            log.error('npm is not installed. Please install npm.');
            process.exit(1);
        }

        log.success('All prerequisites are satisfied');

        // Check if ports are available
        const [backendPortInUse, frontendPortInUse] = await Promise.all([
            portInUse(CONFIG.backend.port),
            portInUse(CONFIG.frontend.port)
        ]);

        if (backendPortInUse) {
            log.error(`Port ${CONFIG.backend.port} is already in use. Please stop the service using this port.`);
            process.exit(1);
        }

        if (frontendPortInUse) {
            log.error(`Port ${CONFIG.frontend.port} is already in use. Please stop the service using this port.`);
            process.exit(1);
        }

        console.log();

        // Get project root
        const projectRoot = __dirname;
        log.info(`Project root: ${projectRoot}`);

        // Build backend
        log.info('Building backend...');
        const backendDir = path.join(projectRoot, 'backend');

        if (!fs.existsSync(path.join(backendDir, 'pom.xml'))) {
            log.error('Backend pom.xml not found. Make sure you\'re in the correct directory.');
            process.exit(1);
        }

        await runCommand('mvn', ['clean', 'package', '-DskipTests'], { cwd: backendDir });
        log.success('Backend built successfully');

        // Install frontend dependencies
        log.info('Installing frontend dependencies...');
        const frontendDir = path.join(projectRoot, 'frontend');

        if (!fs.existsSync(path.join(frontendDir, 'package.json'))) {
            log.error('Frontend package.json not found. Make sure you\'re in the correct directory.');
            process.exit(1);
        }

        await runCommand('npm', ['install'], { cwd: frontendDir });
        log.success('Frontend dependencies installed successfully');

        console.log();

        // Start backend
        log.info('Starting backend service...');

        // Find JAR file
        const targetDir = path.join(backendDir, 'target');
        const jarFiles = fs.readdirSync(targetDir).filter(file => file.endsWith('.jar') && !file.includes('-sources'));

        if (jarFiles.length === 0) {
            log.error('No JAR file found in target directory');
            process.exit(1);
        }

        const jarFile = path.join(targetDir, jarFiles[0]);
        log.info(`Starting backend from: ${jarFile}`);

        // Create log file
        const backendLogFile = path.join(projectRoot, 'backend.log');

        // Start backend process with combined output and H2 profile
        backendProcess = spawn('java', ['-jar', jarFile, '--spring.profiles.active=h2'], {
            cwd: backendDir,
            stdio: ['inherit', 'pipe', 'pipe'],
            detached: false
        });

        // Handle backend output
        backendProcess.stdout.on('data', (data) => {
            const output = data.toString();
            fs.appendFileSync(backendLogFile, `[BACKEND] ${new Date().toISOString()} ${output}`);
            // Also show key startup messages
            if (output.includes('Started') || output.includes('port') || output.includes('ERROR')) {
                console.log(`[Backend] ${output.trim()}`);
            }
        });

        backendProcess.stderr.on('data', (data) => {
            const output = data.toString();
            fs.appendFileSync(backendLogFile, `[BACKEND ERROR] ${new Date().toISOString()} ${output}`);
            console.error(`[Backend Error] ${output.trim()}`);
        });

        backendProcess.on('error', (error) => {
            log.error(`Failed to start backend: ${error.message}`);
            cleanup();
        });

        backendProcess.on('exit', (code) => {
            if (code !== 0) {
                log.error(`Backend exited with code ${code}`);
                cleanup();
            }
        });

        log.info(`Backend started with PID: ${backendProcess.pid}`);

        // Wait for backend to be ready
        const backendReady = await waitForService(CONFIG.backend.port, 'Backend', CONFIG.backend.healthCheck);
        if (!backendReady) {
            log.error('Backend failed to start. Check backend.log for details.');
            cleanup();
            return;
        }

        // Start frontend
        log.info('Starting frontend service...');

        // Create log file
        const frontendLogFile = path.join(projectRoot, 'frontend.log');

        // Start frontend process
        frontendProcess = spawn('npm', ['run', 'dev'], {
            cwd: frontendDir,
            stdio: ['inherit', 'pipe', 'pipe'],
            detached: false
        });

        // Handle frontend output
        frontendProcess.stdout.on('data', (data) => {
            const output = data.toString();
            fs.appendFileSync(frontendLogFile, `[FRONTEND] ${new Date().toISOString()} ${output}`);
            // Show important frontend messages
            if (output.includes('Local:') || output.includes('ready') || output.includes('ERROR')) {
                console.log(`[Frontend] ${output.trim()}`);
            }
        });

        frontendProcess.stderr.on('data', (data) => {
            const output = data.toString();
            fs.appendFileSync(frontendLogFile, `[FRONTEND ERROR] ${new Date().toISOString()} ${output}`);
            console.error(`[Frontend Error] ${output.trim()}`);
        });

        frontendProcess.on('error', (error) => {
            log.error(`Failed to start frontend: ${error.message}`);
            cleanup();
        });

        frontendProcess.on('exit', (code) => {
            if (code !== 0) {
                log.error(`Frontend exited with code ${code}`);
                cleanup();
            }
        });

        log.info(`Frontend started with PID: ${frontendProcess.pid}`);

        // Wait for frontend to be ready
        const frontendReady = await waitForService(CONFIG.frontend.port, 'Frontend', CONFIG.frontend.healthCheck);
        if (!frontendReady) {
            log.error('Frontend failed to start. Check frontend.log for details.');
            cleanup();
            return;
        }

        console.log();

        // Display access information
        log.success('Test Management Server is running!');
        console.log();
        console.log(`${colors.green}╔════════════════════════════════════════════════════════════════╗${colors.reset}`);
        console.log(`${colors.green}║                    ACCESS INFORMATION                         ║${colors.reset}`);
        console.log(`${colors.green}╠════════════════════════════════════════════════════════════════╣${colors.reset}`);
        console.log(`${colors.green}║  Frontend (Web UI):  http://localhost:3000                     ║${colors.reset}`);
        console.log(`${colors.green}║  Backend API:        http://localhost:8080                     ║${colors.reset}`);
        console.log(`${colors.green}║  API Docs:           http://localhost:8080/swagger-ui.html     ║${colors.reset}`);
        console.log(`${colors.green}║                                                              ║${colors.reset}`);
        console.log(`${colors.green}║  Service Status:                                               ║${colors.reset}`);
        console.log(`${colors.green}║  ├─ Backend PID:      ${backendProcess.pid.toString().padEnd(35)} ║${colors.reset}`);
        console.log(`${colors.green}║  └─ Frontend PID:     ${frontendProcess.pid.toString().padEnd(35)} ║${colors.reset}`);
        console.log(`${colors.green}║                                                              ║${colors.reset}`);
        console.log(`${colors.green}║  Logs:                                                        ║${colors.reset}`);
        console.log(`${colors.green}║  ├─ Backend:          ${backendLogFile.padEnd(57)} ║${colors.reset}`);
        console.log(`${colors.green}║  └─ Frontend:         ${frontendLogFile.padEnd(57)} ║${colors.reset}`);
        console.log(`${colors.green}╚════════════════════════════════════════════════════════════════╝${colors.reset}`);
        console.log();
        log.info('Press Ctrl+C to stop all services');

        // Keep the process running
        process.stdin.resume();

    } catch (error) {
        log.error(`Startup failed: ${error.message}`);
        console.error(error);
        cleanup();
    }
};

// Handle uncaught exceptions
process.on('uncaughtException', (error) => {
    log.error(`Uncaught exception: ${error.message}`);
    cleanup();
});

process.on('unhandledRejection', (reason, promise) => {
    log.error(`Unhandled rejection at ${promise}: ${reason}`);
    cleanup();
});

// Start the application
main();