# Database overview

| Item | Value |
|---|---|
| Engine | MySQL 8.4 (Docker Compose service `mysql`) |
| Database | `indentia` |
| App user | `indentia_app` (password: `MYSQL_PASSWORD`) |
| Host port | `3307` (maps to container port 3306) |
| JDBC URL | `jdbc:mysql://localhost:3307/indentia` |
| Charset | `utf8mb4` / `utf8mb4_unicode_ci` |
| Admin UI | Adminer at http://localhost:8081 (server `mysql`, user `indentia_app`) |
| Volume | `indentia_mysql_data` |

## Ownership
- Schema changes go **only** through Flyway ([migrations](migrations.md)).
- Hibernate runs with `ddl-auto=validate`: it never changes the schema, and the app fails at startup if entities and tables disagree.

## Tables
| Table | Owner | Doc |
|---|---|---|
| `users` | auth | [schema/users.md](schema/users.md) |
| `flyway_schema_history` | Flyway | – |
