# Initial backend audit (2026-12-08)

Scope: the Spring Boot scaffold (commits `d6e932f`, `efecbfa`), `compose.yaml`, and the gaps the SRS v2.0 lists for the prototype.

## Scaffold findings
| # | Severity | Finding | Status |
|---|---|---|---|
| A1 | High | `.env` containing DB passwords was committed to git | Fixed: untracked, git-ignored, passwords rotated. History still contains the old values, so treat them as burned. |
| A2 | Medium | DB password hard-coded (`admin`) in `application.properties`, disagreeing with compose | Fixed: read from env |
| A3 | Low | `ddl-auto=validate` set without JPA on the classpath (no effect) | Fixed: JPA added, Flyway owns the schema |
| A4 | Low | Spring Boot Admin **Server** embedded in the API | Fixed: removed |
| A5 | Medium | Spring Security on with no configuration (generated password, every endpoint locked) | Fixed: JWT security config |
| A6 | Info | No Flyway migrations folder | Fixed: `V1__create_users.sql` |
| A7 | Info | Mixed project names (kibootia / timetia) | Fixed: renamed to `indentia` |

## Prototype gaps to avoid in the rebuild (SRS §24.1)
| # | Gap | Rebuild requirement |
|---|---|---|
| P1 | Server does not enforce status rules | Enforce Draft/Submitted rules in the service layer |
| P2 | No server validation of quantities, dates, master references | Bean validation + FK constraints |
| P3 | Remark editable through the API but not the UI | The API exposes only allowed fields |
| P4 | Submitted Indent deletable from the list | One deletion rule, enforced on the server |
| P5 | Indent Number can repeat after a delete | DB sequence or unique constraint + retry |
| P6 | UTC date shows the previous day before 05:30 IST | Store UTC, calculate business dates in `Asia/Kolkata` |
| P7 | Stock recorded as 0 while still loading | Backend resolves stock at save time |
| P8 | Some failures not reported | Consistent ProblemDetail errors |

## Follow-ups
- [ ] Add rate limiting or lockout for login
- [ ] Add admin user management (create, disable, reset password)
- [x] Backend Dockerfile and compose `app` profile, done 2026-12-09 (image build not verifiable in the sandbox, see the [parity audit](2026-12-09-prototype-parity.md))
- [x] API documentation (Swagger UI), done 2026-12-08
- [x] Architecture rules as tests (ArchUnit) and formatting (Spotless), done 2026-12-08
- [x] `-Pquality verify` in CI (`.github/workflows/ci.yml`), added 2026-12-09, green on 2026-12-10
