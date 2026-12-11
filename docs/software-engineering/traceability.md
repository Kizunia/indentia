# Traceability: requirement → code

**Rule:** when a requirement is implemented, add its row here in the same PR.

Base package: `backend/src/main/java/com/indentia/backend/`

| Requirement | Package / class | Endpoint | Test |
|---|---|---|---|
| FR-A01 Sign in | `auth.AuthController`, `auth.AuthService`, `security.JwtTokenService` | `POST /api/auth/login` | `auth.AuthFlowIntegrationTest` |
| FR-A02 Roles | `user.Role`, `user.User`, `db/migration/V1__create_users.sql` | – | `indent.web.RoleGatingIntegrationTest` |
| FR-A03 Current user | `auth.AuthController#me`, `user.UserService` | `GET /api/auth/me` | `AuthFlowIntegrationTest.meReturnsCurrentUser` |
| FR-A04 Role-based access | `security.SecurityConfig`, `indent.access` | `/api/indents` | `indent.web.RoleGatingIntegrationTest` |
| FR-A05 Health | Actuator | `GET /actuator/health` | `AuthFlowIntegrationTest.healthIsPublic` |
| FR-A06 API docs | `config.OpenApiConfig`, `@Tag`/`@Operation` on controllers | `/swagger-ui.html`, `/v3/api-docs` | `config.ApiDocsIntegrationTest` |
| FR-22 Errors | `common.error.GlobalExceptionHandler`, `security.ProblemDetailSecurityHandler` | all | `loginWithWrongPasswordReturns401Problem` |
| Plan P1: roles and department | `user.Role`, `user.User`, `V4__add_user_department.sql` | `GET /api/auth/me` | `user.RoleTest`, `AuthFlowIntegrationTest` |
| Plan P1: JWT claims, current user | `auth.AuthService`, `security.CurrentUser`, `CurrentUserArgumentResolver` | `POST /api/auth/login` | `auth.JwtClaimsIntegrationTest` |
| Plan P1: dev session | `auth.dev.DevSessionController`, `DevSessionService` | `/api/dev/session` | `auth.dev.DevSessionIntegrationTest`, `DevSessionAbsentInProdIntegrationTest` |
| Plan P1: error model (FR-22) | `common.exception.ErrorCode`, `AppException`, `common.error.GlobalExceptionHandler`, `common.web.RequestIdFilter` | all | `ErrorCodeTest`, `GlobalExceptionHandlerTest`, `ErrorHandlingIntegrationTest`, `RequestIdFilterTest` |
| Plan P1: configuration and clock | `config.IndentProperties`, `config.ClockConfig`, `common.time.BusinessClock` | – | `IndentPropertiesTest`, `BusinessClockTest` |
| Plan P1: permissions (BR-16) | `indent.access.*` | – | `AccessPolicyTest`, `IndentScopeSpecsIntegrationTest` |
| Plan P1: sample data | `indent.seed.*`, `user.seed.*` | – | `indent.seed.SeedingIntegrationTest` |
| BR-01 / FR-08 At least one line | `IndentCommandService#create`, `#deleteLine` | – | `IndentCreateIntegrationTest.noItemsIsIndentEmpty`, `IndentEditIntegrationTest.deletingALineRenumbersAndTheLastLineIsProtected` |
| BR-02 / FR-02 Number generated | `NumberingService`, `IndentCommandService#create` | – | `IndentCreateIntegrationTest` (numbering tests) |
| BR-04 Stock never written | `StockProvider` (read-only) | – | `IndentCreateIntegrationTest.stockSnapshotIsReadByTheServer…` |
| BR-05 Draft and Submit separate | `IndentCommandService#create`, `#submit` | – | `IndentCreateIntegrationTest`, `IndentEditIntegrationTest.submit…` |
| BR-06 Header immutable | request DTOs carry no header fields | – | `IndentEditIntegrationTest` |
| BR-08 Authorization | `IndentCommandService`, `IndentQueryService`, `AccessPolicy` | – | `IndentEditIntegrationTest.anotherUsersIndent…` |
| BR-09 Duplicates blocked | `IndentCommandService#assertNoDuplicates` | – | `IndentCreateIntegrationTest.theSameItemTwice…`, `IndentDuplicatesAllowedIntegrationTest` |
| BR-11 / BR-12 Draft edits only | `IndentCommandService#updateLine`, `IndentLock` | – | `IndentEditIntegrationTest` |
| BR-13 Exact-first search | `IndentQueryService#list`, `IndentFilterSpecs` | – | `IndentListIntegrationTest` |
| FR-11/12/13/15 List, search, filter, page | `IndentQueryService#list`, `PageSizeSelect` (rows per page) | – | `IndentListIntegrationTest`, `page-size.test.ts`, `e2e/list.spec.ts` |
| FR-23 Item search | `ItemService#search`, `ItemSpecs` | – | `ItemMetaMeIntegrationTest` |
| FR-07 Current stock | `ItemService#stock`, `StockService` | – | `ItemMetaMeIntegrationTest`, `StockServiceTest` |
| Plan P2: `GET /api/me` | `indent.MeController`, `MeService` | `GET /api/me` | `ItemMetaMeIntegrationTest.me…` |
| Plan P2: version token | `Indent#markUpdated`, `VersionToken`, `IndentLock` | – | `DomainPureTest`, `IndentEditIntegrationTest` |
| Plan P3: indent API | `indent.web.IndentController`, `ItemController`, `MetaController` | `/api/indents/**`, `/api/items`, `/api/stock`, `/api/meta` | `indent.web.IndentApiIntegrationTest`, `RoleGatingIntegrationTest`, `config.ApiDocsIntegrationTest` |
| Plan P4: BFF session and login | `frontend/lib/server/*`, `frontend/app/api/session/*`, `frontend/proxy.ts`, `frontend/app/login` | `/login`, `/api/session/*` | Phase 4 walkthrough ([verification](../product-implementation/phase-4-verification.md)) |
| Plan P4: API client and ProblemDetail | `frontend/lib/client/api.ts`, `frontend/app/api/[...path]` | `/api/*` proxy | `tests/unit/client/api.test.ts` |
| Plan P5: parity of FR-01 to FR-33 and UC-01 to UC-11 | `frontend/components/*`, `frontend/app/*` | all | [Prototype parity audit](../audits/2026-12-09-prototype-parity.md) |
| Plan P5: end-to-end and accessibility | `frontend/e2e/*` | all | `npm run e2e` ([E2E](../technical/testing/e2e.md)), CI job `e2e` |
| Plan P5: user manual | `docs/guides/user-manual/*` | – | screenshots from `e2e:screenshots` |
| Plan P5: dev auto-login never in prod | `frontend/instrumentation.ts`, `lib/dev-auto-login.ts`, `proxy.ts` | – | `tests/unit/server/dev-auto-login.test.ts` |
| Plan P5: delivery | `backend/Dockerfile`, `frontend/Dockerfile`, `compose.yaml` (`app` profile), `.github/workflows/ci.yml` | – | [Deployment](../technical/infrastructure/deployment.md) |
| FR export / BR-16 export scope | `indent.export.ExportService`, `IndentWorkbookWriter`, `ExportFile` | `POST /api/indents/export` | `indent.web.IndentExportIntegrationTest` |
