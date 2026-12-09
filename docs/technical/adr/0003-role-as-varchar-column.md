# 0003. Single role stored as VARCHAR
- Status: Accepted
- Date: 2026-12-08

## Context
Users need roles. The role set is still changing, and the team is designing the schema in parallel.

## Decision
- Each user has **one** role, stored in `users.role VARCHAR(50)` and mapped to the Java enum `user.Role` with `@Enumerated(STRING)`.
- No database `ENUM` type and no roles table.

## Consequences
- Adding a role means adding one enum constant, with no migration.
- A user cannot hold two roles. If that becomes necessary, a new ADR introduces a `user_roles` table.
- Renaming a role needs a data migration.
