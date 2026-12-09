# Database overview

| Item | Value |
|---|---|
| Engine | PostgreSQL 17 (Docker Compose service `postgres`, or local PostgreSQL) |
| Database | `indentia` |
| App user | `indentia_app` (password: `POSTGRES_PASSWORD`) |
| Host port | `5432` |
| JDBC URL | `jdbc:postgresql://localhost:5432/indentia` |
| Admin UI | Adminer at http://localhost:8081 (server `postgres`, user `indentia_app`) or pgAdmin locally |
| Volume | `indentia_postgres_data` (Docker Compose) |

## Ownership
- Schema changes go **only** through Flyway ([migrations](migrations.md)).
- Hibernate runs with `ddl-auto=validate`: it never changes the schema, and the app fails at startup if entities and tables disagree.

## Tables
| Table | Logical Name | Owner | Doc |
|---|---|---|---|
| `users` | `users` | auth | [schema/users.md](schema/users.md) |
| `item_master` | `ItemMaster` | domain | [schema/indent-domain.md](schema/indent-domain.md) |
| `indent_type_master` | `IndentTypeMaster` | domain | [schema/indent-domain.md](schema/indent-domain.md) |
| `department_master` | `DepartmentMaster` | domain | [schema/indent-domain.md](schema/indent-domain.md) |
| `indent_master` | `IndentMaster` | domain | [schema/indent-domain.md](schema/indent-domain.md) |
| `indent_details_master` | `IndentDetailsMaster` | domain | [schema/indent-domain.md](schema/indent-domain.md) |
| `stock_master` | `StockMaster` | domain | [schema/indent-domain.md](schema/indent-domain.md) |
| `indent_number_counter` | `IndentNumberCounter` | domain (technical) | [schema/indent-domain.md](schema/indent-domain.md) |
| `flyway_schema_history` | – | Flyway | – |
