# Configuration

> Part of the [implementation plan](../README.md). Source of truth for the prototype is `indent-edi/` (read-only).


| Property | Env var | Default | Note |
|---|---|---|---|
| `timezone` | `APP_TIMEZONE` | `Asia/Kolkata` | PROVISIONAL (DEC-021); validated at startup |
| `allow-duplicate-items` | `ALLOW_DUPLICATE_ITEMS` | `false` | PROVISIONAL (DEC-009) |
| `indent-number-prefix` | `INDENT_NUMBER_PREFIX` | `IND-` | PROVISIONAL (DEC-010); daily format `reference/schema-mapping.md` |
| `item-search-limit` | – | `20` | |
| `export-batch-size` | – | `500` | |

Frontend env: `BACKEND_URL` (default `http://localhost:8080`), `INDENTIA_DEV_AUTO_LOGIN` (`true` in dev, must be `false` in production), `SESSION_COOKIE_SECURE` (`true` in production). Mirror every new variable in `indentia/.env.example` and `docs/technical/configuration/environment-variables.md`.

---

