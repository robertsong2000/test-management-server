#!/usr/bin/env node

/**
 * Simple Test Management Server Start Script
 * A simplified version with better error handling
 */

const { spawn } = require('child_process');
const fs = require('fs');
const path = require('path');

// Colors for output
const colors = {
    reset: '\x1b[0m',
    green: '\x1b[32m',
    yellow: '\x1b[33m',
    blue: '\x1b[34m',
    red: '\x1b[31m'
};

// Logging functions
const log = {
    info: (msg) => console.log(`${colors.blue}[INFO]${colors.reset} ${msg}`),
    success: (msg) => console.log(`${colors.green}[SUCCESS]${colors.reset} ${msg}`),
    warning: (msg) => console.log(`${colors.yellow}[WARNING]${colors.reset} ${msg}`),
    error: (msg) => console.log(`${colors.red}[ERROR]${colors.reset} ${msg}`)
};

// Process references
let backendProcess = null;
let frontendProcess = null;

// Cleanup function
const cleanup = () => {
    log.info('Shutting down services...');

    if (backendProcess) {
        backendProcess.kill();
        backendProcess = null;
    }

    if (frontendProcess) {
        frontendProcess.kill();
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

// Main function
const main = async () => {
    try {
        log.info('Starting Test Management Server...');

        const projectRoot = __dirname;
        log.info(`Project root: ${projectRoot}`);

        // Check if backend is built
        const backendDir = path.join(projectRoot, 'backend');
        const targetDir = path.join(backendDir, 'target');

        if (!fs.existsSync(targetDir)) {
            log.error('Backend not built. Please run: cd backend && mvn clean package');
            process.exit(1);
        }

        // Find JAR file
        const jarFiles = fs.readdirSync(targetDir).filter(file =>
            file.endsWith('.jar') && !file.includes('-sources')
        );

        if (jarFiles.length === 0) {
            log.error('No JAR file found. Please build the backend first.');
            process.exit(1);
        }

        const jarFile = path.join(targetDir, jarFiles[0]);
        log.info(`Backend JAR: ${jarFile}`);

        // Check if frontend dependencies are installed
        const frontendDir = path.join(projectRoot, 'frontend');
        const nodeModulesDir = path.join(frontendDir, 'node_modules');

        if (!fs.existsSync(nodeModulesDir)) {
            log.warning('Frontend dependencies not found. Installing...');
            const npmInstall = spawn('npm', ['install'], {
                cwd: frontendDir,
                stdio: 'inherit'
            });

            await new Promise((resolve, reject) => {
                npmInstall.on('close', (code) => {
                    if (code === 0) {
                        resolve();
                    } else {
                        reject(new Error('npm install failed'));
                    }
                });
            });
        }

        console.log();
        log.info('Starting services...');

        // Start backend
        log.info('Starting backend with H2 database...');
        backendProcess = spawn('java', ['-jar', jarFile, '--spring.profiles.active=h2'], {
            cwd: backendDir,
            stdio: ['inherit', 'pipe', 'pipe']
        });

        backendProcess.stdout.on('data', (data) => {
            const output = data.toString();
            console.log(`[Backend] ${output.trim()}`);
        });

        backendProcess.stderr.on('data', (data) => {
            const output = data.toString();
            console.error(`[Backend Error] ${output.trim()}`);
        });

        backendProcess.on('error', (error) => {
            log.error(`Backend error: ${error.message}`);
            cleanup();
        });

        backendProcess.on('exit', (code) => {
            if (code !== 0) {
                log.error(`Backend exited with code ${code}`);
                cleanup();
            }
        });

        // Wait a bit for backend to start
        await new Promise(resolve => setTimeout(resolve, 5000));

        // Start frontend
        log.info('Starting frontend...');
        frontendProcess = spawn('npm', ['run', 'dev'], {
            cwd: frontendDir,
            stdio: ['inherit', 'pipe', 'pipe']
        });

        frontendProcess.stdout.on('data', (data) => {
            const output = data.toString();
            // Only show important frontend messages
            if (output.includes('Local:') || output.includes('ready')) {
                console.log(`[Frontend] ${output.trim()}`);
            }
        });

        frontendProcess.stderr.on('data', (data) => {
            const output = data.toString();
            console.error(`[Frontend Error] ${output.trim()}`);
        });

        frontendProcess.on('error', (error) => {
            log.error(`Frontend error: ${error.message}`);
            cleanup();
        });

        frontendProcess.on('exit', (code) => {
            if (code !== 0) {
                log.error(`Frontend exited with code ${code}`);
                cleanup();
            }
        });

        console.log();
        log.success('Test Management Server is starting...');
        console.log();
        console.log('Please wait for services to fully start...');
        console.log();

        // Show access information
        setTimeout(() => {
            console.log(`${colors.green}╔════════════════════════════════════════════════════════════════╗${colors.reset}`);
            console.log(`${colors.green}║                    ACCESS INFORMATION                         ║${colors.reset}`);
            console.log(`${colors.green}╠════════════════════════════════════════════════════════════════╣${colors.reset}`);
            console.log(`${colors.green}║  Frontend (Web UI):  http://localhost:3000                     ║${colors.reset}`);
            console.log(`${colors.green}║  Backend API:        http://localhost:8080                     ║${colors.reset}`);
            console.log(`${colors.green}║                                                              ║${colors.reset}`);
            console.log(`${colors.green}║  Service Status:                                               ║${colors.reset}`);
            console.log(`${colors.green}║  ├─ Backend PID:      ${backendProcess.pid ? backendProcess.pid.toString().padEnd(35) : 'Starting...'} ║${colors.reset}`);
            console.log(`${colors.green}║  └─ Frontend PID:     ${frontendProcess.pid ? frontendProcess.pid.toString().padEnd(35) : 'Starting...'} ║${colors.reset}`);
            console.log(`${colors.green}╚════════════════════════════════════════════════════════════════╝${colors.reset}`);
            console.log();
            log.info('Press Ctrl+C to stop all services');
        }, 8000);

        // Keep the process running
        process.stdin.resume();

    } catch (error) {
        log.error(`Startup failed: ${error.message}`);
        cleanup();
    }
};

// Handle uncaught exceptions
process.on('uncaughtException', (error) => {
    log.error(`Uncaught exception: ${error.message}`);
    cleanup();
});

// Start the application
main();