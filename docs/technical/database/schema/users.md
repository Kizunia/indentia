# Table: `users`

Migration: `V1__create_users.sql` · Entity: `user.User`

| Column | Type | Null | Default | Notes |
|---|---|---|---|---|
| `id` | BIGINT | no | auto-increment | PK |
| `email` | VARCHAR(255) | no | – | Unique (`uk_users_email`). Looked up case-insensitively. |
| `password_hash` | VARCHAR(255) | no | – | Delegating-encoder format, e.g. `{bcrypt}$2a$...` |
| `full_name` | VARCHAR(150) | yes | – | |
| `role` | VARCHAR(50) | no | – | One of `user.Role`: ADMIN, USER, APPROVER, STORE_KEEPER |
| `enabled` | BOOLEAN | no | TRUE | A disabled user cannot log in |
| `created_at` | DATETIME(6) | no | now | Set by Hibernate `@CreationTimestamp` |
| `updated_at` | DATETIME(6) | no | now | Set by Hibernate `@UpdateTimestamp` |
