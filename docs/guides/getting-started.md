# Getting started

## Prerequisites
- JDK 25
- Either Docker (with Compose) **or** a locally installed PostgreSQL 17+ server
- Optional: `jq` for the curl examples

## 1. Configure
```bash
cp .env.example .env
# Set POSTGRES_PASSWORD (and DB_URL / DB_USERNAME / DB_PASSWORD if using local PostgreSQL).
# Set JWT_SECRET to the output of: openssl rand -base64 48
```

## 2. Run the backend

### Option A — Docker Compose workflow (team default)
```bash
cd backend
./mvnw spring-boot:run
```
The default `dev` profile (`spring.docker.compose.enabled: true`):
1. Runs `docker compose up` for PostgreSQL (`postgres:17`) and Adminer, and waits until PostgreSQL is healthy.
2. Applies the Flyway migrations (`V1` to `V4`).
3. Seeds reference data (departments, indent types, items, stock), the six demo users and 18 sample Indents. Seeding is idempotent.

DevTools restarts the app automatically when you recompile. The database keeps running afterwards; stop it with `docker compose stop`.

Adminer is at http://localhost:8081 (server `postgres`, user `indentia_app`, database `indentia`). To start only the database, run `docker compose up -d`.

### Option B — Local PostgreSQL workflow (without Docker)
If you run PostgreSQL locally (e.g., on `localhost:5432` with database `indentia` and pgAdmin), activate the `local` profile alongside `dev`:
```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev,local
```
Alternatively, set `SPRING_PROFILES_ACTIVE=dev,local` or `SPRING_DOCKER_COMPOSE_ENABLED=false` in your local `.env`.

## 3. Run the frontend
With the backend running:
```bash
cd frontend
cp .env.example .env.local
npm ci
npm run dev        # http://localhost:3000
```
Sign in at `/login` with a demo account (section 5). Two dev-only helpers are **off by default**: `INDENTIA_DEV_SWITCHER=true` shows the **Signed in as (dev)** role switcher, and `INDENTIA_DEV_AUTO_LOGIN=true` signs you in automatically as Dev Admin. Both need the backend `dev` profile and are ignored in production. Details: [frontend README](../../frontend/README.md).

### Or run everything in containers
```bash
docker compose --profile app up --build   # PostgreSQL, backend, frontend; then open http://localhost:3000
```
Sign in at `/login` with a demo account (section 5). See [Docker Compose](../technical/infrastructure/docker-compose.md).

## 4. Explore the API
Swagger UI is at http://localhost:8080/swagger-ui.html. See [OpenAPI](../technical/api/openapi.md) for how to authorize.

If port 8080 is busy, set `SERVER_PORT=8090` in `.env`.

## 5. Demo accounts
| Email | Password | Role | Dept |
|---|---|---|---|
| amit.patil@ex.com | Emp1@1234 | DEPARTMENT_EMPLOYEE | Production |
| neha.kulkarni@ex.com | Emp2@1234 | DEPARTMENT_EMPLOYEE | Maintenance |
| sneha.joshi@ex.com | Head1@1234 | DEPARTMENT_HEAD | Production |
| soham.kale@ex.com | Purchase@1234 | PURCHASE_EMPLOYEE | – |
| vikram.rane@ex.com | Store@1234 | STORE_EMPLOYEE | – |
| rohit.deshmukh@ex.com | Admin@1234 | ADMIN | – |

In dev/test you can also get a token without a password through `/api/dev/session`.

See the [Auth API](../technical/api/auth.md) for curl examples.

## 5. Run the tests
```bash
cd backend
./mvnw test              # full suite (integration tests require Docker / Testcontainers)
./mvnw -Pquality verify  # + architecture rules + formatting check
```
Before committing, run `./mvnw spotless:apply`. See [code style](code-style.md).
