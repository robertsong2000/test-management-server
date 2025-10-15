# Test Management Server MVP

A comprehensive test management server for automotive CI/CD environments, built with Spring Boot backend and Vue.js frontend.

## Overview

This MVP implements the core features of a test management system:

- **Task Management**: Create, monitor, and manage test tasks
- **Agent Management**: Register and monitor test execution agents
- **Real-time Scheduling**: Automatic task assignment to available agents
- **GitLab Integration**: Webhook-based test triggering from GitLab CI/CD
- **Dashboard**: Real-time monitoring and statistics
- **Result Collection**: Test result storage and analysis

## Architecture

```
test-management-server/
├── backend/                 # Spring Boot REST API
│   ├── src/main/java/com/testmanagement/
│   │   ├── controller/      # REST controllers
│   │   ├── service/         # Business logic
│   │   ├── repository/      # Data access layer
│   │   ├── entity/          # Database entities
│   │   ├── dto/             # Data transfer objects
│   │   └── config/          # Configuration classes
│   └── src/main/resources/  # Application configuration
├── frontend/                # Vue.js SPA
│   ├── src/
│   │   ├── views/           # Page components
│   │   ├── services/        # API services
│   │   ├── router/          # Vue Router configuration
│   │   └── components/      # Reusable components
├── docker/                  # Docker configuration
└── README.md
```

## Technology Stack

### Backend
- **Spring Boot 3.2.0** - Main application framework
- **Spring Data JPA** - Database access
- **PostgreSQL** - Primary database
- **Redis** - Caching and session storage
- **Spring WebSocket** - Real-time communication
- **Maven** - Build tool

### Frontend
- **Vue.js 3** - Frontend framework
- **Element Plus** - UI component library
- **Vue Router** - Client-side routing
- **Axios** - HTTP client
- **Chart.js** - Data visualization
- **Vite** - Build tool

## Quick Start

### Prerequisites

- Java 17+
- Node.js 18+
- PostgreSQL 15+
- Redis 7+
- Maven 3.8+

### Option 1: Docker Compose (Recommended)

1. Clone the repository:
```bash
git clone <repository-url>
cd test-management-server
```

2. Start all services:
```bash
cd docker
docker-compose up -d
```

3. Access the application:
- Frontend: http://localhost:3000
- Backend API: http://localhost:8080

### Option 2: Manual Setup

#### Backend Setup

1. Navigate to backend directory:
```bash
cd backend
```

2. Build the project:
```bash
mvn clean install
```

3. Start the application:
```bash
mvn spring-boot:run
```

#### Frontend Setup

1. Navigate to frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm run dev
```

## API Documentation

### Task Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/tasks` | Get all tasks |
| POST | `/api/v1/tasks` | Create new task |
| GET | `/api/v1/tasks/{id}` | Get task by ID |
| PUT | `/api/v1/tasks/{id}` | Update task |
| DELETE | `/api/v1/tasks/{id}` | Delete task |
| POST | `/api/v1/tasks/{id}/cancel` | Cancel task |

### Agent Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/agents` | Get all agents |
| POST | `/api/v1/agents` | Register new agent |
| GET | `/api/v1/agents/{id}` | Get agent by ID |
| POST | `/api/v1/agents/{id}/heartbeat` | Send heartbeat |
| DELETE | `/api/v1/agents/{id}` | Delete agent |

### GitLab Integration

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/webhooks/gitlab` | GitLab webhook endpoint |
| GET | `/api/webhooks/gitlab/status` | Get integration status |

## Configuration

### Backend Configuration

Edit `backend/src/main/resources/application.yml`:

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/test_management
    username: postgres
    password: postgres

  data:
    redis:
      host: localhost
      port: 6379

test-management:
  scheduling:
    enabled: true
    interval: 30000  # 30 seconds
  agent:
    heartbeat-timeout: 60000  # 1 minute
  gitlab:
    secret: your-webhook-secret
```

### GitLab Webhook Setup

1. In your GitLab project, go to **Settings → Webhooks**
2. Add a new webhook with URL: `http://your-server:8080/api/webhooks/gitlab`
3. Set the secret token to match `test-management.gitlab.secret`
4. Select trigger events: **Pipeline events** and **Push events**
5. Save the webhook

## Features

### 1. Dashboard
- Real-time statistics
- Task and agent status charts
- Recent activity feed

### 2. Task Management
- Create and manage test tasks
- Priority-based scheduling
- Status tracking and updates
- Task cancellation

### 3. Agent Management
- Agent registration and monitoring
- Heartbeat tracking
- Current task assignment
- Performance metrics

### 4. Real-time Updates
- WebSocket-based live updates
- Automatic dashboard refresh
- Task status notifications

### 5. GitLab Integration
- Automatic test creation from pipelines
- Push-based test triggering
- Configurable event handling

## Development

### Running Tests

#### Backend Tests
```bash
cd backend
mvn test
```

#### Frontend Tests
```bash
cd frontend
npm run test
```

### Building for Production

#### Backend
```bash
cd backend
mvn clean package
```

#### Frontend
```bash
cd frontend
npm run build
```

## Monitoring

### Application Logs
- Backend logs: Console output
- Frontend logs: Browser developer console

### Database Access
- PostgreSQL: localhost:5432
- Redis: localhost:6379

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Ensure PostgreSQL is running
   - Check database credentials in application.yml

2. **Redis Connection Error**
   - Ensure Redis is running
   - Verify Redis host and port configuration

3. **Frontend Not Loading**
   - Check if backend is accessible at http://localhost:8080
   - Verify API proxy configuration in vite.config.js

4. **GitLab Webhook Not Working**
   - Verify webhook URL is accessible
   - Check secret token configuration
   - Review webhook payload in GitLab

## Future Enhancements

This MVP includes the core functionality. Planned enhancements include:

- [ ] Advanced scheduling algorithms
- [ ] Resource reservation system
- [ ] Detailed test reporting
- [ ] Agent performance analytics
- [ ] Multi-tenant support
- [ ] Advanced GitLab integration
- [ ] Container orchestration support
- [ ] Performance optimization
- [ ] Security enhancements
- [ ] Comprehensive testing suite

## License

This project is licensed under the MIT License.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## Support

For support and questions, please open an issue in the repository.