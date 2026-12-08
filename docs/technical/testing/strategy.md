# Testing strategy

| Level | Tooling | Use for |
|---|---|---|
| Unit | JUnit 5 | Pure logic (number generators, validators) |
| Web slice | `@WebMvcTest` + MockMvc | Controller mapping and validation |
| Integration | `@SpringBootTest` + MockMvc + **Testcontainers MySQL 8.4** | Full flows against a real DB |
| Architecture | ArchUnit, tagged `architecture`, opt-in | Package and layer rules ([details](../architecture/architecture-tests.md)) |

## Running
```bash
cd backend
./mvnw test              # Docker must be running (Testcontainers)
./mvnw -Pquality verify  # + architecture tests + spotless:check
```

## Conventions
- Integration tests import `TestcontainersConfiguration` and use `@ActiveProfiles("test")`.
- The `test` profile fixes the JWT secret and disables seeding. Tests that need demo users set `app.seed.enabled=true`.
- Name test classes `<Feature>IntegrationTest` or `<Class>Test`.
- Every new endpoint gets at least one success test, one auth test (401/403) and one validation test (400).

## Current suites
- `IndentiaApplicationTests`: the context loads, migrations apply, and the schema validates
- `auth.AuthFlowIntegrationTest`: login, `/me`, bad token, role gating
- `config.ApiDocsIntegrationTest`: OpenAPI spec and Swagger UI are public; bearer scheme is declared
- `architecture.ArchitectureTest`: 10 ArchUnit rules (only with `-Pquality`)
