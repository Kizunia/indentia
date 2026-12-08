# Application properties

File: `backend/src/main/resources/application.properties`. Typed bindings are in `config/`.

| Property | Bound to | Env var |
|---|---|---|
| `app.jwt.secret` | `JwtProperties.secret` | `JWT_SECRET` |
| `app.jwt.expiry-minutes` | `JwtProperties.expiryMinutes` | `JWT_EXPIRY_MINUTES` |
| `app.jwt.issuer` | `JwtProperties.issuer` | – (`indentia`) |
| `app.cors.allowed-origins` | `CorsProperties.allowedOrigins` | `CORS_ALLOWED_ORIGINS` |
| `app.seed.enabled` | `SeedProperties.enabled` / `DemoUserSeeder` | `APP_SEED_ENABLED` |

## Notable Spring settings
| Property | Value | Why |
|---|---|---|
| `spring.jpa.hibernate.ddl-auto` | `validate` | Flyway owns the schema |
| `spring.jpa.open-in-view` | `false` | No lazy loading in controllers |
| `management.endpoints.web.exposure.include` | `health` | Expose as little as possible |

## Profiles
- *(default)*: local development
- `test`: used by the integration tests (`src/test/resources/application-test.properties`)
