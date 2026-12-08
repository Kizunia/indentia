# Migrations (Flyway)

Location: `backend/src/main/resources/db/migration/`

## Rules
1. File name: `V<n>__<snake_case_description>.sql`, e.g. `V2__create_indents.sql`.
2. **Never edit a migration that is merged.** Write a new one.
3. One logical change per migration.
4. Coordinate the next version number in the PR. If two branches pick the same `V<n>`, the later one renumbers.
5. Every new table gets a doc in [schema/](schema/) and a row in [overview](overview.md).

## Current versions
| Version | Description | Owner |
|---|---|---|
| V1 | `create_users` | auth |
| V2+ | Domain schema (indents, items, stock, masters) | domain team |

## Resetting local data
`docker compose down -v` deletes the volume. The next startup re-runs every migration and re-seeds the demo users.
