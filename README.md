# Banking Core Platform

Microservices-based banking platform built for production-grade reliability.

## Architecture

```
                     ┌─────────────┐
                     │   React.js  │  (Vite + Redux + React Query)
                     │  Frontend   │
                     └──────┬──────┘
                            │ REST / JWT
                     ┌──────▼──────┐
                     │  Spring Boot│  (JWT Auth, CQRS, Pessimistic Locking)
                     │   Backend   │
                     └──┬───┬───┬──┘
                        │   │   │
              ┌─────────┘   │   └────────────┐
              ▼             ▼                ▼
        ┌──────────┐ ┌──────────┐    ┌──────────────┐
        │PostgreSQL│ │  Redis   │    │    Kafka     │
        │(Primary) │ │ (Cache)  │    │(Event Bus)   │
        └──────────┘ └──────────┘    └──────┬───────┘
                                            │
                               ┌────────────▼──────────────┐
                               │  Notification Consumer     │
                               │  Fraud Alert Consumer      │
                               └───────────────────────────┘
```

## Tech Stack

| Layer       | Technology                        |
|-------------|-----------------------------------|
| Frontend    | React 18, TypeScript, Redux Toolkit, React Query, Tailwind |
| Backend     | Spring Boot 3.2, Java 17          |
| Database    | PostgreSQL 16 + Flyway migrations |
| Cache       | Redis 7                           |
| Messaging   | Apache Kafka                      |
| Auth        | JWT (access + refresh tokens)     |
| Container   | Docker + Kubernetes               |
| Docs        | OpenAPI 3 / Swagger UI            |

## Key Engineering Decisions

| Concern | Solution |
|---|---|
| Concurrent transfers | Pessimistic locking with deadlock-safe ordering |
| Duplicate transfers | Idempotency key deduplication |
| Race conditions | Optimistic locking (`@Version`) on accounts |
| Fraud detection | Real-time rule engine (velocity, daily limit, single-tx) |
| Event reliability | Kafka with `acks=all`, retry policy |
| Query performance | Redis cache (accounts 5min TTL, transactions 2min TTL) |
| Audit trail | Async audit logging for all state changes |
| Horizontal scale | Stateless backend, HPA (3–10 pods) |

## Getting Started

### Local dev with Docker Compose

```bash
docker compose up -d
```

Services:
- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- PostgreSQL: localhost:5432
- Redis: localhost:6379
- Kafka: localhost:9092

### Default credentials
- Email: `admin@bank.com`
- Password: `Admin@123`

### Frontend dev

```bash
cd frontend
npm install
npm run dev
```

### Backend dev

```bash
cd backend
./mvnw spring-boot:run
```

### Run tests

```bash
# Backend
cd backend && ./mvnw test

# Frontend
cd frontend && npm test
```

## API Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | /api/v1/auth/register | Public | Register customer |
| POST | /api/v1/auth/login | Public | Login → JWT |
| GET | /api/v1/accounts | Customer | List my accounts |
| POST | /api/v1/accounts | Customer | Open account |
| GET | /api/v1/accounts/{num} | Customer | Account details |
| PUT | /api/v1/accounts/{id}/suspend | Manager+ | Suspend account |
| POST | /api/v1/transactions/transfer | Customer | Fund transfer |
| GET | /api/v1/transactions/account/{id} | Customer | Tx history |
| GET | /api/v1/audit/user/{id} | Manager+ | Audit trail |

## Deploy to Kubernetes

```bash
# Build images
docker build -t banking-core-backend:1.0.0 ./backend
docker build -t banking-core-frontend:1.0.0 ./frontend

# Apply manifests
kubectl apply -f infra/k8s/
```

## Resume Points

- Designed microservices banking platform with event-driven architecture using Kafka for reliable async transaction processing and notification delivery
- Implemented idempotent fund transfers with pessimistic locking and deadlock-safe account ordering to prevent race conditions under concurrent load
- Built real-time fraud detection engine evaluating velocity, daily limits, and single-transaction thresholds with Kafka-based compliance alerts
- Integrated Redis cache layer (TTL-based eviction) reducing DB query load for account and transaction reads
- Containerized with Docker; Kubernetes deployments with HPA (3–10 pods), rolling updates, health probes, and zero-downtime deploys
- Secured with JWT (access + refresh), RBAC via Spring Security `@PreAuthorize`, and Flyway-managed schema migrations
