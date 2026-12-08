# Backend structure

The code is **packaged by feature** (see [ADR 0001](../adr/0001-package-by-feature.md)). Base package: `com.indentia.backend`.

```
backend/src/main/java/com/indentia/backend/
├── IndentiaApplication.java
├── config/      @ConfigurationProperties records (JwtProperties, CorsProperties, SeedProperties), OpenApiConfig
├── security/    SecurityConfig, JwtConfig, JwtTokenService, ProblemDetailSecurityHandler, SecurityConstants
├── auth/        AuthController, AuthService, dto/
├── user/        User, Role, UserRepository, UserService, AppUserDetailsService, AppUserPrincipal, dto/, seed/
├── demo/        DemoController (sample role-gated routes; delete when real features exist)
└── common/      error/GlobalExceptionHandler, exception/ (shared exceptions)

backend/src/main/resources/
├── application.yml          shared config
├── application-dev.yml      dev profile (default)
├── application-prod.yml     prod profile
└── db/migration/            V1__create_users.sql

backend/src/test/java/com/indentia/backend/
├── TestcontainersConfiguration.java
├── architecture/ArchitectureTest.java   ArchUnit rules (-Pquality)
├── auth/AuthFlowIntegrationTest.java
└── config/ApiDocsIntegrationTest.java
```

## Adding a feature (e.g. `indent`)
```
indent/
├── IndentController.java     @RestController, package-private
├── IndentService.java        business logic, @Transactional
├── IndentRepository.java     Spring Data
├── Indent.java, IndentItem.java  entities
└── dto/                      request and response records
```
Follow the [coupling rules](coupling-rules.md), which are enforced by the [architecture tests](architecture-tests.md). Add the new package to `FEATURE_PACKAGES` there.
