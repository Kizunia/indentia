# Testing strategy

| Level | Tooling | Use for |
|---|---|---|
| Unit | JUnit 5 | Pure logic (number generators, validators) |
| Web slice | `@WebMvcTest` + MockMvc | Controller mapping and validation |
| Integration | `@SpringBootTest` + MockMvc + **Testcontainers PostgreSQL 17** | Full flows against a real DB |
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
- `auth.AuthFlowIntegrationTest`: login, `/me`, bad token, role gating (six demo users; legacy-role users inserted by the test)
- `auth.JwtClaimsIntegrationTest`: `sub`, `role`, `uid`, `name`, `dept` claims
- `auth.dev.DevSessionIntegrationTest`, `DevSessionAbsentInProdIntegrationTest`: session switcher exists in dev/test, 404 in prod
- `common.exception.ErrorCodeTest`, `common.error.GlobalExceptionHandlerTest`, `ErrorHandlingIntegrationTest`: error catalogue and response shape
- `common.web.RequestIdFilterTest`, `common.time.BusinessClockTest`, `config.IndentPropertiesTest`
- `indent.access.AccessPolicyTest` (304 table-driven cases) and `IndentScopeSpecsIntegrationTest`: permission matrix and scope queries
- `indent.seed.SeedingIntegrationTest`: seeders are complete and idempotent
- `user.RoleTest`: role parsing and legacy roles
- `indent.domain.*` (Phase 2; own Spring context and database, settable clock, expected counts from SQL):
  - `IndentCreateIntegrationTest`: create, submit-on-create, server-set fields, midnight in the business zone, stock snapshot, validation, numbering (10 parallel creates, failed create, preview)
  - `IndentEditIntegrationTest`: remark and line edits, add/delete line, `NOT_EDITABLE` vs `VERSION_CONFLICT`, `NOT_FOUND` vs `FORBIDDEN`, submit, delete, edit/submit race
  - `IndentListIntegrationTest`: scope per role, filters, exact-first paging, wildcards, page size, creators
  - `ItemMetaMeIntegrationTest`: item search, stock lookup, meta, `GET /api/me`
  - `IndentDuplicatesAllowedIntegrationTest`, `StockProviderSeamIntegrationTest`: the duplicate flag and the replaceable stock source
- `indent.service.DomainPureTest`, `StockServiceTest`, `ItemServiceTest`: pure helpers and the stock provider
- `indent.web.*` (Phase 3; own Spring context and database, `app.test.context=api`, base class `ApiIntegrationTest`):
  - `IndentApiIntegrationTest`: every route (2xx, 400, 401, 403, 404, 409) with the ProblemDetail shape
  - `IndentExportIntegrationTest`: the `.xlsx` read back with POI, scope, formula guard, a 5,000-line export
  - `RoleGatingIntegrationTest`: role gating on real endpoints
- `config.ApiDocsIntegrationTest`: OpenAPI spec and Swagger UI are public; bearer scheme is declared; the new endpoints are listed
- `frontend/tests/unit/*` (Phase 4, Vitest, no network or database): shared helpers and schemas, `draft.ts` logic, `lib/client/api.ts` error parsing
- `architecture.ArchitectureTest`: 10 ArchUnit rules (only with `-Pquality`)
