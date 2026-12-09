# Migrations (Flyway)

Location: `backend/src/main/resources/db/migration/`

## Rules
1. File name: `V<n>__<snake_case_description>.sql`, e.g. `V2__create_indent_domain.sql`.
2. **Never edit a migration that is merged or already applied.** Write a new one.
3. One logical change per migration.
4. Coordinate the next version number in the PR. If two branches pick the same `V<n>`, the later one renumbers.
5. Every new table gets a doc in [schema/](schema/) and a row in [overview](overview.md).

## Current versions
| Version | Description | Owner |
|---|---|---|
| V1 | `create_users` | auth |
| V2 | `create_indent_domain` | domain |
| V3 | `unique_lower_users_email` | auth/domain |
| V4 | `add_user_department` (`users.department_id`, FK to `department_master`) | auth/domain |

## Resetting local data
For Docker Compose: `docker compose down -v` deletes the volume, and the next startup re-runs every migration and re-seeds reference data, demo users and sample Indents (dev/test only).
