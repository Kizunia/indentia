# Tech stack

| Layer | Choice | Version |
|---|---|---|
| Language | Java | 25 |
| Framework | Spring Boot | 4.1.1 |
| Web | Spring Web MVC | Boot-managed |
| Security | Spring Security + OAuth2 Resource Server (Nimbus JWT) | Boot-managed |
| Persistence | Spring Data JPA (Hibernate) | Boot-managed |
| Migrations | Flyway (+ `flyway-mysql`) | Boot-managed |
| Database | MySQL | 8.4 |
| Ops | Spring Boot Actuator (health only) | Boot-managed |
| Build | Maven (wrapper `mvnw`) | – |
| Tests | JUnit 5, MockMvc, Testcontainers (MySQL) | Boot-managed |
| Local infra | Docker Compose | – |

Removed from the original scaffold: Spring Boot Admin Server (a separate monitoring app, not needed inside the API).
