# Backend structure

The code is **packaged by feature** (see [ADR 0001](../adr/0001-package-by-feature.md)). Base package: `com.indentia.backend`.

```
backend/src/main/java/com/indentia/backend/
├── IndentiaApplication.java
├── config/      @ConfigurationProperties records (JwtProperties, CorsProperties, SeedProperties, IndentProperties), ClockConfig, OpenApiConfig
├── security/    SecurityConfig, JwtConfig, JwtTokenService, ProblemDetailSecurityHandler, SecurityConstants, CurrentUser + argument resolver
├── auth/        AuthController, AuthService, dto/, dev/ (session switcher, dev/test only)
├── user/        User, Role, UserRepository, UserService, AppUserDetailsService, AppUserPrincipal, DepartmentDirectory, dto/, seed/ (DemoUsers, DemoUserSeeder)
├── indent/      entity/, enums/, repository/ (+ IndentFilterSpecs, ItemSpecs), service/, dto/, access/ (permission matrix, AccessPolicy), seed/, MeController
│                service/: IndentCommandService (writes), IndentQueryService (reads), IndentLock, IndentLineFactory,
│                MasterLookup, IndentMapper, NumberingService, StockProvider + StockService, ItemService, MetaService, MeService
├── demo/        DemoController (sample role-gated routes; delete when real features exist)
└── common/      error/ (GlobalExceptionHandler, ProblemDetails), exception/ (ErrorCode, AppException), web/RequestIdFilter, time/BusinessClock, validation/BeanValidator, persistence/LikePatterns

backend/src/main/resources/
├── application.yml          shared config
├── application-dev.yml      dev profile (default, Docker Compose enabled)
├── application-local.yml    local PostgreSQL override (use with dev,local)
├── application-prod.yml     prod profile
└── db/migration/            V1__create_users.sql, V2__create_indent_domain.sql, V3__unique_lower_users_email.sql, V4__add_user_department.sql

backend/src/test/java/com/indentia/backend/
├── TestcontainersConfiguration.java
├── architecture/ArchitectureTest.java   ArchUnit rules (-Pquality)
├── auth/AuthFlowIntegrationTest.java
├── config/ApiDocsIntegrationTest.java
└── indent/                              IndentPersistenceIntegrationTest, service unit tests
```

Follow the [coupling rules](coupling-rules.md), which are enforced by the [architecture tests](architecture-tests.md).
