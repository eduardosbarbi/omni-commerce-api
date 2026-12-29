# Omni Commerce API

Omni Commerce API is a REST backend for a service-booking marketplace. It lets clients discover professionals' services and book appointments while preserving the quoted price, enforcing appointment lifecycle rules, and recording an audit trail.

## Technology Stack

- Java 21 and Spring Boot 4
- PostgreSQL with Spring Data JPA for users, services, and appointments
- Redis for caching active services
- MongoDB for appointment audit logs
- Spring Security with stateless JWT authentication and BCrypt password hashing
- Docker Compose for local PostgreSQL, Redis, and MongoDB services
- OpenAPI 3 and Swagger UI for interactive API documentation

## Architecture

The application uses a layered structure:

- **Controllers** expose REST endpoints and validate request DTOs.
- **Services** implement booking, authentication, lifecycle, and audit rules.
- **Repositories** persist relational data in PostgreSQL and audit documents in MongoDB.
- **Entities and DTOs** separate persistence models from API request and response contracts.
- **Security and infrastructure configuration** handle JWT authentication, Redis caching, and OpenAPI.

## Business Rules and Features

- Appointment prices are copied from the selected service in the database; clients cannot set the booking price.
- A professional cannot have two non-cancelled appointments at the same scheduled time.
- Appointments start as `PENDING`. They can be confirmed, cancelled while pending or confirmed, and completed only after confirmation. Invalid transitions return a conflict response.
- Active services are cached in Redis for 10 minutes. Creating a service invalidates the active-service cache.
- Appointment creation and status changes produce audit events stored in MongoDB.
- Registration and login are public. Passwords are hashed with BCrypt; protected routes require a bearer JWT.

## API Overview

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Register a client account |
| `POST` | `/api/auth/login` | Authenticate and receive a JWT |
| `POST` | `/api/services` | Create a service |
| `GET` | `/api/services?professionalId={uuid}` | List active services for a professional |
| `GET` | `/api/services/{id}` | Get a service |
| `POST` | `/api/appointments` | Book an appointment |
| `GET` | `/api/appointments/client/{clientId}` | List a client's appointments |
| `GET` | `/api/appointments/professional/{professionalId}` | List a professional's appointments |
| `PATCH` | `/api/appointments/{id}/confirm` | Confirm an appointment |
| `PATCH` | `/api/appointments/{id}/cancel` | Cancel an appointment |
| `PATCH` | `/api/appointments/{id}/complete` | Complete an appointment |
| `GET` | `/api/audit-logs/{entityId}` | Get audit events for an entity |

All endpoints other than registration, login, and the API documentation require authentication.

## Environment Variables

Copy `.env.example` to `.env` for local development. The sample values are placeholders for local use only; replace them with private values as needed. Never commit `.env` or production credentials.

| Variable | Required | Description |
| --- | --- | --- |
| `POSTGRES_USER` | Yes | PostgreSQL application username |
| `POSTGRES_PASSWORD` | Yes | PostgreSQL application password |
| `POSTGRES_HOST` | No | PostgreSQL hostname; defaults to `localhost` |
| `POSTGRES_PORT` | No | PostgreSQL port; defaults to `5433` |
| `POSTGRES_DB` | No | PostgreSQL database; defaults to `ecommerce_booking_db` |
| `MONGO_USER` | Yes | MongoDB root username used by Docker Compose |
| `MONGO_PASSWORD` | Yes | MongoDB root password used by Docker Compose |
| `MONGO_URI` | No | Full MongoDB connection URI; overrides the individual MongoDB settings |
| `MONGO_HOST` | No | MongoDB host; defaults to `[::1]` for local access to the Compose container on this Windows setup |
| `MONGO_PORT` | No | MongoDB port; defaults to `27017` |
| `MONGO_DB` | No | Audit database name; defaults to `omni_commerce_audit` |
| `MONGO_AUTH_SOURCE` | No | MongoDB authentication database; defaults to `admin` |
| `REDIS_HOST` | No | Redis host; defaults to `localhost` |
| `REDIS_PORT` | No | Redis port; defaults to `6379` |
| `JWT_SECRET` | Yes | JWT signing key; use a private random value of at least 32 bytes |
| `JWT_EXPIRATION_MS` | No | JWT lifetime in milliseconds; defaults to `3600000` |
| `SERVER_PORT` | No | HTTP port; defaults to `8080` |
| `CORS_ALLOWED_ORIGINS` | No | Comma-separated browser origins; defaults to the Vite localhost origins |

The PostgreSQL database name is `ecommerce_booking_db`. MongoDB's root user is initialized when its data volume is first created; for an existing volume, the configured credentials must match the credentials already stored in that database.

## Run Locally

Prerequisites: Java 21, Docker Desktop with Docker Compose, and PowerShell on Windows.

1. Create the local environment file:

   ```powershell
   Copy-Item .env.example .env
   ```

   Replace the sample passwords and JWT signing key with local values if desired.

2. Start PostgreSQL, MongoDB, and Redis:

   ```powershell
   docker compose up -d
   ```

3. Start the API:

   ```powershell
   .\mvnw spring-boot:run
   ```

4. Run the test suite:

   ```powershell
   .\mvnw test
   ```

## Docker and CI

Build and run the API image alongside the local services from Docker Compose:

```powershell
docker build -t omni-commerce-api .
docker run --rm --name omni-commerce-api -p 8080:8080 --env-file .env `
  -e POSTGRES_HOST=host.docker.internal -e MONGO_HOST=host.docker.internal `
  -e REDIS_HOST=host.docker.internal -e SERVER_PORT=8080 omni-commerce-api
```

Set `SERVER_PORT` to change the API's listening port and publish the matching host/container port. GitHub Actions runs `./mvnw test` on pushes and pull requests targeting `main`, with PostgreSQL, Redis, and MongoDB service containers.

## API Documentation

Swagger UI is available at [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html). The OpenAPI JSON document is available at `/v3/api-docs`.

Use **Authorize** in Swagger UI to supply a JWT. Obtain a token from `/api/auth/register` or `/api/auth/login`, then paste the token into the bearer authentication dialog.

## Frontend

The React + TypeScript client lives in `frontend/`. Copy `frontend/.env.example` to `frontend/.env`, then run `npm ci` and `npm run dev` from that directory. `VITE_API_URL` defaults to `http://localhost:8080`; the API allows the default Vite origins through `CORS_ALLOWED_ORIGINS`. Run isolated component tests with `npm test`, create a production bundle with `npm run build`, or run the intercepted Cypress booking flow with `npm run cy:run`.
