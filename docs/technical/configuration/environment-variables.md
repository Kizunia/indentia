# Environment variables

Defined in the repo-root `.env` (git-ignored). Copy [`.env.example`](../../../.env.example) to start. The backend loads `../.env` automatically when run from `backend/`; real environment variables take precedence.

| Variable | Used by | Required | Default | Notes |
|---|---|---|---|---|
| `MYSQL_ROOT_PASSWORD` | compose | yes | – | MySQL root password |
| `MYSQL_PASSWORD` | compose, backend | yes | – | Password for `indentia_app` |
| `DB_URL` | backend | no | `jdbc:mysql://localhost:3307/indentia` | |
| `DB_USERNAME` | backend | no | `indentia_app` | |
| `DB_PASSWORD` | backend | no | `MYSQL_PASSWORD` | Override when the DB is not the compose one |
| `SERVER_PORT` | backend | no | `8080` | |
| `JWT_SECRET` | backend | **yes** | – | Base64, at least 32 bytes. `openssl rand -base64 48` |
| `JWT_EXPIRY_MINUTES` | backend | no | `60` | |
| `CORS_ALLOWED_ORIGINS` | backend | no | `http://localhost:3000` | Comma-separated |
| `APP_SEED_ENABLED` | backend | no | `false` | `true` only for local or demo |
