# 0001. Package by feature
- Status: Accepted
- Date: 2026-12-08

## Context
Several developers will build indents, items, stock and auth at the same time. Package-by-layer (`controller/`, `service/`…) spreads each feature across the whole tree and causes merge conflicts.

## Decision
Organise `com.indentia.backend` by feature (`auth`, `user`, `indent`…), plus the cross-cutting `config`, `security` and `common`. Each feature owns its controller, service, repository, entities and DTOs.

## Consequences
- Teammates work in separate packages.
- Package-private visibility keeps feature internals hidden.
- Shared code must go into `common` on purpose, not by accident.
