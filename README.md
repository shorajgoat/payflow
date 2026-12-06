# PayFlow

PayFlow is a Java 17 and Spring Boot wallet and transfer backend.

## Implemented features

- Registration and login with BCrypt password hashing
- JWT access and refresh tokens
- Responsive browser application served by Spring Boot at `/`
- User wallet balances
- Deposits and withdrawals
- Transfers between users
- Paginated transaction history with transaction detail inspection
- Idempotency keys for transfer retries
- Optimistic concurrency and transaction rollbacks
- PostgreSQL, Flyway, Redis cache, and optional Kafka notifications
- SockJS/STOMP real-time notifications
- Swagger/OpenAPI and actuator health endpoint

The browser application uses the same origin as the API, so it works both on a local
Spring Boot run and behind a single-origin deployment. It includes account registration
and login, wallet operations, transfers, transaction history, and notification status.
Transaction summary amounts are explicitly scoped to the currently selected history page.
Real-time notifications require the SockJS endpoint and use the short-lived access token
for the existing authenticated handshake.

## Architecture

```text
Client -> Security/JWT -> Controller -> Service -> Transaction Executor -> PostgreSQL
                                      |
                         Redis cache / Kafka event
```

## Requirements

- Java 17
- Maven
- PostgreSQL
- Redis
- Kafka (optional for notifications)
- Docker Compose (recommended)

## Configuration

Copy `.env.example` and set:

- `DATABASE_URL`
- `DATABASE_USERNAME`
- `DATABASE_PASSWORD`
- `JWT_SECRET`
- `REDIS_HOST`
- `REDIS_PORT`
- `KAFKA_BOOTSTRAP_SERVERS`

No production secret defaults are committed.

## Run locally

```bash
mvnw.cmd spring-boot:run
```

Swagger: `http://localhost:8080/swagger-ui.html`

Health: `http://localhost:8080/actuator/health`

Web application: `http://localhost:8080/`

## Run infrastructure

```bash
DATABASE_PASSWORD=choose-a-database-password JWT_SECRET=choose-a-long-random-secret docker compose up --build
```

Docker Compose starts PostgreSQL, Redis and Kafka. PostgreSQL is internal to the Compose network.
Redis is used as a best-effort wallet-balance cache and PostgreSQL remains authoritative.
Kafka receives `payment-completed-events`; Kafka notification delivery requires the Kafka service to be reachable.

## Testing

```bash
mvnw.cmd clean verify
```

The Maven suite includes authentication, transfer, wallet, and application-context tests. Testcontainers integration tests run when Docker is available.

## API areas

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `GET /api/wallet`
- `POST /api/wallet/deposit`
- `POST /api/wallet/withdraw`
- `POST /api/transfers`
- `GET /api/transactions`
