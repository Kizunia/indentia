# Naming conventions

| Object | Convention | Example |
|---|---|---|
| Table | plural snake_case | `users`, `indent_items` |
| Column | snake_case | `password_hash`, `created_at` |
| Primary key | `id BIGINT AUTO_INCREMENT` | `id` |
| Foreign key column | `<singular>_id` | `indent_id` |
| PK constraint | `pk_<table>` | `pk_users` |
| Unique constraint | `uk_<table>_<cols>` | `uk_users_email` |
| FK constraint | `fk_<table>_<ref>` | `fk_indent_items_indent` |
| Index | `ix_<table>_<cols>` | `ix_indents_status` |
| Timestamps | `created_at`, `updated_at` as `DATETIME(6)`, stored in UTC | – |
| Enums | `VARCHAR`, not MySQL `ENUM`, so values can change without a migration | `role` |
| Booleans | `BOOLEAN` | `enabled` |
