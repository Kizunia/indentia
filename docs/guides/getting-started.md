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

## 2. Start the database
```bash
docker compose up -d
```
Adminer runs at http://localhost:8081. Use server `mysql`, user `indentia_app`, database `indentia`.

## 3. Run the backend
```bash
cd backend
./mvnw spring-boot:run
```
Flyway applies the migrations. With `APP_SEED_ENABLED=true`, the demo users are created.

If port 8080 is busy, set `SERVER_PORT=8090` in `.env`.

## 4. Try it
| Email | Password | Role |
|---|---|---|
| admin@ex.com | Admin@1234 | ADMIN |
| user1@ex.com | User1@1234 | USER |
| approver@ex.com | Approver@1234 | APPROVER |
| store@ex.com | Store@1234 | STORE_KEEPER |

See the [Auth API](../technical/api/auth.md) for curl examples.

## 5. Run the tests
```bash
cd backend && ./mvnw test   # needs Docker
```
