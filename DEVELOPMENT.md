# Development Guide

## Getting Started

This guide will help you set up the local development environment for the Risk Management Assessment System.

## Prerequisites

### Required
- Docker Desktop (includes Docker Compose)
- OR: Java 17+, Node.js 18+, Maven 3.9+, PostgreSQL 15

### Optional
- Git
- VS Code or IntelliJ IDEA
- Postman or GraphQL Client for API testing

## Quick Start (Docker Compose - Recommended)

### Step 1: Clone & Setup
```bash
git clone <your-repo-url>
cd riskmanagementassesment
```

### Step 2: Start Services
```bash
docker-compose up --build
```

### Step 3: Verify Services
- Backend: http://localhost:8080/api/graphql
- Frontend: http://localhost:4200
- Database: localhost:5432

## Local Development Setup

### Backend Development

#### VS Code Setup
1. Install Extensions:
   - Extension Pack for Java
   - Spring Boot Extension Pack
   - GraphQL: Language Feature Support

2. Open Backend in VS Code:
```bash
code backend
```

3. Run Backend:
```bash
cd backend
mvn spring-boot:run
```

#### IntelliJ IDEA Setup
1. Open project in IntelliJ
2. Configure Java SDK: File > Project Structure > Project
3. Run: Right-click `RiskManagementApplication.java` > Run

### Frontend Development

#### VS Code Setup
1. Install Extensions:
   - Angular Language Service
   - Angular Schematics
   - Prettier - Code formatter

2. Open Frontend in VS Code:
```bash
code frontend
npm install
npm start
```

3. Frontend opens at http://localhost:4200

## Common Development Tasks

### Add a New Risk Property

1. **Update Database Schema** (`backend/src/main/resources/db/migration/V2__Add_new_column.sql`):
```sql
ALTER TABLE risks ADD COLUMN new_property VARCHAR(255);
```

2. **Update Risk Entity** (`backend/src/main/java/com/risk/model/Risk.java`):
```java
@Column(name = "new_property")
private String newProperty;
```

3. **Update GraphQL Schema** (`backend/src/main/resources/schema.graphql`):
```graphql
type Risk {
  ...
  newProperty: String
}
```

4. **Update Frontend Model** (`frontend/src/app/models/risk.model.ts`):
```typescript
export interface Risk {
  ...
  newProperty?: string;
}
```

### Create a New API Endpoint

1. **Add GraphQL Query/Mutation** in `schema.graphql`
2. **Create Service Method** in `backend/src/main/java/com/risk/service/`
3. **Add GraphQL Resolver** in `backend/src/main/java/com/risk/graphql/`
4. **Create Frontend Service** in `frontend/src/app/services/`
5. **Create GraphQL Query/Mutation** in `frontend/src/app/graphql/`
6. **Create Component** to use the service

### Run Database Migrations

```bash
# Flyway automatically runs on Spring Boot startup
# To manually run in Docker:
docker-compose down
docker-compose up

# To create new migration:
# 1. Create V2__description.sql in backend/src/main/resources/db/migration/
# 2. Restart the application
```

## Debugging

### Backend Debugging

**IntelliJ IDEA:**
1. Set breakpoint in code
2. Click Run > Debug 'RiskManagementApplication'
3. Use Debug panel to inspect variables

**VS Code:**
1. Install Extension: Debugger for Java
2. Set breakpoint
3. Click Debug icon or F5

### Frontend Debugging

**Chrome DevTools:**
1. Open http://localhost:4200
2. Press F12
3. Use Sources tab for breakpoints
4. Use Console for debugging

**VS Code DevTools:**
1. Install Debugger for Chrome extension
2. Create `.vscode/launch.json`:
```json
{
  "configurations": [
    {
      "name": "Chrome",
      "type": "chrome",
      "request": "launch",
      "url": "http://localhost:4200",
      "webRoot": "${workspaceFolder}/frontend/src",
      "sourceMapPathOverride": {
        "webpack:///src/*": "${webRoot}/*"
      }
    }
  ]
}
```

