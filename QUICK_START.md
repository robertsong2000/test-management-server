# Quick Start Guide

## 一键启动脚本

我已经为您创建了多种启动方式，您可以根据您的操作系统选择合适的方式：

### 🚀 方法 1: 简化启动脚本（推荐，已修复问题）

```bash
# 确保后端已构建（使用 H2 内存数据库，无需安装 PostgreSQL）
cd backend && mvn clean package -DskipTests && cd ..

# 启动所有服务
node start-simple.js
```

**✅ 新特性**: 使用 H2 内存数据库，零配置启动！

### 🚀 方法 2: Node.js 脚本（跨平台，已修复）

```bash
# 安装依赖（仅第一次需要）
npm install

# 启动所有服务
npm start
```

### 🚀 方法 3: Shell 脚本（Linux/macOS）

```bash
# 给脚本执行权限（仅第一次需要）
chmod +x start.sh

# 启动所有服务
./start.sh
```

### 🚀 方法 4: Batch 脚本（Windows）

```cmd
# 双击运行或在命令行执行
start.bat
```

### 🚀 方法 5: Docker（最简单，推荐新手）

```bash
cd docker
docker-compose up -d
```

## 🛑 停止服务

### 停止脚本启动的服务

```bash
# Linux/macOS
./stop.sh

# Windows
stop.bat
```

### 停止 Docker 服务

```bash
cd docker
docker-compose down
```

## 📋 启动前检查

### MVP 版本最低要求：
1. **Java 17+** - 运行后端服务
2. **Maven 3.8+** - 构建后端项目
3. **Node.js 18+** - 运行前端服务
4. **npm** - 安装前端依赖

### 完整版本额外要求：
5. **PostgreSQL** - 生产数据库（MVP 使用 H2 内存数据库）
6. **Redis** - 缓存服务（MVP 可选）

**💡 提示**: MVP 版本使用 H2 内存数据库，无需安装 PostgreSQL 和 Redis！

## 🔗 访问地址

启动成功后，您可以通过以下地址访问：

- **前端界面**: http://localhost:3000
- **后端API**: http://localhost:8080
- **API文档**: http://localhost:8080/swagger-ui.html
- **H2 数据库控制台**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:testmanagementdb`
  - 用户名: `sa`
  - 密码: `password`

## 📝 日志文件

启动过程中会产生以下日志文件：

- `backend.log` - 后端服务日志
- `frontend.log` - 前端服务日志

## 🐛 故障排除

### 🔧 启动脚本错误

**错误: "The argument 'stdio' is invalid"**
- ✅ 已修复！请使用 `node start-simple.js` 或更新的启动脚本

**错误: 后端启动失败**
```bash
# 检查后端是否已构建
ls backend/target/*.jar

# 如果没有JAR文件，请构建后端
cd backend
mvn clean package -DskipTests
cd ..
```

### 端口被占用

如果遇到端口被占用的错误：

```bash
# 查看端口占用情况（Linux/macOS）
lsof -i :8080
lsof -i :3000

# 查看端口占用情况（Windows）
netstat -ano | findstr :8080
netstat -ano | findstr :3000

# 强制停止占用端口的进程（Linux/macOS）
kill -9 $(lsof -ti:8080)
kill -9 $(lsof -ti:3000)
```

### 权限问题

如果脚本没有执行权限：

```bash
# Linux/macOS
chmod +x start.sh stop.sh start-simple.js
```

### 依赖问题

如果遇到依赖相关错误：

```bash
# 重新安装所有依赖
npm run setup

# 或者分别安装
npm install
cd frontend && npm install
```

### Node.js 版本问题

如果遇到 Node.js 版本兼容问题：

```bash
# 检查 Node.js 版本
node --version  # 应该是 18+

# 如果版本过低，请升级 Node.js 或使用 nvm
nvm install 18
nvm use 18
```

### 数据库连接问题

如果遇到数据库连接错误，请确保：

1. PostgreSQL 服务正在运行
2. 数据库连接配置正确（检查 `backend/src/main/resources/application.yml`）
3. 数据库 `test_management` 已创建

**快速数据库启动（使用 Docker）:**
```bash
docker run -d --name postgres \
  -e POSTGRES_DB=test_management \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:15
```

### Redis 连接问题

如果遇到 Redis 连接错误：

1. 确保 Redis 服务正在运行
2. 检查 Redis 配置（默认 localhost:6379）

**快速 Redis 启动（使用 Docker）:**
```bash
docker run -d --name redis -p 6379:6379 redis:7-alpine
```

### 前端构建问题

如果前端构建失败：

```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
npm run build
```

## 📖 详细文档

更多详细信息请参考 [README.md](README.md) 文件。

## 🎯 功能演示

启动成功后，您可以：

1. **访问仪表板** - 查看系统概览和统计信息
2. **管理任务** - 创建、查看和管理测试任务
3. **管理代理** - 注册和监控测试执行代理
4. **查看结果** - 测试结果展示和分析
5. **配置 GitLab** - 设置 CI/CD 集成

## 💡 提示

- 首次启动可能需要较长时间来下载依赖和构建项目
- 如果使用 Docker，所有依赖都会自动处理
- 建议使用 Docker 方式进行快速演示和测试