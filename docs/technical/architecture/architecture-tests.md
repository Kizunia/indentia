# Architecture tests (ArchUnit)

The [coupling rules](coupling-rules.md) are enforced as tests in `backend/src/test/java/com/indentia/backend/architecture/ArchitectureTest.java`.

## Running (warn-only, opt-in)
```bash
cd backend
./mvnw -Pquality verify     # all tests + architecture rules + spotless:check
```
The tests are tagged `architecture`. The plain `./mvnw test` **skips** them (`excludedGroups=architecture` in `pom.xml`), so they never block a normal build. Run the `quality` profile before opening a PR.

## Rules
| Rule | Why |
|---|---|
| `@RestController` must not depend on `*Repository` | Controllers go through services |
| `@RestController` must not depend on `@Entity` classes | Only DTOs cross the API boundary |
| `*Repository` may be used only by `@Service` / `@Component` classes | Data access stays in the service layer |
| `security..` must not depend on `auth`, `user` or `demo` | Security is storage-agnostic |
| `common..` must not depend on feature packages | Shared code stays generic |
| Top-level packages are free of cycles | Features can be changed independently |
| `@ConfigurationProperties` classes live in `config..` | Typed configuration is centralised |
| No field injection, no `java.util.logging`, no `System.out`/`err` | General hygiene |

## Adding a feature package
When you add `indent/`, `item/` and so on, add the package to `FEATURE_PACKAGES` in `ArchitectureTest`, so that `security` and `common` stay independent of it.
