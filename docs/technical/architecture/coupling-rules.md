# Coupling rules

Most of these are enforced by [architecture tests](architecture-tests.md) (`./mvnw -Pquality verify`).

1. **Controller → Service → Repository.** Controllers never call repositories.
2. **DTOs at the boundary.** Entities are never returned from or accepted by controllers. Use `record`s in `dto/`.
3. **Features talk through services.** For example, `auth` uses `UserService`, not `UserRepository`.
4. **Security is storage-agnostic.** `security` depends only on `UserDetailsService` and `PasswordEncoder`. Changing where users come from means replacing `AppUserDetailsService`, and nothing else.
5. **Config via typed properties.** Use `@ConfigurationProperties` records in `config/`, not scattered `@Value`.
6. **Errors as exceptions.** Throw a domain exception (`common.exception`); `GlobalExceptionHandler` turns it into a ProblemDetail.
7. **Keep visibility minimal.** Controllers and config classes are package-private where possible.
8. **Schema only through Flyway.** `ddl-auto=validate` catches drift between entities and tables.
