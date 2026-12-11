# System overview

```mermaid
flowchart LR
    U[User browser] --> FE[Frontend<br/>Next.js :3000]
    FE -- "BFF: Bearer JWT from httpOnly cookie" --> BE[Backend<br/>Spring Boot API]
    BE -- JDBC --> DB[(PostgreSQL 17)]
    DEV[Developer] -. Adminer :8081 .-> DB
```

| Component | Status | Runs where |
|---|---|---|
| Backend API | Phases 1 to 3 done: auth, roles, domain services, REST API, export | Local `mvnw` (compose later) |
| PostgreSQL | Running | Docker Compose |
| Adminer | Running | Docker Compose |
| Frontend | Phase 4 done: login, BFF proxy, the prototype screens | Local `npm run dev` on :3000 ([structure](frontend-structure.md)) |

No external system integrations in this phase.
