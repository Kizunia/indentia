# Traceability: requirement → code

**Rule:** when a requirement is implemented, add its row here in the same PR.

Base package: `backend/src/main/java/com/indentia/backend/`

| Requirement | Package / class | Endpoint | Test |
|---|---|---|---|
| FR-A01 Sign in | `auth.AuthController`, `auth.AuthService`, `security.JwtTokenService` | `POST /api/auth/login` | `auth.AuthFlowIntegrationTest` |
| FR-A02 Roles | `user.Role`, `user.User`, `db/migration/V1__create_users.sql` | – | `AuthFlowIntegrationTest.roleGating` |
| FR-A03 Current user | `auth.AuthController#me`, `user.UserService` | `GET /api/auth/me` | `AuthFlowIntegrationTest.meReturnsCurrentUser` |
| FR-A04 Role-based access | `security.SecurityConfig`, `demo.DemoController` | `/api/demo/*` | `AuthFlowIntegrationTest.roleGating` |
| FR-A05 Health | Actuator | `GET /actuator/health` | `AuthFlowIntegrationTest.healthIsPublic` |
| FR-A06 API docs | `config.OpenApiConfig`, `@Tag`/`@Operation` on controllers | `/swagger-ui.html`, `/v3/api-docs` | `config.ApiDocsIntegrationTest` |
| FR-22 Errors | `common.error.GlobalExceptionHandler`, `security.ProblemDetailSecurityHandler` | all | `loginWithWrongPasswordReturns401Problem` |
