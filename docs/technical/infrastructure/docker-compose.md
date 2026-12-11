# Docker Compose

File: [`compose.yaml`](../../../compose.yaml) (project name `indentia`).

| Service | Image | Port | Profile | Notes |
|---|---|---|---|---|
| `postgres` | `postgres:17` | 5432 → 5432 | always | Healthcheck with `pg_isready`. Volume `indentia_postgres_data`. |
| `adminer` | `adminer:latest` | 8081 → 8080 | always | Starts after PostgreSQL is healthy (`ADMINER_DEFAULT_SERVER=postgres`) |
| `backend` | built from `backend/Dockerfile` | 8080 → 8080 | `app` | Waits for `postgres` healthy; health check on `/actuator/health` |
| `frontend` | built from `frontend/Dockerfile` | 3000 → 3000 | `app` | Waits for `backend` healthy; reaches it at `http://backend:8080` |

In the `dev` profile the backend starts the always-on services itself. Local PostgreSQL users can disable this by activating `dev,local`. See [profiles](../configuration/profiles.md#docker-compose-integration-dev).

## Commands
```bash
docker compose up -d             # database and Adminer only
docker compose ps                # status
docker compose logs -f postgres  # logs
docker compose down              # stop (keep data)
docker compose down -v           # stop and DELETE data
```

## The whole stack: profile `app`
```bash
docker compose --profile app up --build
```
Open http://localhost:3000 and sign in with a [demo account](../../guides/getting-started.md#5-demo-accounts). `POSTGRES_PASSWORD` and `JWT_SECRET` come from the root `.env` and compose refuses to start without them.

Details of the `app` services:
- The backend runs the **`dev` profile** with `SPRING_DOCKER_COMPOSE_ENABLED=false` (compose already started PostgreSQL), so the demo users and 21 sample indents are seeded and the dev switcher works. This is a demo stack, not a production deployment: see [deployment](deployment.md).
- The frontend is a Next.js `standalone` build run as a non-root user with `NODE_ENV=production`. `INDENTIA_DEV_AUTO_LOGIN` is `false` (the production build refuses `true`), so you sign in at `/login`. Use `SESSION_COOKIE_SECURE=false` while serving plain HTTP on localhost.

## Building behind a TLS-intercepting proxy
`docker build` runs Maven and npm inside the image. A proxy that re-signs HTTPS (some corporate or sandbox networks) makes these fail with `PKIX path building failed` or an npm certificate error. This is a network limit, not an image bug: build on a normal network, or pass the proxy's CA into the build.
