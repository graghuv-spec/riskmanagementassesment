# Risk Management Assessment System

A complete risk management solution built with **Java Spring Boot** (backend), **Angular** (frontend), and **PostgreSQL** (database) with **GraphQL** API.

## Project Architecture

```
risk-management-assessment/
├── backend/              # Spring Boot application
├── frontend/             # Angular application
├── database/             # Migration scripts
└── docker-compose.yml    # Local development orchestration
```

## Tech Stack

### Backend
- **Java 17** with Spring Boot 3.2
- **GraphQL** for API
- **Spring Data JPA** for database access
- **PostgreSQL** database
- **Flyway** for database migrations

### Frontend
- **Angular 18** framework
- **Apollo Client** for GraphQL
- **TypeScript** for type safety
- **Responsive CSS** for UI

### Database
- **PostgreSQL 15** with Docker

## Prerequisites

- Docker & Docker Compose (recommended for local development)
- Java 17+ (if running backend locally)
- Node.js 18+ (if running frontend locally)
- Maven 3.9+ (if building backend locally)

## Quick Start with Docker Compose

### 1. Clone the Repository
```bash
git clone <repository-url>
cd riskmanagementassesment
```

### 2. Build and Run with Docker Compose
```bash
docker-compose up --build
```

This command will:
- Start PostgreSQL on port 5432
- Build and start Spring Boot backend on port 8080
- Build and start Angular frontend on port 4200

### 3. Access the Application
- **Frontend**: http://localhost:4200
- **Backend API**: http://localhost:8080/api/graphql
- **Database**: localhost:5432

### 4. Stop the Application
```bash
docker-compose down
```

---

## Local Development (Without Docker)

### Backend Setup

#### 1. Navigate to Backend Directory
```bash
cd backend
```

#### 2. Configure Database
Update `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/risk_management_db
    username: risk_user
    password: risk_password
```

#### 3. Install Dependencies
```bash
mvn clean install
```

#### 4. Run the Backend
```bash
mvn spring-boot:run
```

Backend will start on http://localhost:8080/api/graphql

### Frontend Setup

#### 1. Navigate to Frontend Directory
```bash
cd frontend
```

#### 2. Install Dependencies
```bash
npm install
```

#### 3. Run the Development Server
```bash
npm start
```

Frontend will start on http://localhost:4200

---

## Database Setup

### Using Docker (Recommended)
```bash
docker run -d \
  -e POSTGRES_DB=risk_management_db \
  -e POSTGRES_USER=risk_user \
  -e POSTGRES_PASSWORD=risk_password \
  -p 5432:5432 \
  postgres:15-alpine
```

### Local PostgreSQL
1. Create database:
```sql
CREATE DATABASE risk_management_db;
CREATE USER risk_user WITH PASSWORD 'risk_password';
GRANT ALL PRIVILEGES ON DATABASE risk_management_db TO risk_user;
```

2. Run migrations automatically (Spring Boot will run Flyway migrations on startup)

---

## API Documentation

### GraphQL Endpoint
- URL: `http://localhost:8080/api/graphql`

### Available Queries

#### Get All Risks
```graphql
query {
  getAllRisks {
    id
    name
    level
    status
    probability
    impact
    riskScore
  }
}
```

#### Get Risk by ID
```graphql
query {
  getRiskById(id: "1") {
    id
    name
    description
    level
    status
    mitigations {
      id
      strategy
      status
    }
  }
}
```

#### Get High Risks
```graphql
query {
  getHighRisks(minScore: 15) {
    id
    name
    riskScore
  }
}
```

### Available Mutations

#### Create Risk
```graphql
mutation {
  createRisk(
    name: "Security Breach"
    description: "Potential data security risk"
    level: "HIGH"
    probability: 4
    impact: 5
    createdBy: "admin"
  ) {
    id
    name
    riskScore
  }
}
```

#### Update Risk
```graphql
mutation {
  updateRisk(
    id: "1"
    name: "Updated Risk"
    level: "MEDIUM"
    status: "IN_PROGRESS"
    probability: 3
    impact: 4
    lastModifiedBy: "admin"
  ) {
    id
    name
    status
  }
}
```

#### Create Mitigation
```graphql
mutation {
  createMitigation(
    riskId: "1"
    strategy: "Implement encryption"
    description: "Use AES-256 encryption"
    owner: "security-team"
    dueDate: "2026-04-08T00:00:00"
  ) {
    id
    strategy
    status
  }
}
```

---

## Project Structure

### Backend (`backend/src/main/java/com/risk/`)
```
├── controller/       # REST/GraphQL endpoints
├── service/         # Business logic
├── repository/      # Data access (JPA)
├── model/          # Entity classes
├── dto/            # Data transfer objects
├── graphql/        # GraphQL resolvers
└── config/         # Spring configuration
```

### Frontend (`frontend/src/app/`)
```
├── components/
│   ├── dashboard/   # Dashboard component
│   ├── risk/       # Risk management components
│   └── shared/     # Shared components
├── services/       # API services
├── models/         # TypeScript interfaces
├── graphql/
│   ├── queries/    # GraphQL queries
│   └── mutations/  # GraphQL mutations
└── styles/         # Global styles
```

---

## Database Schema

### Risks Table
- `id` (PRIMARY KEY)
- `name` (VARCHAR)
- `description` (VARCHAR)
- `level` (ENUM: LOW, MEDIUM, HIGH, CRITICAL)
- `status` (ENUM: OPEN, IN_PROGRESS, MITIGATED, CLOSED)
- `probability` (INT 1-5)
- `impact` (INT 1-5)
- `risk_score` (INT: probability × impact)
- Timestamps and audit fields

### Mitigations Table
- `id` (PRIMARY KEY)
- `risk_id` (FOREIGN KEY)
- `strategy` (VARCHAR)
- `description` (VARCHAR)
- `status` (ENUM: PLANNED, IN_PROGRESS, COMPLETED, ON_HOLD)
- `owner` (VARCHAR)
- `due_date` (TIMESTAMP)
- Timestamps

---

## Testing

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Tests
```bash
cd frontend
npm test
```

---

## Troubleshooting

### Port Already in Use
Change ports in `docker-compose.yml`:
```yaml
frontend:
  ports:
    - "4201:4200"  # Change frontend port
backend:
  ports:
    - "8081:8080"  # Change backend port
```

### Database Connection Error
Verify PostgreSQL is running:
```bash
docker ps | grep postgres
```

### GraphQL Not Accessible
Check backend logs:
```bash
docker logs risk-management-backend
```

### Frontend Cannot Connect to Backend
Update the GraphQL URL in `frontend/src/app/app.config.ts`:
```typescript
uri: 'http://localhost:8080/api/graphql'
```

---

## Next Steps

1. **Add Authentication**: Implement JWT or OAuth2
2. **Add Testing**: Unit and integration tests
3. **Add Validation**: Input validation and error handling
4. **Deployment**: Configure for cloud deployment (AWS, Azure, DigitalOcean)
5. **UI Enhancements**: Add Material Design components
6. **Reporting**: Add risk reports and analytics

---

## Contributing

1. Create a feature branch
2. Make your changes
3. Commit with clear messages
4. Push and create a pull request

---

## License

MIT License

---

## Support

For issues and questions, please open a GitHub issue.
