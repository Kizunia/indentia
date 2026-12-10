# Deployment

Indentia is two stateless processes and a database.

| Part | Artifact | Run |
|---|---|---|
| Backend | `backend/Dockerfile` (Temurin 25, non-root, `HEALTHCHECK` on `/actuator/health`) | `java -jar /app/app.jar` |
| Frontend | `frontend/Dockerfile` (Next.js `standalone`, non-root) | `node server.js` on port 3000 |
| Database | PostgreSQL 17 | Flyway migrates it at backend start |

Local demo of all three: [Docker Compose, profile `app`](docker-compose.md).

## Production checklist
1. `SPRING_PROFILES_ACTIVE=prod`. Then: no demo seed, no dev session (`/api/dev/session` is 404), no compose integration, no stack traces or exception messages in responses. See [profiles](../configuration/profiles.md).
2. Provide `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET` (base64, at least 32 bytes) through the environment or a secret store. Never bake them into an image.
3. Frontend: `BACKEND_URL` (internal URL of the API), `SESSION_COOKIE_SECURE=true`, `INDENTIA_DEV_AUTO_LOGIN=false` (or unset). Serve over **HTTPS only**.
4. `CORS_ALLOWED_ORIGINS` is only needed if a browser calls the API directly; the frontend talks to it server-side.
5. Put the real login (users, passwords) in place of the demo accounts. Admin user management and login rate limiting are open [audit follow-ups](../../audits/2026-12-08-initial-backend-audit.md).

## CI
`.github/workflows/ci.yml` runs on pushes to `main` and `complete-product-implementation` and on pull requests:
- **backend:** Java 25, `./mvnw -B -Pquality verify` (tests with Testcontainers, ArchUnit, Spotless check; the quality gate is warn-only).
- **e2e:** builds the images, starts `docker compose --profile app`, runs the [Playwright suite](../testing/e2e.md) and uploads screenshots.
- **frontend:** Node 22, `npm ci`, lint, typecheck, test, build, `npm audit --omit=dev --audit-level=high`.

No deploy step: the product owner decides where and how to deploy.