## Database Management

### Connect to Database

```bash
# Using psql
psql -h localhost -U risk_user -d risk_management_db

# Using Docker
docker exec -it risk-management-db psql -U risk_user -d risk_management_db
```

### View Database

```sql
-- List all tables
\dt

-- View risks table
SELECT * FROM risks;

-- View mitigations table
SELECT * FROM mitigations;

-- Count records
SELECT COUNT(*) FROM risks;
```

## Testing

### Backend Testing

```bash
cd backend

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=RiskServiceTest

# Run with coverage
mvn clean test jacoco:report
```

### Frontend Testing

```bash
cd frontend

# Run tests
npm test

# Run tests with coverage
npm run test -- --code-coverage

# Run specific test
npm test -- --include='**/risk.service.spec.ts'
```

## Building for Production

### Backend Build

```bash
cd backend
mvn clean package
```

Creates JAR file in `backend/target/`

### Frontend Build

```bash
cd frontend
npm run build
```

Creates optimized build in `frontend/dist/`

## Environment Variables

### Backend (`backend/src/main/resources/application.yml`)
- `SPRING_DATASOURCE_URL`: Database connection URL
- `SPRING_DATASOURCE_USERNAME`: Database username
- `SPRING_DATASOURCE_PASSWORD`: Database password
- `SPRING_PROFILES_ACTIVE`: Environment (dev, test, prod)

### Frontend (`frontend/angular.json`)
- Environment configuration in `frontend/src/environments/`

## Useful Commands

### Docker
```bash
# Start services
docker-compose up

# Start in background
docker-compose up -d

# Stop services
docker-compose down

# View logs
docker-compose logs -f backend

# Rebuild specific service
docker-compose up --build frontend
```

### Backend
```bash
# Clean and build
mvn clean package

# Skip tests
mvn package -DskipTests

# Run specific main class
mvn exec:java -Dexec.mainClass="com.risk.RiskManagementApplication"
```

### Frontend
```bash
# Install dependencies
npm install

# Start dev server
npm start

# Build production
npm run build

# Run linting
npm run lint

# Format code
npm run format
```

## Code Structure Best Practices

### Backend
- **Controllers**: REST endpoints
- **Services**: Business logic
- **Repositories**: Database access
- **Models**: Entity classes with JPA annotations
- **DTOs**: Data transfer objects for API responses
- **Config**: Spring configuration classes

### Frontend
- **Components**: Standalone Angular components
- **Services**: API and business logic
- **Models**: TypeScript interfaces
- **GraphQL**: Queries and mutations
- **Styles**: Component and global styles

## Troubleshooting

### Build Issues

**Backend won't compile:**
- Check Java version: `java -version`
- Clear Maven cache: `mvn clean`
- Rebuild: `mvn clean install`

**Frontend won't build:**
- Delete node_modules: `rm -rf frontend/node_modules`
- Clear npm cache: `npm cache clean --force`
- Reinstall: `npm install`

### Runtime Issues

**Backend crashes on startup:**
1. Check database connection
2. View logs: `docker logs risk-management-backend`
3. Ensure migrations are in `db/migration/` folder

**Frontend blank page:**
1. Check browser console (F12)
2. Verify backend is running
3. Check GraphQL URL in app.config.ts

**Port already in use:**
```bash
# Find process using port
lsof -i :8080  # Backend
lsof -i :4200  # Frontend

# Kill process
kill -9 <PID>
```

## Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Angular Documentation](https://angular.io/docs)
- [GraphQL Documentation](https://graphql.org/learn/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Docker Documentation](https://docs.docker.com/)

## Getting Help

1. Check README.md for project overview
2. Review inline code comments
3. Check git history for similar changes
4. Search GitHub issues
5. Ask in team chat/discussion forum
