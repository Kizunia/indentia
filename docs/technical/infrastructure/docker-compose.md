# Docker Compose

File: [`compose.yaml`](../../../compose.yaml) (project name `indentia`).

| Service | Image | Port | Notes |
|---|---|---|---|
| `mysql` | `mysql:8.4` | 3307 → 3306 | Healthcheck with `mysqladmin ping`. Volume `indentia_mysql_data`. |
| `adminer` | `adminer:latest` | 8081 → 8080 | Starts after MySQL is healthy |
| `backend` | – | – | Planned |
| `frontend` | – | – | Planned |

In the `dev` profile the backend starts these services itself. See [profiles](../configuration/profiles.md#docker-compose-integration-dev).

## Commands
```bash
docker compose up -d          # start
docker compose ps             # status
docker compose logs -f mysql  # logs
docker compose down           # stop (keep data)
docker compose down -v        # stop and DELETE data
```

The old `kibootia_mysql_data` volume from before the rename is no longer used. Remove it with `docker volume rm kibootia_mysql_data` if it exists.
