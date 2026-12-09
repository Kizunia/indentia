# System overview

```mermaid
flowchart LR
    U[User browser] --> FE[Frontend<br/>Next.js - planned]
    FE -- "HTTPS + Bearer JWT" --> BE[Backend<br/>Spring Boot API]
    BE -- JDBC --> DB[(PostgreSQL 17)]
    DEV[Developer] -. Adminer :8081 .-> DB
```

| Component | Status | Runs where |
|---|---|---|
| Backend API | Phase 1 done: auth, roles, errors, access policy, sample data | Local `mvnw` (compose later) |
| PostgreSQL | Running | Docker Compose |
| Adminer | Running | Docker Compose |
| Frontend | Not started | `frontend/` (compose later) |

No external system integrations in this phase.
