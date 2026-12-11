# 0006. dev/prod profiles, YAML config, Docker Compose integration
- Status: Accepted
- Date: 2026-12-08

## Context
Running locally needed manual steps (start compose, then the app). Demo seeding was controlled by a single flag that could be switched on in production by mistake.

## Decision
- Configuration moves from `.properties` to YAML: `application.yml`, `application-dev.yml`, `application-prod.yml`, `application-test.yml`.
- `dev` is the default profile. It uses `spring-boot-docker-compose` to start PostgreSQL from `compose.yaml` (start-only lifecycle) and DevTools for automatic restart. Both are optional dependencies that are excluded from the jar.
- `prod` requires explicit connection variables and disables seeding.
- `DemoUserSeeder` is also limited to `@Profile({"dev","test"})`.

## Consequences
- A single `./mvnw spring-boot:run` is enough locally.
- In production, `SPRING_PROFILES_ACTIVE=prod` must be set. Without it, the app falls back to `dev`. This must be covered when the backend is added to compose or deployment.
