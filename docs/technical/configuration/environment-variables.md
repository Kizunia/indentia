# Environment variables

Defined in the repo-root `.env` (git-ignored). Copy [`.env.example`](../../../.env.example) to start. The backend loads `../.env` automatically when run from `backend/`; real environment variables take precedence.

| Variable | Used by | Required | Default | Notes |
|---|---|---|---|---|
| `MYSQL_ROOT_PASSWORD` | compose | yes | – | MySQL root password |
| `MYSQL_PASSWORD` | compose, backend | yes | – | Password for `indentia_app` |
| `DB_URL` | backend | prod only | `jdbc:mysql://localhost:3307/indentia` | |
| `DB_USERNAME` | backend | prod only | `indentia_app` | |
| `DB_PASSWORD` | backend | prod only | `MYSQL_PASSWORD` | Override when the DB is not the compose one |
| `SPRING_PROFILES_ACTIVE` | backend | no | `dev` | `prod` in production. Must be a real env var, not read from `.env`. See [profiles](profiles.md). |
| `SERVER_PORT` | backend | no | `8080` | |
| `JWT_SECRET` | backend | **yes** | – | Base64, at least 32 bytes. `openssl rand -base64 48` |
| `JWT_EXPIRY_MINUTES` | backend | no | `60` | |
| `CORS_ALLOWED_ORIGINS` | backend | no | `http://localhost:3000` | Comma-separated |
| `APP_SEED_ENABLED` | backend | no | `true` in dev | Ignored in prod |
