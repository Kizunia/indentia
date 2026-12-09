# Docker Compose

File: [`compose.yaml`](../../../compose.yaml) (project name `indentia`).

| Service | Image | Port | Notes |
|---|---|---|---|
| `postgres` | `postgres:17` | 5432 → 5432 | Healthcheck with `pg_isready`. Volume `indentia_postgres_data`. |
| `adminer` | `adminer:latest` | 8081 → 8080 | Starts after PostgreSQL is healthy (`ADMINER_DEFAULT_SERVER=postgres`) |
| `backend` | – | – | Planned |
| `frontend` | – | – | Planned |

In the `dev` profile the backend starts these services itself. Local PostgreSQL users can disable this by activating `dev,local`. See [profiles](../configuration/profiles.md#docker-compose-integration-dev).

## Commands
```bash
docker compose up -d             # start
docker compose ps                # status
docker compose logs -f postgres  # logs
docker compose down              # stop (keep data)
docker compose down -v           # stop and DELETE data
```
