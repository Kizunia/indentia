# System overview

```mermaid
flowchart LR
    U[User browser] --> FE[Frontend<br/>Next.js - planned]
    FE -- "HTTPS + Bearer JWT" --> BE[Backend<br/>Spring Boot API]
    BE -- JDBC --> DB[(MySQL 8.4)]
    DEV[Developer] -. Adminer :8081 .-> DB
```

| Component | Status | Runs where |
|---|---|---|
| Backend API | Foundation done (auth, users) | Local `mvnw` (compose later) |
| MySQL | Running | Docker Compose |
| Adminer | Running | Docker Compose |
| Frontend | Not started | `frontend/` (compose later) |

No external system integrations in this phase.
