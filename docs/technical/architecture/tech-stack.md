# Tech stack

| Layer | Choice | Version |
|---|---|---|
| Language | Java | 25 |
| Framework | Spring Boot | 4.1.1 |
| Web | Spring Web MVC | Boot-managed |
| Security | Spring Security + OAuth2 Resource Server (Nimbus JWT) | Boot-managed |
| Persistence | Spring Data JPA (Hibernate) | Boot-managed |
| Migrations | Flyway (+ `flyway-database-postgresql`) | Boot-managed |
| Database | PostgreSQL | 17 |
| Ops | Spring Boot Actuator (health only) | Boot-managed |
| API docs | springdoc-openapi (Swagger UI) | 3.2.0 |
| Dev | Spring Boot Docker Compose support, DevTools (optional, not packaged) | Boot-managed |
| Config | YAML with `dev` / `prod` / `test` profiles | – |
| Build | Maven (wrapper `mvnw`) | – |
| Tests | JUnit 5, MockMvc, Testcontainers (PostgreSQL) | Boot-managed |
| Architecture tests | ArchUnit | 1.5.1 |
| Formatting | Spotless + Palantir Java Format | 3.12.0 / 2.103.0 |
| Local infra | Docker Compose | – |

Removed from the original scaffold: Spring Boot Admin Server (a separate monitoring app, not needed inside the API).
