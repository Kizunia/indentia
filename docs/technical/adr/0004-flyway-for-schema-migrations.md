# 0004. Flyway owns the schema
- Status: Accepted
- Date: 2026-12-08

## Context
Several people change the schema. Hibernate auto-DDL is not repeatable and is unsafe on shared databases.

## Decision
All schema changes go through versioned Flyway SQL migrations. Hibernate runs with `ddl-auto=validate`. The auth work owns V1 (`users`); domain tables start at V2.

## Consequences
- The schema is reviewable and repeatable, the same in every environment.
- The app fails fast when entities and tables drift apart.
- Teammates must coordinate migration version numbers.
