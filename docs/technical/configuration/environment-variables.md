# Environment variables

Defined in the repo-root `.env` (git-ignored). Copy [`.env.example`](../../../.env.example) to start. The backend loads `../.env` automatically when run from `backend/`; real environment variables take precedence.

| Variable | Used by | Required | Default | Notes |
|---|---|---|---|---|
| `POSTGRES_PASSWORD` | compose, backend | yes | – | Password for `indentia_app` (the PostgreSQL user) |
| `DB_URL` | backend | prod only | `jdbc:postgresql://localhost:5432/indentia` | |
| `DB_USERNAME` | backend | prod only | `indentia_app` | |
| `DB_PASSWORD` | backend | prod only | `POSTGRES_PASSWORD` | Override when the DB is not the compose one |
| `SPRING_PROFILES_ACTIVE` | backend | no | `dev` | `prod` in production. Must be a real env var, not read from `.env`. See [profiles](profiles.md). |
| `SERVER_PORT` | backend | no | `8080` | |
| `JWT_SECRET` | backend | **yes** | – | Base64, at least 32 bytes. `openssl rand -base64 48` |
| `JWT_EXPIRY_MINUTES` | backend | no | `60` | |
| `CORS_ALLOWED_ORIGINS` | backend | no | `http://localhost:3000` | Comma-separated origins or patterns; `*` allows any |
| `APP_SEED_ENABLED` | backend | no | `true` in dev | Seeds the 6 demo users, reference data and sample indents. Ignored in prod (the seeders do not exist there). |
| `APP_TIMEZONE` | backend | no | `Asia/Kolkata` | Business time zone of the indent date and time. **PROVISIONAL** (DEC-021). An unknown id stops startup. |
| `ALLOW_DUPLICATE_ITEMS` | backend | no | `false` | Allow the same item twice in one indent. **PROVISIONAL** (DEC-009). |
| `INDENT_NUMBER_PREFIX` | backend | no | `IND-` | Prefix of `IND-YYYYMMDD-####`. **PROVISIONAL** (DEC-010). |
| `BACKEND_URL` | frontend | no | `http://localhost:8080` | Spring base URL, called by the Next server only |
| `INDENTIA_DEV_SWITCHER` | frontend | no | `false` | Dev only: show the "Signed in as (dev)" role switcher and serve `/api/dev/session`. Hidden by default, even in development; ignored in production. |
| `INDENTIA_DEV_AUTO_LOGIN` | frontend | no | `false` | Dev only: with no cookie, sign in as `dev-admin` through the dev session. **Must be false in production**: a production build refuses to start with it `true` (`instrumentation.ts`). |
| `SESSION_COOKIE_SECURE` | frontend | no | `false` | Mark the session cookie `Secure`. **True in production** (HTTPS). |

Frontend variables live in `frontend/.env.local` (see `frontend/.env.example`).

Two more settings have fixed defaults and no variable: `app.indent.item-search-limit` (20) and `app.indent.export-batch-size` (500). See [application-config](application-config.md).
