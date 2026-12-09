# Profiles

| Concern | `dev` (default) | `dev,local` | `prod` | `test` |
|---|---|---|---|---|
| How it's activated | No profile set | `SPRING_PROFILES_ACTIVE=dev,local` | `SPRING_PROFILES_ACTIVE=prod` | `@ActiveProfiles("test")` |
| Database | Started from `../compose.yaml` (PostgreSQL 17) | Connects to local PostgreSQL (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` required (no defaults) | Testcontainers PostgreSQL 17 |
| Demo users | Seeded (`APP_SEED_ENABLED`, default `true`) | Seeded (`APP_SEED_ENABLED`, default `true`) | **Never.** The seeder is `@Profile({"dev","test"})`. | Only when a test sets `app.seed.enabled=true` |
| DevTools restart | Yes | Yes | Not in the jar | No |
| Logging | `com.indentia` at DEBUG | `com.indentia` at DEBUG | INFO | INFO |
| Error details | Spring defaults | Spring defaults | No stack trace or message in responses | Spring defaults |
| Swagger UI | On | On | On | On |

## Docker Compose integration (dev)
- `spring-boot-docker-compose` runs `docker compose up` on `../compose.yaml` when the app starts, waits for PostgreSQL to be healthy, then builds the datasource from the container. Compose reads `POSTGRES_PASSWORD` from the repo-root `.env`.
- `lifecycle-management: start-only`: the DB **keeps running** after the app stops. Stop it with `docker compose stop`.
- Run the app from `backend/`, since the compose path is relative.
- To run against a local PostgreSQL server without Docker, activate `dev,local` (`application-local.yml` sets `spring.docker.compose.enabled: false`) or set `SPRING_DOCKER_COMPOSE_ENABLED=false` in `.env`.
- **DevTools** and **Docker Compose support** are `optional` dependencies. They are **not packaged** into the jar.

Decision record: [ADR 0006](../adr/0006-dev-prod-profiles.md).
