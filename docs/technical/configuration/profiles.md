# Profiles

| Concern | `dev` (default) | `prod` | `test` |
|---|---|---|---|
| How it's activated | No profile set | `SPRING_PROFILES_ACTIVE=prod` | `@ActiveProfiles("test")` |
| Database | Started from `../compose.yaml` and wired automatically | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` required (no defaults) | Testcontainers MySQL 8.4 |
| Demo users | Seeded (`APP_SEED_ENABLED`, default `true`) | **Never.** The seeder is `@Profile({"dev","test"})`. | Only when a test sets `app.seed.enabled=true` |
| DevTools restart | Yes | Not in the jar | No |
| Logging | `com.indentia` at DEBUG | INFO | INFO |
| Error details | Spring defaults | No stack trace or message in responses | Spring defaults |
| Swagger UI | On | On | On |

## Docker Compose integration (dev)
- `spring-boot-docker-compose` runs `docker compose up` on `../compose.yaml` when the app starts, waits for MySQL to be healthy, then builds the datasource from the container. Compose reads the passwords from the repo-root `.env`.
- `lifecycle-management: start-only`: the DB **keeps running** after the app stops. Stop it with `docker compose stop`.
- Run the app from `backend/`, since the compose path is relative.
- **DevTools** and **Docker Compose support** are `optional` dependencies. They are **not packaged** into the jar.

Decision record: [ADR 0006](../adr/0006-dev-prod-profiles.md).
