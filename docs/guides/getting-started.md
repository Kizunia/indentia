# Getting started

## Prerequisites
- JDK 25
- Docker (with Compose)
- Optional: `jq` for the curl examples

## 1. Configure
```bash
cp .env.example .env
# Set MYSQL_ROOT_PASSWORD and MYSQL_PASSWORD.
# Set JWT_SECRET to the output of: openssl rand -base64 48
```

## 2. Run the backend (starts the database too)
```bash
cd backend
./mvnw spring-boot:run
```
The default `dev` profile does this in order:
1. Runs `docker compose up` for MySQL and Adminer, and waits until MySQL is healthy.
2. Applies the Flyway migrations.
3. Seeds the demo users.

DevTools restarts the app automatically when you recompile. The database keeps running afterwards; stop it with `docker compose stop`.

Adminer is at http://localhost:8081 (server `mysql`, user `indentia_app`, database `indentia`). To start only the database, run `docker compose up -d`.

## 3. Explore the API
Swagger UI is at http://localhost:8080/swagger-ui.html. See [OpenAPI](../technical/api/openapi.md) for how to authorize.

If port 8080 is busy, set `SERVER_PORT=8090` in `.env`.

## 4. Demo accounts
| Email | Password | Role |
|---|---|---|
| admin@ex.com | Admin@1234 | ADMIN |
| user1@ex.com | User1@1234 | USER |
| approver@ex.com | Approver@1234 | APPROVER |
| store@ex.com | Store@1234 | STORE_KEEPER |

See the [Auth API](../technical/api/auth.md) for curl examples.

## 5. Run the tests
```bash
cd backend
./mvnw test              # needs Docker (Testcontainers)
./mvnw -Pquality verify  # + architecture rules + formatting check
```
Before committing, run `./mvnw spotless:apply`. See [code style](code-style.md).
