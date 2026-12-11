# Non-functional requirements

| ID | Requirement | Notes |
|---|---|---|
| NFR-01 | Desktop-first UI | Frontend |
| NFR-05 | Readable error messages | API returns RFC 9457 ProblemDetail |
| NFR-06 | Important actions need confirmation | Frontend |
| NFR-07 | Reusable UI components | Frontend |
| NFR-08 | Storage can be replaced without rewriting the UI | Layered backend, DTO boundary |
| NFR-11 | Visible keyboard focus | Frontend |
| NFR-12 | Self-contained | Superseded: now runs with PostgreSQL 17 in Docker Compose |

## Added
| ID | Requirement |
|---|---|
| NFR-S01 | Passwords are stored only as BCrypt hashes |
| NFR-S02 | API is stateless; access tokens expire (60 min by default) |
| NFR-S03 | Secrets come from the environment and are never committed |
| NFR-M01 | Schema changes only through versioned Flyway migrations |
| NFR-M02 | Every feature ships with an integration test and updated docs |
