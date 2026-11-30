# user-api

Simple **User CRUD** REST API built with Spring Boot 3, JPA, validation, and OpenAPI.

Repository: [Erwinya/user-api](https://github.com/Erwinya/user-api)

## Features

- Create, list, get, update, and delete users
- Optional case-insensitive `name` / `email` list filters
- Paginated user listing with stable ID ordering
- Email uniqueness checks
- Trim + lowercase normalization before validation
- Request validation and centralized error responses
- Versioned database schema managed by Flyway
- Actuator health endpoint
- H2 by default for local runs; PostgreSQL via Docker Compose
- Swagger UI

## API

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/v1/users` | Create user |
| `GET` | `/api/v1/users` | List users (`?page=0&size=20`, with optional `name` / `email`) |
| `GET` | `/api/v1/users/{id}` | Get user (`id` must be positive) |
| `PUT` | `/api/v1/users/{id}` | Update user |
| `DELETE` | `/api/v1/users/{id}` | Delete user |
| `GET` | `/actuator/health` | Health probe |

Validation: name 2–80 chars, email max 120, filter params max 80/120. Error body includes `status`, `error`, and `message`.

List pages use zero-based `page` values. `size` must be between 1 and 100. The response contains `content`, `page`, `size`, `totalElements`, and `totalPages`.

Swagger UI: http://localhost:8080/swagger-ui.html

## CORS / frontend

Local browser requests are allowed from the companion [user-console](https://github.com/Erwinya/user-console) Vite app at `http://localhost:5173` or `http://127.0.0.1:5173`.

## Requirements

- Java 17+
- Maven 3.9+ (or use `./mvnw`)
- GitHub Actions CI runs `./mvnw test` on push

## Run locally (H2)

```powershell
.\mvnw.cmd spring-boot:run
```

```bash
./mvnw spring-boot:run
```

## Example

```bash
curl -s http://localhost:8080/actuator/health
```

```bash
curl -s -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d "{\"name\":\"Haluk Kilincer\",\"email\":\"haluk@example.com\"}"
```

```bash
curl -s "http://localhost:8080/api/v1/users?page=0&size=10&name=haluk"
```

For scripts, prefer `curl -sf` so a non-healthy response fails with a non-zero exit code.

## Docker (PostgreSQL)

```bash
docker compose up --build
```

Published host ports:

| Service | Host port |
|---------|-----------|
| API | 8080 |
| Postgres | 5436 |

Hybrid run (API on host, DB in Compose):

```powershell
docker compose up db -d
$env:SPRING_PROFILES_ACTIVE="docker"
$env:DB_URL="jdbc:postgresql://localhost:5436/user_api"
$env:DB_USERNAME="userapi"
$env:DB_PASSWORD="userapi"
.\mvnw.cmd spring-boot:run
```

## Tests

Flyway applies `src/main/resources/db/migration/V1__create_users.sql` to both local H2 and Docker PostgreSQL databases. Hibernate uses `ddl-auto: validate`, so entity/schema drift fails at startup instead of changing the schema automatically.

```powershell
.\mvnw.cmd test
.\mvnw.cmd -Dtest=UserFilterIntegrationTest,UserValidationIntegrationTest test
```

The H2 suite verifies pagination, filtering, migration history, schema validation, and the database email uniqueness constraint. GitHub Actions runs `./mvnw -B verify` without requiring Docker or Testcontainers.

## License

MIT
