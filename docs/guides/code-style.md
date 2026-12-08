# Code style

| Tool | Scope | Config |
|---|---|---|
| [Palantir Java Format](https://github.com/palantir/palantir-java-format) via Spotless | `backend/**/*.java` | `spotless-maven-plugin` in `backend/pom.xml` |
| EditorConfig | All files | `/.editorconfig` |
| Git line endings | All files (LF; `*.cmd` CRLF) | `/.gitattributes` |

## Commands
```bash
cd backend
./mvnw spotless:apply    # format everything
./mvnw spotless:check    # report violations (non-zero exit if any)
./mvnw -Pquality verify  # tests + architecture rules + spotless:check
```
Formatting is **not** part of the normal build (warn-only). Run `spotless:apply` before committing.

## What the formatter does
- Palantir style: 4-space indent, 120-column lines, lambda-friendly wrapping
- Removes unused imports
- Import order: `java`/`javax`, `jakarta`, `org`, `com`, everything else, then static imports
- Trims trailing whitespace and ends files with a newline

## IDE setup
- **IntelliJ:** install the *palantir-java-format* plugin and enable it. Also enable *EditorConfig* support (on by default).
- **VS Code / Eclipse:** rely on `spotless:apply`. EditorConfig handles indentation and line endings.

Decision record: [ADR 0005](../technical/adr/0005-palantir-java-format.md).
