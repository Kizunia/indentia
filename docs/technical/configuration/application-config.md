# Application configuration

Configuration is in **YAML** under `backend/src/main/resources/`. Typed bindings live in `config/`.

| File | Loaded when |
|---|---|
| `application.yml` | Always (shared settings) |
| `application-dev.yml` | `dev` profile (the default) |
| `application-prod.yml` | `prod` profile |
| `src/test/resources/application-test.yml` | Tests (`@ActiveProfiles("test")`) |

See [profiles](profiles.md) for what each profile changes.

## `app.*` properties
| Property | Bound to | Env var |
|---|---|---|
| `app.jwt.secret` | `JwtProperties.secret` | `JWT_SECRET` |
| `app.jwt.expiry-minutes` | `JwtProperties.expiryMinutes` | `JWT_EXPIRY_MINUTES` |
| `app.jwt.issuer` | `JwtProperties.issuer` | – (`indentia`) |
| `app.cors.allowed-origins` | `CorsProperties.allowedOrigins` | `CORS_ALLOWED_ORIGINS` |
| `app.seed.enabled` | `SeedProperties.enabled` / the three seeders | `APP_SEED_ENABLED` (dev/test only) |
| `app.indent.timezone` | `IndentProperties.timezone` (validated at startup) | `APP_TIMEZONE` (`Asia/Kolkata`) |
| `app.indent.allow-duplicate-items` | `IndentProperties.allowDuplicateItems` | `ALLOW_DUPLICATE_ITEMS` (`false`) |
| `app.indent.indent-number-prefix` | `IndentProperties.indentNumberPrefix` | `INDENT_NUMBER_PREFIX` (`IND`) |
| `app.indent.item-search-limit` | `IndentProperties.itemSearchLimit` (1–100) | – |
| `app.indent.export-batch-size` | `IndentProperties.exportBatchSize` | – |

## Notable Spring settings
| Property | Value | Why |
|---|---|---|
| `spring.profiles.default` | `dev` | Running locally needs no setup |
| `spring.jpa.hibernate.ddl-auto` | `validate` | Flyway owns the schema |
| `spring.jpa.open-in-view` | `false` | No lazy loading in controllers |
| `spring.jackson.deserialization.fail-on-unknown-properties` | `true` | Unknown JSON fields are a 400 |
| `logging.pattern.level` | includes `requestId` | Correlate logs with responses |
| `spring.jpa.properties.hibernate.default_batch_fetch_size` | `50` | A list page loads its lines and masters in a few queries, not one per row |
| `spring.docker.compose.enabled` | `false` (dev: `true`) | Only dev starts the compose DB |
| `management.endpoints.web.exposure.include` | `health` | Expose as little as possible |
| `springdoc.swagger-ui.path` | `/swagger-ui.html` | See [OpenAPI](../api/openapi.md) |

## `.env` loading
`spring.config.import` reads `../.env` (or `./.env`) as a properties file. Real environment variables win over it. The `.env` file **cannot** set the active profile; use a real `SPRING_PROFILES_ACTIVE` environment variable.
