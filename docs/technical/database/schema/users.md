# Table: `users`

Migration: `V1__create_users.sql`, `V3__unique_lower_users_email.sql` · Entity: `user.User`

| Column | Type | Null | Default | Notes |
|---|---|---|---|---|
| `id` | BIGINT | no | identity | PK (`pk_users`) |
| `email` | VARCHAR(255) | no | – | Unique (`uk_users_email`) + case-insensitive unique index (`uk_users_email_lower` on `LOWER(email)`). |
| `password_hash` | VARCHAR(255) | no | – | Delegating-encoder format, e.g. `{bcrypt}$2a$...` |
| `full_name` | VARCHAR(150) | yes | – | |
| `role` | VARCHAR(50) | no | – | One of `user.Role`: ADMIN, USER, APPROVER, STORE_KEEPER |
| `enabled` | BOOLEAN | no | TRUE | A disabled user cannot log in |
| `created_at` | TIMESTAMP(6) WITH TIME ZONE | no | – | Set by Hibernate `@CreationTimestamp` |
| `updated_at` | TIMESTAMP(6) WITH TIME ZONE | no | – | Set by Hibernate `@UpdateTimestamp` |
