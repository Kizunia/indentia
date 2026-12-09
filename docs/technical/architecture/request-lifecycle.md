# Request lifecycle

```mermaid
sequenceDiagram
    participant C as Client
    participant F as Security filter chain
    participant D as JwtDecoder
    participant Ctl as Controller
    participant S as Service
    participant R as Repository
    participant DB as PostgreSQL
    C->>F: GET /api/... (Authorization: Bearer <jwt>)
    F->>D: verify signature, exp, iss
    D-->>F: Jwt (sub, role, uid)
    F->>F: role claim → ROLE_x; check route rule
    alt invalid token / no token
        F-->>C: 401 ProblemDetail
    else role not allowed
        F-->>C: 403 ProblemDetail
    end
    F->>Ctl: authenticated request
    Ctl->>S: DTO
    S->>R: query
    R->>DB: SQL
    DB-->>R: rows
    S-->>Ctl: response DTO
    Ctl-->>C: 200 JSON
```
